package com.learning.dogmanagement.infrastructure.repository

import com.learning.dogmanagement.domain.model.{Dog, DogId}

import scala.collection.concurrent.TrieMap
import cats.effect.IO

// In-memory implementation of DogRepository using IO for effects
class InMemoryDogRepository extends DogRepository[IO] {
  private val db: TrieMap[DogId, Dog] = TrieMap.empty

  override def get(id: DogId): IO[Option[Dog]] = IO(db.get(id))

  override def save(dog: Dog): IO[Unit] = IO(db.put(dog.id, dog)).void
}

/*
For demonstration, let's create a simple in-memory repository. In a real application,
this would interact with a database (e.g., using Doobie, Skunk, or another ORM).
*/
