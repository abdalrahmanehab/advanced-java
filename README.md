# Round 9 Advanced Java

A multi-module Maven project built during the **Advanced Java and Spring Boot with Docker** internship at **Tech Pioneers Hub**, with one module per topic and a parent `pom.xml` that builds them together.

**Certificate:** Advanced Java and Spring Boot with Docker Internship, Tech Pioneers Hub, held from Jun 27 to Nov 17, 2026.

**Start here:** the `jpa` module is the most complete backend example. Entities with a relation, Liquibase migrations, a service and repository layer, an in-memory cache, and a multi-stage Dockerfile with a Compose stack running PostgreSQL.

## What I built

- **`jpa`** — `Student` and `Address` entities with a relation mapped across seven Liquibase changesets: create the tables, relate them, seed data, then evolve the schema with a phone column, an enum type and an archive flag. Repository and service layers behind interfaces, a `ConcurrentHashMap` cache of active students loaded at startup, Bean Validation with centralized exception handlers, and a service that rolls a Liquibase changeset back programmatically. Ships a multi-stage `Dockerfile` and a Compose stack with PostgreSQL.
- **`design-patterns`** — six `Singleton` implementations side by side (eager, lazy, thread-safe, double-checked locking, Bill Pugh, enum), plus Factory, Builder and Strategy, including a Spring `ObjectProvider` strategy that picks the email or SMS sender at runtime.
- **`functional-programming`** — a discount engine where each rule (`HighPriceRule`, `LaptopRule`, `QuantityRule`) implements one `DiscountRule` interface and the service composes them, covered by JUnit 5 and Mockito tests. Alongside it: lambdas, streams, `Optional`, immutability and a custom functional interface.
- **`rest`** — student and auth endpoints with request and response DTOs, Bean Validation, centralized exception handling, Logback configuration, and dependency-injection examples (three `SpellChecker` implementations, request and session scopes).
- **`service`** — the same student API again with storage swapped for an in-memory repository, which keeps the business rules separate from persistence.

## Technologies

- **Language and build:** Java 21, Maven (multi-module)
- **Backend:** Spring Boot, REST APIs, Bean Validation
- **Testing and logging:** JUnit 5, Mockito, Logback
- **Persistence:** Hibernate, JPA, Liquibase
- **Development environment:** Docker, Docker Compose

## Project Structure

```text
round9-advanced-java/
├── assignments/
├── data-structures/
├── design-patterns/
├── functional-programming/
├── jpa/
├── rest/
├── service/
├── university-system/
├── pom.xml
└── README.md
```

The root `pom.xml` includes these Maven modules: `data-structures`, `design-patterns`, `functional-programming`, `jpa`, `rest` and `service`. The `assignments` and `university-system` folders hold additional practice work outside the build.

## Modules

| Module | Topics |
| --- | --- |
| `data-structures` | Java collections such as `ArrayList`, `LinkedList` and `HashSet`; streams; custom functional interfaces; `equals`/`hashCode`. |
| `design-patterns` | Singleton, Factory, Builder and Strategy, each with runnable examples. |
| `functional-programming` | Lambdas, streams, functional interfaces, `Optional`, immutability, and the discount engine with its tests. |
| `jpa` | Persistence with Hibernate and JPA, entity relationships, validation, Liquibase migrations, an in-memory cache and a Docker setup. |
| `rest` | REST API development, controllers, request and response models, validation, exception handling and dependency injection. |
| `service` | Service-layer responsibilities, business logic and application layering over an in-memory repository. |

## Additional Practice

- **`assignments`** — exercises and practice tasks completed during the program.
- **`university-system`** — a small layered application with `User` and `Student` entities, repositories, services and controllers.

## Prerequisites

- JDK 21 or later
- Maven 3.9 or later
- Docker Desktop, only if you want to run the `jpa` examples, which build from `jpa/docker-compose.yaml`

Check your Java and Maven installations:

```bash
java -version
mvn -version
```

## Build and Test

Build all Maven modules from the repository root:

```bash
mvn clean install
```

Run the tests for all modules:

```bash
mvn test
```

Run the tests for one module, such as `jpa`:

```bash
mvn -pl jpa test
```
