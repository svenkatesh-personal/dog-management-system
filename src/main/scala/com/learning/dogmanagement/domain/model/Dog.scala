package com.learning.dogmanagement.domain.model

// Aggregate Root: Dog
final case class Dog(
                      id: DogId,
                      name: DogName,
                      breed: DogBreed,
                      age: DogAge,
                      temperament: DogTemperament,
                      status: DogStatus
                    ) {

  // Domain behaviors (pure functions that return new state or errors)
  def adopt: Either[DogError, Dog] =
    status match {
      case DogStatus.Registered | DogStatus.InTraining => Right(this.copy(status = DogStatus.Adopted))
      case DogStatus.Adopted    => Left(DogError.DogAlreadyAdopted(this.id))
      case DogStatus.Deceased   => Left(DogError.DogAlreadyDeceased(this.id))
    }

  def startTraining: Either[DogError, Dog] =
    status match {
      case DogStatus.Registered => Right(this.copy(status = DogStatus.InTraining))
      case DogStatus.InTraining => Left(DogError.InvalidStatusTransition(status, DogStatus.InTraining)) // Already in training
      case DogStatus.Adopted    => Left(DogError.InvalidStatusTransition(status, DogStatus.InTraining)) // Adopted dogs don't usually start shelter training
      case DogStatus.Deceased   => Left(DogError.DogAlreadyDeceased(this.id))
    }

  def completeTraining: Either[DogError, Dog] =
    status match {
      case DogStatus.InTraining => Right(this.copy(status = DogStatus.Registered)) // Back to registered for adoption
      case _                    => Left(DogError.DogNotInTraining(this.id))
    }

  def markDeceased: Either[DogError, Dog] =
    status match {
      case DogStatus.Deceased => Left(DogError.DogAlreadyDeceased(this.id))
      case _                  => Right(this.copy(status = DogStatus.Deceased))
    }

  def changeAge(newAge: DogAge): Either[DogError, Dog] =
    if (newAge.isValid) Right(this.copy(age = newAge))
    else Left(DogError.InvalidDogAge(newAge.value))

  def changeTemperament(newTemperament: DogTemperament): Either[DogError, Dog] =
    Right(this.copy(temperament = newTemperament))
}

object Dog {
  // Factory method for creating a new Dog
  def create(name: DogName, breed: DogBreed, age: DogAge, temperament: DogTemperament): Either[DogError, Dog] =
    if (age.isValid) {
      Right(Dog(DogId.create, name, breed, age, temperament, DogStatus.Registered))
    } else {
      Left(DogError.InvalidDogAge(age.value))
    }
}
