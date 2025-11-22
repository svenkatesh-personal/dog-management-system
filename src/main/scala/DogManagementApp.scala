import com.learning.dogmanagement.domain.application.DogCommandHandler
import com.learning.dogmanagement.domain.application.commands.DogCommand
import com.learning.dogmanagement.infrastructure.repository.InMemoryDogRepository
import cats.effect.{IO, IOApp}
import cats.implicits._

object DogManagementApp extends IOApp.Simple {

  val run: IO[Unit] = {
    val repository = new InMemoryDogRepository()
    val commandHandler = new DogCommandHandler[IO](repository)

    for {
      _ <- IO.println("\n--- Registering a dog ---")
      registeredDogResult <- commandHandler.handle(DogCommand.RegisterDog("Buddy", "Golden Retriever", 2, "Friendly"))
      registeredDog <- registeredDogResult match {
        case Right(dog) => IO.println(s"Registered: $dog").as(dog)
        case Left(err) => IO.raiseError(new RuntimeException(s"Failed to register dog: $err"))
      }

      _ <- IO.println("\n--- Attempting to register an invalid dog (age) ---")
      invalidDogResult <- commandHandler.handle(DogCommand.RegisterDog("Shadow", "Labrador", 25, "Calm"))
      _ <- invalidDogResult match {
        case Right(dog) => IO.println(s"Registered invalid dog (should not happen): $dog")
        case Left(err) => IO.println(s"Failed as expected: $err")
      }

      _ <- IO.println(s"\n--- Changing Buddy's temperament ---")
      changedTemperamentResult <- commandHandler.handle(DogCommand.UpdateDogTemperament(registeredDog.id.value, "Very Friendly"))
      updatedBuddy1 <- changedTemperamentResult match {
        case Right(dog) => IO.println(s"Updated: $dog").as(dog)
        case Left(err) => IO.raiseError(new RuntimeException(s"Failed to change temperament: $err"))
      }

      _ <- IO.println(s"\n--- Starting Buddy's training ---")
      startTrainingResult <- commandHandler.handle(DogCommand.StartDogTraining(updatedBuddy1.id.value))
      inTrainingBuddy <- startTrainingResult match {
        case Right(dog) => IO.println(s"Training started: $dog").as(dog)
        case Left(err) => IO.raiseError(new RuntimeException(s"Failed to start training: $err"))
      }

      _ <- IO.println(s"\n--- Completing Buddy's training ---")
      completeTrainingResult <- commandHandler.handle(DogCommand.CompleteDogTraining(inTrainingBuddy.id.value))
      trainedBuddy <- completeTrainingResult match {
        case Right(dog) => IO.println(s"Training completed: $dog").as(dog)
        case Left(err) => IO.raiseError(new RuntimeException(s"Failed to complete training: $err"))
      }

      _ <- IO.println(s"\n--- Adopting Buddy ---")
      adoptedBuddyResult <- commandHandler.handle(DogCommand.AdoptDog(trainedBuddy.id.value))
      adoptedBuddy <- adoptedBuddyResult match {
        case Right(dog) => IO.println(s"Adopted: $dog").as(dog)
        case Left(err) => IO.raiseError(new RuntimeException(s"Failed to adopt dog: $err"))
      }

      _ <- IO.println(s"\n--- Attempting to adopt Buddy again ---")
      alreadyAdoptedResult <- commandHandler.handle(DogCommand.AdoptDog(adoptedBuddy.id.value))
      _ <- alreadyAdoptedResult match {
        case Right(dog) => IO.println(s"Adopted again (should not happen): $dog")
        case Left(err) => IO.println(s"Failed as expected: $err")
      }

      _ <- IO.println(s"\n--- Marking Buddy deceased ---")
      deceasedBuddyResult <- commandHandler.handle(DogCommand.MarkDogDeceased(adoptedBuddy.id.value))
      deceasedBuddy <- deceasedBuddyResult match {
        case Right(dog) => IO.println(s"Deceased: $dog").as(dog)
        case Left(err) => IO.raiseError(new RuntimeException(s"Failed to mark deceased: $err"))
      }

      _ <- IO.println(s"\n--- Attempting to change age of deceased dog ---")
      changeDeceasedAgeResult <- commandHandler.handle(DogCommand.ChangeDogAge(deceasedBuddy.id.value, 5))
      _ <- changeDeceasedAgeResult match {
        case Right(dog) => IO.println(s"Changed age of deceased dog (should not happen): $dog")
        case Left(err) => IO.println(s"Failed as expected: $err")
      }

    } yield ()
  }
}
