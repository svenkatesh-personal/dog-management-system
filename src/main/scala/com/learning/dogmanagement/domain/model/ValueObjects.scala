package com.learning.dogmanagement.domain.model

// Value Objects
final case class DogId(value: String) extends AnyVal
object DogId {
  def create: DogId = DogId(java.util.UUID.randomUUID().toString) // For generating new IDs
}

final case class DogName(value: String) extends AnyVal
final case class DogBreed(value: String) extends AnyVal
final case class DogAge(value: Int) extends AnyVal {
  def isValid: Boolean = value >= 0 && value <= 20 // Dogs generally live up to 20 years
}

final case class DogTemperament(value: String) extends AnyVal

sealed trait DogStatus
object DogStatus {
  case object Registered extends DogStatus
  case object Adopted extends DogStatus
  case object InTraining extends DogStatus
  case object Deceased extends DogStatus // Keeping this for consistency in lifecycle
}

