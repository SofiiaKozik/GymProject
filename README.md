# Gym Management Project

A Java and Spring Boot application for managing gym trainees, trainers, and training sessions. The application organizes operations into services and repositories and exposes them through a `GymFacade`.

`GymFacade` returns the created trainee or trainer profile, including its generated credentials. All other facade operations require a username and password on each call and throw `BadCredentialsException` if they do not match. Username-based operations use the authenticated username as their target. This checks authentication only; it does not enforce ownership or roles, and calling services directly bypasses the facade check.

## Features

- Create, retrieve, update, and delete trainee records.
- Create, retrieve, and update trainer records and their training specializations.
- Create and retrieve training sessions.
- Generate unique usernames and passwords when initializing user profiles.
- Load sample trainees, trainers, and training sessions from JSON files at startup.
- Store data in in-memory maps; data is not persisted between application runs.

## Technology

- Java 25
- Spring Boot 4.1.2
- Maven (Maven Wrapper included)
- Jackson for JSON data loading
- JUnit 6 and Mockito for tests
- Lombok

## Project Structure

Source code is under `src/main/java/com/task/gymproject`:

- `model` — user, trainee, trainer, and training domain types.
- `facade` — unified entry point for trainee, trainer, and training operations.
- `service/api` and `service/impl` — service interfaces and business logic.
- `repository/api` and `repository/in/memory` — DAO interfaces and in-memory implementations.
- `generator` — password generation.
- `storage` — in-memory storage configuration and initial data loading.
- `config` — application configuration.

Sample JSON data is in `src/main/resources/data`; its locations are configured in `src/main/resources/application.yaml`.

## Requirements

- JDK 25

## Run the Application

From the project root, start the Spring Boot application with the Maven Wrapper:

```shell
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

## Run Tests

```shell
# Windows
.\mvnw.cmd test

# macOS / Linux
./mvnw test
```

## Build

Create the packaged build with:

```shell
# Windows
.\mvnw.cmd clean package

# macOS / Linux
./mvnw clean package
```
