package com.learning.dogmanagement.infrastructure.repository

import com.learning.dogmanagement.domain.model.{Dog, DogId}

// Abstract Repository (for persistence)
trait DogRepository[F[_]] {
  def get(id: DogId): F[Option[Dog]]
  def save(dog: Dog): F[Unit]
}
