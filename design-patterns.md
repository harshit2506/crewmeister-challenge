# Design Patterns Used in the Service

This document outlines the design patterns identified in the repository and their usage.

---

## 1. Controller Pattern
- **Location**: `CurrencyController.java`
- **Description**: The `CurrencyController` class follows the Controller design pattern. It acts as an entry point for handling HTTP requests and delegates business logic to the `CurrencyService`.
- **Purpose**: Separates the presentation layer from the business logic layer.

---

## 2. Dependency Injection
- **Location**: Throughout the application (e.g., `CurrencyController`, `CurrencyService`).
- **Description**: The `@RequiredArgsConstructor` annotation from Lombok is used to inject dependencies (e.g., `CurrencyService`) into the controller. Spring's IoC container manages the lifecycle of these beans.
- **Purpose**: Promotes loose coupling and improves testability.

---

## 3. Service Layer Pattern
- **Location**: `CurrencyService.java`
- **Description**: The `CurrencyService` class encapsulates business logic and interacts with the repository layer to fetch data.
- **Purpose**: Provides a clear separation of concerns between the controller and the data access layer.

---

## 4. Repository Pattern
- **Location**: Repository classes (e.g., `CurrencyRepository`).
- **Description**: The repository classes interact with the database using Spring Data JPA. They abstract database operations and provide a clean API for the service layer.
- **Purpose**: Encapsulates database access logic and promotes separation of concerns.

---

## 5. Adapter Pattern
- **Location**: `ExchangeRateAdaptorImpl.java`
- **Description**: The `ExchangeRateAdaptorImpl` class acts as an adapter to fetch exchange rate data from an external API (e.g., Bundesbank). It maps external data structures to internal models.
- **Purpose**: Enables integration with external systems by adapting their interfaces to the application's requirements.

---

## 6. Exception Handling Pattern
- **Location**: `InvalidPageException.java`, Global Exception Handlers.
- **Description**: Custom exceptions like `InvalidPageException` are used to handle specific error scenarios. These exceptions are typically handled globally using `@ControllerAdvice`.
- **Purpose**: Provides a centralized mechanism for handling exceptions and improving code readability.

---

## 7. DTO Pattern (Data Transfer Object)
- **Location**: `CurrencyResponseDTO.java`
- **Description**: The `CurrencyResponseDTO` class is used to transfer data between the service layer and the controller layer.
- **Purpose**: Reduces the amount of data exposed to the client and ensures a consistent API response structure.

---

## 8. Logging Aspect (Aspect-Oriented Programming)
- **Location**: `LoggingAspect.java`
- **Description**: The `LoggingAspect` class uses Spring AOP to log method entry and exit points for all public methods.
- **Purpose**: Provides cross-cutting concerns like logging without polluting the business logic.

---

## 9. Builder Pattern
- **Location**: DTOs and Entities (if Lombok's `@Builder` is used).
- **Description**: The `@Builder` annotation is used to create immutable objects with a fluent API.
- **Purpose**: Simplifies object creation and improves code readability.

---

## 10. Pagination Pattern
- **Location**: `CurrencyController.java`, `CurrencyService.java`
- **Description**: The `PageRequest` class is used to implement pagination for fetching data in chunks.
- **Purpose**: Improves performance by limiting the amount of data fetched from the database.

---