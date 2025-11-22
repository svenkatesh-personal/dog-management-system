## **Question-3:**
Why flatMap is Used in Chaining or Composing Operations?

flatMap is the cornerstone of monadic composition and is fundamental for several reasons

## Sequencing Dependent Operations: 
flatMap allows you to define a sequence of operations where the input of the next operation depends on the successful result of the previous operation.

```
// Example (Option)
//
// Get user ID from request (might fail)
// Get user profile by ID (might fail if ID is invalid or user not found)
// Get user's orders (might fail if profile is incomplete)

val result: Option[List[Order]] = getUserIdFromRequest().flatMap { userId =>
                                    getUserProfile(userId).flatMap { profile =>
                                    getOrders(profile)
                                    }
                                }
```
If getUserIdFromRequest() returns None, the subsequent flatMaps are skipped, and result is None. This avoids nested if statements or null checks.

## Error Handling / Short-Circuiting: 

* In error-handling monads like Option (for absence) or Either (for explicit errors), flatMap provides automatic short-circuiting. 
* If an intermediate operation results in None or Left, the rest of the chain is skipped, and that None/Left is propagated as the final result. 
* This drastically simplifies error propagation compared to throwing exceptions or imperative error checks.

```
// Example (Either):

def divide(a: Int, b: Int): Either[String, Int] =
    if (b == 0) Left("Division by zero") else Right(a / b)

val calculation: Either[String, Int] =
    divide(10, 2).flatMap { res1 =>
    divide(res1, 0).flatMap { res2 => // This will cause a Left("Division by zero")
    divide(res2, 1)
    }
}
println(calculation) // Left("Division by zero")
```

## Context Propagation: 

flatMap operates within the "context" of the monad. It takes a function `A => M[B]` (where M is the monad) and ensures that the transformation happens inside that context, maintaining the monadic structure.
* For Option, it means the transformation only happens if Some is present.
* For List, it means the transformation is applied to each element, and the results are "flattened" into a single list.
* For Future, it means the transformation happens after the Future completes successfully.

## Avoiding Nested Contexts (Flattening): 

The "flat" in flatMap refers to its ability to prevent nested monadic types. If you used map with a function that returns a monad, you'd get M[M[B]]. flatMap "flattens" this to M[B].

```
val x: Option[Option[Int]] = Some(Some(5))
x.flatten (or implicitly by flatMap) gives Option[Int]
```

## Readability with For-Comprehensions: 

Scala's for comprehensions are syntactic sugar for flatMap, map, filter, and withFilter. 
This makes monadic composition highly readable, mimicking imperative style while retaining the benefits of monadic error handling and context propagation.

The Option example above can be rewritten as:
```
val result: Option[List[Order]] = for {
userId <- getUserIdFromRequest()
profile <- getUserProfile(userId)
orders <- getOrders(profile)
} yield orders
```
This is arguably much clearer than the nested flatMap calls.

In summary, flatMap is indispensable because it provides a powerful, concise, and safe way to sequence operations that might fail, depend on previous results, or operate within a specific computational context, all while keeping the code clean and preventing deeply nested structures.
