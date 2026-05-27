# Lab Test Booking System

Smart Lab Test Booking & Sample Queue Management System - A Spring Boot backend application.

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.x

## Project Structure

```
lab-test-booking-system/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── labtest/
│       │           ├── LabTestBookingSystemApplication.java
│       │           ├── config/          # Configuration classes
│       │           ├── controller/      # REST API controllers
│       │           ├── dto/             # Data Transfer Objects
│       │           ├── entity/          # JPA entities
│       │           ├── exception/       # Custom exceptions
│       │           ├── repository/      # JPA repositories
│       │           └── service/         # Business logic services
│       └── resources/
│           └── application.properties   # Application configuration
├── pom.xml                              # Maven dependencies
└── README.md
```

## Dependencies

- Spring Boot 3.2.0
- Spring Web
- Spring Data JPA
- Spring Security
- MySQL Connector
- JWT (jjwt 0.12.3)
- Lombok
- Jakarta Bean Validation

## Configuration

Set the following environment variables or update `application.properties`:

- `DB_USERNAME`: MySQL username (default: root)
- `DB_PASSWORD`: MySQL password (default: password)
- `JWT_SECRET`: Secret key for JWT signing (minimum 256 bits)

## Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## Database Setup

The application will automatically create the database `lab_test_db` if it doesn't exist.
Make sure MySQL is running on localhost:3306.

## Next Steps

Follow the implementation tasks in `.kiro/specs/lab-test-booking-system/tasks.md` to build out the application features.
