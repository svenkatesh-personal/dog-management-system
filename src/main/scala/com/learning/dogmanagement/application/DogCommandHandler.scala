package com.learning.dogmanagement.domain.application
import cats.implicits._ // For syntax extensions like .traverse

import com.learning.dogmanagement.domain.application.commands.DogCommand
import com.learning.dogmanagement.domain.model._
import com.learning.dogmanagement.infrastructure.repository.DogRepository

// Command Handler (Application Service)

/*
Define the Command Handler (Receiver and Invoker combined)

In the Command Pattern, the "Receiver" is the object that knows how to perform the actual work.
The "Invoker" asks the command to do the work. In a DDD context, this often translates to a "Service" or "Application Service" that orchestrates the domain logic and interacts with the persistence layer.

We'll use a DogRepository interface to abstract persistence.
*/

class DogCommandHandler[F[_]](repository: DogRepository[F])(implicit M: cats.Monad[F]) {

  import DogCommand._
  import DogError._

  def handle(command: DogCommand): F[Either[DogError, Dog]] = command match {
    case RegisterDog(name, breed, age, temperament) =>
      Dog.create(DogName(name), DogBreed(breed), DogAge(age), DogTemperament(temperament)).traverse { newDog =>
        repository.save(newDog).map(_ => newDog)
      }

    case AdoptDog(id) =>
      val dogId = DogId(id)
      repository.get(dogId).flatMap {
        case Some(dog) =>
          dog.adopt.traverse(updatedDog => repository.save(updatedDog).map(_ => updatedDog))
        case None =>
          M.pure(Left(DogNotFound(dogId))) // IO[Either[]]
      }

    case StartDogTraining(id) =>
      val dogId = DogId(id)
      repository.get(dogId).flatMap {
        case Some(dog) =>
          dog.startTraining.traverse(updatedDog => repository.save(updatedDog).map(_ => updatedDog))
        case None =>
          M.pure(Left(DogNotFound(dogId)))
      }

    case CompleteDogTraining(id) =>
      val dogId = DogId(id)
      repository.get(dogId).flatMap {
        case Some(dog) =>
          dog.completeTraining.traverse(updatedDog => repository.save(updatedDog).map(_ => updatedDog))
        case None =>
          M.pure(Left(DogNotFound(dogId)))
      }

    case MarkDogDeceased(id) =>
      val dogId = DogId(id)
      repository.get(dogId).flatMap {
        case Some(dog) =>
          dog.markDeceased.traverse(updatedDog => repository.save(updatedDog).map(_ => updatedDog))
        case None =>
          M.pure(Left(DogNotFound(dogId)))
      }

    case ChangeDogAge(id, newAge) =>
      val dogId = DogId(id)
      repository.get(dogId).flatMap {
        case Some(dog) =>
          dog.changeAge(DogAge(newAge)).traverse(updatedDog => repository.save(updatedDog).map(_ => updatedDog))
        case None =>
          M.pure(Left(DogNotFound(dogId)))
      }

    case UpdateDogTemperament(id, newTemperament) =>
      val dogId = DogId(id)
      repository.get(dogId).flatMap {
        case Some(dog) =>
          dog.changeTemperament(DogTemperament(newTemperament)).traverse(updatedDog => repository.save(updatedDog).map(_ => updatedDog))
        case None =>
          M.pure(Left(DogNotFound(dogId)))
      }
  }
}


/*Explanation of DogCommandHandler:

  It takes a DogRepository[F] as a dependency, making it agnostic to the concrete persistence mechanism.

  It uses F[_] (a higher-kinded type) and implicit M: cats.Monad[F] to work with any Monad (like IO, Future, Option, Either).
  This is where Cats shines for abstraction.

  traverse is used on the Either[E, A] where A is Dog. If the Either is Right, it applies the effectful operation (repository.save), otherwise, it keeps the Left (error).

  The handle method returns F[Either[DogError, Dog]]. This means: "an effectful computation that, when run, will yield either a DogError or a Dog."

 */
