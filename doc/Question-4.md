## **Question-4:**
How 'lifting' works with flatmap?
or
What is effect lifting?
or
Referring to flatmap supports only dependent sequence of operations (from question-3) how a different effect type 
such as Option can be used to apply flatmap which provides Either as f: A => F[B] where considering A represents 
Int i.e Given Option[Int] and flatmap as (f: Int => Either[E, A])?

Option(1).flatmap(a => Either[SomeError, Int]): Option[Int] ----- Is this valid syntax, NO
Option[A].flatmap(A => Option[B]): Option[B] -------------------- Valid syntax, YES

## **Answer:**
We are asking how flatmap handles different "effect types" (monads) in a sequence. 
You're specifically asking how flatMap operating on an Option[Int] can then use a lambda Int => Either[Error, Result] 
when the flatMap signature itself expects A => F[B] where F is the **same** monad as the one flatMap is being called on i.e Option

The key here is that flatMap operates **only within its own monad's context**. You **cannot** directly use Option.flatMap to chain into an Either monad.

Let's clarify with the signature:

For Option[A], the flatMap signature is:
```
trait Option[+A] {
def flatMap[B](f: A => Option[B]): Option[B]
}
```
Notice f must return Option[B]

For Either[L, R], the flatMap signature (for the Right side) is:
```
trait Either[+L, +R] {
def flatMap[L1 >: L, R1](f: R => Either[L1, R1]): Either[L1, R1]
}
```
Notice f must return Either[L1, R1]

You cannot do this directly:
```

val maybeInt: Option[Int] = Some(10)
// THIS WILL NOT COMPILE
// val result: Option[String] = maybeInt.flatMap { i =>
//   if (i > 5) Right("Success") else Left("Too small") // This returns Either, not Option
// }
The compiler will complain because flatMap on Option expects a function that returns an Option, but you're providing a function that returns an Either.
```

### **How to Chain Different Effect Types**

To chain operations involving different monadic types, you typically have to do one of two things:

**1. Transform one monad into another (Lift)**: 
Convert the result of one monad into the type of the next monad in the chain. This often involves making 
a choice about how to handle failure/success across the conversion.

**2. Use a "monad transformer" (Cats or other libraries)**: For more complex scenarios, especially when dealing 
with nested monads (e.g., OptionT[Future, A]), monad transformers allow you to flatMap across the outer monad 
while operating on the inner one.

Example: Transforming Either into Option
Let's say you have an Option[Int] and you want to perform a validation that returns an Either 
If the Either is Left, you want the final result to be None
If it's Right, you want the result wrapped in Some

```
import cats.implicits._ // For .toOption, .toEither and other conveniences

object MixedMonadFlatMap {

def validateNumber(i: Int): Either[String, Int] = {
    if (i % 2 == 0) Right(i * 2) // Even numbers are doubled
    else Left(s"Number $i is odd") // Odd numbers cause an error
}

def main(args: Array[String]): Unit = {

    val initialOption: Option[Int] = Some(5)
    val anotherOption: Option[Int] = Some(10)
    val noValueOption: Option[Int] = None

    // Scenario 1: Option[Int] followed by a function returning Either
    // We need to convert the Either back to an Option to continue the flatMap chain.

    val result1: Option[Int] = initialOption.flatMap { i =>
      val eitherResult: Either[String, Int] = validateNumber(i)
      eitherResult.toOption // Convert Either[String, Int] to Option[Int]
    }
    println(s"Result 1 (initial: Some(5), validate: odd): $result1") // Expected: None

    val result2: Option[Int] = anotherOption.flatMap { i =>
      val eitherResult: Either[String, Int] = validateNumber(i)
      eitherResult.toOption
    }
    println(s"Result 2 (initial: Some(10), validate: even): $result2") // Expected: Some(20)

    val result3: Option[Int] = noValueOption.flatMap { i =>
      // This lambda will not be executed because noValueOption is None
      val eitherResult: Either[String, Int] = validateNumber(i)
      eitherResult.toOption
    }
    println(s"Result 3 (initial: None): $result3") // Expected: None


    // Scenario 2: Chaining multiple different effect types using conversions
    def safeDivide(numerator: Int, denominator: Int): Either[String, Int] =
      if (denominator == 0) Left("Cannot divide by zero")
      else Right(numerator / denominator)

    def isPositive(x: Int): Option[Int] =
      if (x > 0) Some(x) else None

    // We start with Option
    val finalCalculation: Option[Int] = Some(100).flatMap { num1 =>
      // 1. Perform an operation that returns Either
      safeDivide(num1, 2).toOption.flatMap { num2 =>
        // 2. Then perform an operation that returns Option
        isPositive(num2).flatMap { num3 =>
          // 3. Perform another operation that returns Either
          validateNumber(num3).toOption
        }
      }
    }
    println(s"Final Calculation (success path): $finalCalculation") 
    // Some(100) -> 50 -> Some(50) -> 100 (if validate doubles)
    // Actually: Some(100) -> safeDivide(100,2) -> Right(50) -> .toOption -> Some(50)
    // -> isPositive(50) -> Some(50)
    // -> validateNumber(50) -> Right(100) -> .toOption -> Some(100)
    // Result: Some(100)

    val finalCalculationWithError: Option[Int] = Some(100).flatMap { num1 =>
      safeDivide(num1, 0).toOption.flatMap { num2 => // This will yield None
        isPositive(num2).flatMap { num3 =>
          validateNumber(num3).toOption
        }
      }
    }
    println(s"Final Calculation (error path - divide by zero): $finalCalculationWithError") // Expected: None

    val finalCalculationWithError2: Option[Int] = Some(7).flatMap { num1 =>
      // Initial value is 7.
      // safeDivide(7, 2) -> Right(3) -> .toOption -> Some(3)
      safeDivide(num1, 2).toOption.flatMap { num2 =>
        // isPositive(3) -> Some(3)
        isPositive(num2).flatMap { num3 =>
          // validateNumber(3) -> Left("Number 3 is odd") -> .toOption -> None
          validateNumber(num3).toOption
        }
      }
    }
    println(s"Final Calculation (error path - validate odd): $finalCalculationWithError2") // Expected: None
}
}
```
Explanation:

`f: A => F[B]` where F is the **same** type: When you call `someOption.flatMap { i => ... }`, the lambda must return an Option[B]. 
If your computation inside the lambda naturally produces an Either[L, R], you must convert it to an Option before returning it from the lambda.

`eitherResult.toOption` is a method provided by Cats (or can be implemented manually) that converts `Either[L, R]` to `Option[R]`. If Either is Left, toOption returns None. If Either is Right(value), toOption returns Some(value).
**Explicit Conversions**: This approach relies on explicit conversions (.toOption, .toEither, .toFuture, etc.) at the "seam" between different monadic contexts. Each conversion carries a semantic meaning about how failure/success from one context maps to the other.

**Monad Transformers (Advanced)**: For situations where you have deeply nested monads (e.g, List[Option[Future[Int]]]) and want to flatMap across all of them as if they were one, monad transformers are the idiomatic solution in functional programming. 
Cats provides them (e.g., OptionT, EitherT, WriterT). They essentially "lift" the inner monad into the outer monad, allowing a single flatMap chain.

Example with EitherT (for `Either[Error, Option[A]]`):
```
import cats.data.EitherT
import cats.implicits._

// Example function that returns Option[Int]
def getOptionalId(name: String): Option[Int] = if (name == "Alice") Some(123) else None

// Example function that might fail with an error
def fetchData(id: Int): Either[String, String] =
if (id > 100) Right(s"Data for $id") else Left("ID too small")

// Let's say we have an Option[String] representing a username
val username: Option[String] = Some("Alice")

// We want to combine these, treating the Option as a potential error (absence)
// and Either as an explicit error.
// We can "lift" the Option into an EitherT.
// The structure we are working with is effectively Option[Either[String, String]]
// but EitherT allows flatMapping across it as if it were a single Monad.

// This is a bit advanced for a direct answer to your question,
// but it's the proper FP way to compose different monadic effects
// without manual conversions at every step.

val resultET: EitherT[Option, String, String] = for {
id <- EitherT.fromOption[Option](getOptionalId("Alice"), "User not found") // Lift Option into EitherT
data <- EitherT.fromEither[Option](fetchData(id)) // Lift Either into EitherT
} yield data

println(s"Result using EitherT: ${resultET.value}") // Option[Either[String, String]]
// Expected: Some(Right("Data for 123"))

val resultETError1: EitherT[Option, String, String] = for {
id <- EitherT.fromOption[Option](getOptionalId("Bob"), "User not found") // This will be None, so Left in EitherT
data <- EitherT.fromEither[Option](fetchData(id))
} yield data

println(s"Result using EitherT (no user): ${resultETError1.value}")
// Expected: Some(Left("User not found")) // The Option is Some, but the Either is Left

val resultETError2: EitherT[Option, String, String] = for {
id <- EitherT.fromOption[Option](getOptionalId("Alice"), "User not found")
data <- EitherT.fromEither[Option](fetchData(10)) // This will be Left("ID too small")
} yield data

println(s"Result using EitherT (ID too small): ${resultETError2.value}")
// Expected: Some(Left("ID too small"))
}
}
```


In summary, `flatMap` strictly adheres to its own monad's type. When you need to chain operations involving 
different monad types, you must either explicitly convert between them at each step or use monad transformers 
for a more principled and cleaner composition in complex scenarios.
