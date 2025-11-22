package com.learning.dogmanagement.domain.model

// Domain Errors
sealed trait DogError
object DogError {
  final case class DogNotFound(id: DogId) extends DogError
  final case class InvalidDogAge(age: Int) extends DogError
  final case class DogAlreadyAdopted(id: DogId) extends DogError
  final case class DogAlreadyDeceased(id: DogId) extends DogError
  final case class InvalidStatusTransition(current: DogStatus, target: DogStatus) extends DogError
  final case class DogNotInTraining(id: DogId) extends DogError

  // Use below if required to represent unknown but discouraged in place of specific error type
  // final case class GenericError(message: String) extends DogError
}
