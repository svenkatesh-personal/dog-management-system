DDD Layer dependencies?

Dependencies in a DDD application ==>
* Application layer depends on Domain and Infrastructure, and 
* Infrastructure depends on Domain, but 
* Domain doesn't depend on any layer.

DDD - Design concept
Architecture can be layered, clean, hexagonal, onion etc but in all the cases domain is at the heart and should be pure and not dependent on other layers.

https://learn.microsoft.com/en-us/dotnet/architecture/microservices/microservice-ddd-cqrs-patterns/ddd-oriented-microservice

https://mehmetozkaya.medium.com/clean-architecture-with-domain-driven-design-ddd-in-net-8-microservices-9d7e7542c727

https://lahirukarunatilake.medium.com/dependency-inversion-principle-and-ddd-a446f453eb4

