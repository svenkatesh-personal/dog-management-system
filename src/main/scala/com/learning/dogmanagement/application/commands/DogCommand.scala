package com.learning.dogmanagement.domain.application.commands

// Commands (input to our system)
sealed trait DogCommand

// Commands represent the intent to perform an action. They are typically simple data structures.
object DogCommand {
  final case class RegisterDog(name: String, breed: String, age: Int, temperament: String) extends DogCommand
  final case class AdoptDog(id: String) extends DogCommand
  final case class StartDogTraining(id: String) extends DogCommand
  final case class CompleteDogTraining(id: String) extends DogCommand
  final case class MarkDogDeceased(id: String) extends DogCommand
  final case class ChangeDogAge(id: String, newAge: Int) extends DogCommand
  final case class UpdateDogTemperament(id: String, newTemperament: String) extends DogCommand
}
