# Design Document

## Overview

The Smart Lab Test Booking & Sample Queue Management System is a Spring Boot-based backend application that manages the complete lifecycle of laboratory test samples. The system architecture follows clean architecture principles with clear separation between Controller, Service, and Repository layers. The design emphasizes concurrency control through optimistic locking, asynchronous processing for long-running operations, and state-based workflow management for sample processing.

The system supports three user roles (Patient, Lab Technician, Admin) with JWT-based authentication and role-based authorization. Core functionality includes concurrent booking management, multi-stage sample queue processing, and dynamic queue time estimation.

## Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     Client Layer                             │
│              (Minimal HTML/JS Frontend)                      │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                   Controller Layer                           │
│  (REST API Endpoints, Request Validation, JWT Auth)         │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    Service Layer                             │
│  (Business Logic, State Transitions, Async Processing)      │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                  Repository Layer                            │
│         (JPA Repositories, Database Access)                  │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼
┌─────────────────────────────────────────────────────────────┐
│                   MySQL Database                             │
│    (Entities: User, LabTest, TimeSlot, Booking,            │
│              Sample, Report)                                 │
└─────────────────────────────────────────────────────────────┘
```

### Technology Stack

- **Framework**: Spring Boot 3.x
- **Language**: Java 17+
- **Build Tool**: Maven
- **Database**: MySQL 8.x
- **ORM**: Spring Data JPA (Hibernate)
- **Security**: Spring Security with JWT
- **Async Processing**: Spring @Async with ThreadPoolTaskExecutor
- **Validation**: Jakarta Bean Validation
- **Logging**: SLF4J with Logback

### Architectural Patterns

1. **Layered Architecture**: Clear separation between Controller, Service, and Repository layers
2. **Repository Pattern**: Data access abstraction through Spring Data JPA repositories
3. **DTO Pattern**: Separate request/response DTOs from domain entities
4. **State Machine Pattern**: Sample lifecycle managed through validated state transitions
5. **Async Processing Pattern**: Non-blocking operations for testing and report generation

## Components and Interfaces

### 1. Security Components

#### JwtTokenProvider
- Generates JWT tokens upon successful authentication
- Validates JWT tokens from incoming requests
- Extracts user information from tokens

#### SecurityConfig
- Configures Spring Security filter chain
- Defines public and protected endpoints
- Integrates JWT authentication filter

#### JwtAuthenticationFilter
- Intercepts requests to extract and validate JWT tokens
- Sets authentication context for authorized requests

### 2. Controller Layer

#### AuthController
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User authentication

#### BookingController
- `GET /api/bookings/slots` - Get available time slots
- `POST /api/bookings` - Create a new booking
- `GET /api/bookings` - Get user's bookings
- `GET /api/bookings/{id}` - Get specific booking details

#### SampleController
- `GET /api/samples/queue/{state}` - Get samples by state (Lab Technician)
- `PUT /api/samples/{id}/status` - Update sample status (Lab Technician)
- `GET /api/samples/{id}/estimation` - Get processing time estimation

#### ReportController
- `GET /api/reports/{sampleId}` - Retrieve test report

#### AdminController
- `POST /api/admin/lab-tests` - Create lab test definition
- `POST /api/admin/time-slots` - Create time slots
- `PUT /api/admin/time-slots/{id}` - Update time slot capacity

### 3. Service Layer

#### AuthService
- `registerUser(RegisterRequest)` - Creates new user with encrypted password
- `authenticateUser(LoginRequest)` - Validates credentials and generates JWT

#### BookingService
- `getAvailableTimeSlots(LocalDate, LocalDate)` - Returns slots with capacity
- `createBooking(BookingRequest, User)` - Creates booking with optimistic locking
- `getUserBookings(User)` - Returns user's booking history
- `getBookingById(Long, User)` - Returns specific booking with authorization check

#### SampleService
- `getSamplesByState(SampleState)` - Returns samples in specific queue
- `updateSampleStatus(Long, SampleState, User)` - Validates and transitions state
- `getProcessingTimeEstimation(Long)` - Calculates dynamic queue estimation

#### TestProcessingService
- `processTestAsync(Sample)` - Asynchronously simulates test processing
- `generateReportAsync(Sample)` - Asynchronously generates report

#### ReportService
- `getReportBySampleId(Long, User)` - Returns report with authorization check

#### AdminService
- `createLabTest(LabTestRequest)` - Creates lab test definition
- `createTimeSlots(TimeSlotRequest)` - Creates time slots
- `updateTimeSlotCapacity(Long, Integer)` - Updates capacity with validation

### 4. Repository Layer

#### UserRepository extends JpaRepository<User, Long>
- `Optional<User> findByUsername(String username)`
- `Boolean existsByUsername(String username)`

#### LabTestRepository extends JpaRepository<LabTest, Long>
- `Optional<LabTest> findByName(String name)`

#### TimeSlotRepository extends JpaRepository<TimeSlot, Long>
- `List<TimeSlot> findBySlotTimeBetweenAndRemainingCapacityGreaterThan(LocalDateTime, LocalDateTime, Integer)`

#### BookingRepository extends JpaRepository<Booking, Long>
- `List<Booking> findByUserOrderByCreatedAtDesc(User user)`
- `Integer countByTimeSlot(TimeSlot timeSlot)`

#### SampleRepository extends JpaRepository<Sample, Long>
- `List<Sample> findByStateOrderByCreatedAtAsc(SampleState state)`
- `List<Sample> findByStateAndCreatedAtBefore(SampleState state, LocalDateTime timestamp)`

#### ReportRepository extends JpaRepository<Report, Long>
- `Optional<Report> findBySample(Sample sample)`

## Data Models

### Entity Relationships

```
User (1) ──────< (N) Booking
                      │
                      │ (1)
                      │
                      ▼
                    Sample (1) ────> (1) Report
                      │
                      │ (N)
                      │
                      ▼
                   LabTest

TimeSlot (1) ──────< (N) Booking
```

### Entity Definitions

#### User
```java
@Entity
@Table(name = "users")
class User {
    @Id @GeneratedValue(strategy = IDENTITY)
    Long id;
    
    @Column(unique = true, nullable = false)
    String username;
    
    @Column(nullable = false)
    String password; // BCrypt encrypted
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    UserRole role; // PATIENT, LAB_TECHNICIAN, ADMIN
    
    String fullName;
    String email;
    
    @OneToMany(mappedBy = "user")
    List<Booking> bookings;
    
    LocalDateTime createdAt;
}
```

#### LabTest
```java
@Entity
@Table(name = "lab_tests")
class LabTest {
    @Id @GeneratedValue(strategy = IDENTITY)
    Long id;
    
    @Column(nullable = false, unique = true)
    String name;
    
    String description;
    
    @Column(nullable = false)
    Integer averageProcessingMinutes; // For estimation
    
    LocalDateTime createdAt;
}
```

#### TimeSlot
```java
@Entity
@Table(name = "time_slots")
class TimeSlot {
    @Id @GeneratedValue(strategy = IDENTITY)
    Long id;
    
    @Column(nullable = false)
    LocalDateTime slotTime;
    
    @Column(nullable = false)
    Integer totalCapacity;
    
    @Column(nullable = false)
    Integer remainingCapacity;
    
    @Version
    Long version; // For optimistic locking
    
    @OneToMany(mappedBy = "timeSlot")
    List<Booking> bookings;
    
    LocalDateTime createdAt;
}
```

#### Booking
```java
@Entity
@Table(name = "bookings")
class Booking {
    @Id @GeneratedValue(strategy = IDENTITY)
    Long id;
    
    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "user_id")
    User user;
    
    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "time_slot_id")
    TimeSlot timeSlot;
    
    @ManyToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "lab_test_id")
    LabTest labTest;
    
    @OneToOne(mappedBy = "booking", cascade = ALL)
    Sample sample;
    
    LocalDateTime createdAt;
}
```

#### Sample
```java
@Entity
@Table(name = "samples")
class Sample {
    @Id @GeneratedValue(strategy = IDENTITY)
    Long id;
    
    @OneToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "booking_id")
    Booking booking;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    SampleState state; // BOOKED, COLLECTED, IN_TEST, COMPLETED, REPORTED
    
    @OneToOne(mappedBy = "sample", cascade = ALL)
    Report report;
    
    LocalDateTime createdAt;
    LocalDateTime collectedAt;
    LocalDateTime testStartedAt;
    LocalDateTime completedAt;
    LocalDateTime reportedAt;
}
```

#### Report
```java
@Entity
@Table(name = "reports")
class Report {
    @Id @GeneratedValue(strategy = IDENTITY)
    Long id;
    
    @OneToOne(fetch = LAZY, optional = false)
    @JoinColumn(name = "sample_id")
    Sample sample;
    
    @Column(columnDefinition = "TEXT")
    String results; // JSON or formatted text
    
    LocalDateTime generatedAt;
}
```

### Enums

#### UserRole
```java
enum UserRole {
    PATIENT,
    LAB_TECHNICIAN,
    ADMIN
}
```

#### SampleState
```java
enum SampleState {
    BOOKED,
    COLLECTED,
    IN_TEST,
    COMPLETED,
    REPORTED
}
```

### State Transition Rules

Valid state transitions for Sample:
- BOOKED → COLLECTED
- COLLECTED → IN_TEST
- IN_TEST → COMPLETED
- COMPLETED → REPORTED

Invalid transitions will be rejected by the service layer.


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Authentication and Authorization Properties

**Property 1: User registration creates valid accounts**
*For any* valid registration data (username, password, role), creating a user account should result in a persisted user with encrypted password and the specified role.
**Validates: Requirements 1.1**

**Property 2: Valid credentials produce JWT tokens**
*For any* registered user with valid credentials, authentication should return a valid JWT token that can be used for subsequent requests.
**Validates: Requirements 1.2**

**Property 3: Invalid credentials are rejected**
*For any* invalid credential combination (wrong username or password), authentication should fail and return an error.
**Validates: Requirements 1.3**

**Property 4: JWT tokens authorize based on role**
*For any* valid JWT token, requests to protected endpoints should be authorized according to the user's role.
**Validates: Requirements 1.4**

**Property 5: Patient role restrictions**
*For any* user with PATIENT role, access attempts to Lab Technician or Admin endpoints should be rejected.
**Validates: Requirements 1.5**

### Booking and Time Slot Properties

**Property 6: Available slots have remaining capacity**
*For any* date range query, all returned time slots should have remaining capacity greater than zero.
**Validates: Requirements 2.1, 2.3**

**Property 7: Time slot responses contain required fields**
*For any* time slot in the response, it should include slot time, total capacity, and remaining capacity.
**Validates: Requirements 2.2**

**Property 8: Booking creates both booking and sample**
*For any* valid booking request, successful creation should result in both a Booking entity and an associated Sample entity with BOOKED state persisted in the database.
**Validates: Requirements 3.1, 3.5**

**Property 9: Concurrent bookings respect capacity**
*For any* time slot with capacity N, when more than N concurrent booking requests are made, exactly N bookings should succeed and the rest should fail with capacity errors.
**Validates: Requirements 3.2, 3.3**

**Property 10: Booking decrements capacity by one**
*For any* successful booking, the time slot's remaining capacity should decrease by exactly one.
**Validates: Requirements 3.4**

### Sample State Transition Properties

**Property 11: Valid state transitions succeed with timestamps**
*For any* sample and valid state transition (BOOKED→COLLECTED, COLLECTED→IN_TEST, IN_TEST→COMPLETED, COMPLETED→REPORTED), the transition should succeed and record the appropriate timestamp.
**Validates: Requirements 4.1, 4.2**

**Property 12: Invalid state transitions are rejected**
*For any* sample and invalid state transition (e.g., BOOKED→IN_TEST, REPORTED→COLLECTED), the transition should be rejected with an error.
**Validates: Requirements 4.3**

**Property 13: Async workflow completes end-to-end**
*For any* sample transitioned to IN_TEST state, the system should eventually complete async testing, generate a report, and transition to REPORTED state.
**Validates: Requirements 4.4, 4.5, 6.2, 6.3, 6.4**

### Queue Management Properties

**Property 14: Queue filtering by state**
*For any* sample state, querying samples by that state should return all and only samples in that specific state.
**Validates: Requirements 5.1, 5.3, 5.4**

**Property 15: Queue responses contain required information**
*For any* sample in a queue response, it should include booking details, patient information, and relevant timestamps.
**Validates: Requirements 5.2**

**Property 16: Async processing does not block API**
*For any* sample transition to IN_TEST state, the API response should return immediately (within reasonable time) without waiting for test processing to complete.
**Validates: Requirements 6.1**

### Booking History and Authorization Properties

**Property 17: Patients see only their own bookings**
*For any* patient user, querying bookings should return all and only bookings associated with that patient.
**Validates: Requirements 7.1**

**Property 18: Booking responses include sample state**
*For any* booking in the response, it should include the associated sample's current state and relevant timestamps.
**Validates: Requirements 7.2, 7.3**

**Property 19: Patients cannot access other patients' bookings**
*For any* patient user attempting to access another patient's booking, the request should be rejected with an authorization error.
**Validates: Requirements 7.4**

### Report Retrieval Properties

**Property 20: Reports are retrievable when ready**
*For any* sample in REPORTED state, the associated patient should be able to retrieve the report with test results and generation timestamp.
**Validates: Requirements 8.1, 8.4**

**Property 21: Premature report requests return errors**
*For any* sample not in REPORTED state, report retrieval requests should return an error indicating the report is not ready.
**Validates: Requirements 8.2**

**Property 22: Patients cannot access other patients' reports**
*For any* patient user attempting to access another patient's report, the request should be rejected with an authorization error.
**Validates: Requirements 8.3**

### Queue Time Estimation Properties

**Property 23: Estimation considers queue size and processing time**
*For any* sample, the processing time estimation should be calculated based on the number of samples ahead in the queue and the average processing time per test.
**Validates: Requirements 9.1**

**Property 24: Estimation respects queue order**
*For any* two samples in the same state, the sample with the earlier timestamp should have a lower or equal estimated processing time.
**Validates: Requirements 9.2**

**Property 25: Estimation updates as samples progress**
*For any* sample that transitions to a new state, the estimated processing time should be recalculated and should decrease or remain the same.
**Validates: Requirements 9.4**

### Admin Management Properties

**Property 26: Lab test creation persists all fields**
*For any* valid lab test data, creating a lab test should persist it with name, description, and average processing time.
**Validates: Requirements 10.1**

**Property 27: Time slot creation persists all fields**
*For any* valid time slot data, creating a time slot should persist it with date, time, and capacity.
**Validates: Requirements 10.2**

**Property 28: Capacity updates validate against bookings**
*For any* time slot with N existing bookings, updating capacity to less than N should be rejected with a validation error.
**Validates: Requirements 10.3**

**Property 29: Admin role grants full access**
*For any* user with ADMIN role, access to all management endpoints should be granted.
**Validates: Requirements 10.4**

### Error Handling Properties

**Property 30: Invalid input returns field-specific errors**
*For any* API request with invalid input data, the response should include validation errors specifying which fields are invalid.
**Validates: Requirements 11.1**

**Property 31: Constraint violations return safe errors**
*For any* operation that violates database constraints, the error response should be appropriate without exposing internal database details.
**Validates: Requirements 11.2**

**Property 32: Concurrent modifications return locking errors**
*For any* concurrent modification conflict on a versioned entity, the response should indicate an optimistic locking error.
**Validates: Requirements 11.3**

**Property 33: Unauthorized access returns auth errors**
*For any* unauthorized access attempt (missing or invalid token, insufficient permissions), the response should return an authentication or authorization error.
**Validates: Requirements 11.4**

## Error Handling

### Exception Handling Strategy

The system implements a global exception handler using `@ControllerAdvice` to provide consistent error responses across all endpoints.

#### Exception Types and HTTP Status Codes

| Exception Type | HTTP Status | Description |
|---------------|-------------|-------------|
| `ValidationException` | 400 Bad Request | Invalid input data |
| `ResourceNotFoundException` | 404 Not Found | Requested resource doesn't exist |
| `UnauthorizedException` | 401 Unauthorized | Missing or invalid authentication |
| `ForbiddenException` | 403 Forbidden | Insufficient permissions |
| `ConflictException` | 409 Conflict | Resource conflict (e.g., capacity exceeded) |
| `OptimisticLockException` | 409 Conflict | Concurrent modification detected |
| `InvalidStateTransitionException` | 400 Bad Request | Invalid sample state transition |

#### Error Response Format

```json
{
  "timestamp": "2024-01-15T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid state transition",
  "path": "/api/samples/123/status",
  "errors": [
    {
      "field": "newState",
      "message": "Cannot transition from BOOKED to IN_TEST"
    }
  ]
}
```

### Validation Strategy

- **Request DTOs**: Use Jakarta Bean Validation annotations (`@NotNull`, `@NotBlank`, `@Email`, `@Size`, etc.)
- **Business Logic Validation**: Implement in service layer (e.g., capacity checks, state transition validation)
- **Database Constraints**: Use JPA annotations and database constraints as last line of defense

### Logging Strategy

- **INFO**: Successful operations (user registration, booking creation, state transitions)
- **WARN**: Business rule violations (capacity exceeded, invalid transitions)
- **ERROR**: System errors (database failures, unexpected exceptions)
- **DEBUG**: Detailed operation flow for troubleshooting

## Testing Strategy

### Basic Testing Approach

The system will include minimal testing focused on validating core functionality:

- **Service Layer Tests**: Basic tests for critical business logic (state transitions, capacity validation)
- **Manual Testing**: Primary validation through API testing tools (Postman, curl)
- **Framework**: JUnit 5 for basic unit tests where necessary

**Key Areas for Basic Testing**:
- State transition validation (valid and invalid transitions)
- Booking capacity constraints
- Authorization checks

**Note**: The focus is on working backend code that can be demonstrated and explained, not comprehensive test coverage.

## Performance Considerations

### Concurrency Control

- **Optimistic Locking**: Use `@Version` on TimeSlot entity to prevent overbooking
- **Transaction Isolation**: Use appropriate isolation levels for booking operations
- **Retry Logic**: Implement retry mechanism for optimistic lock failures

### Asynchronous Processing

- **Thread Pool Configuration**: Configure `ThreadPoolTaskExecutor` with appropriate pool size
- **Async Method Execution**: Use `@Async` annotation on long-running operations
- **Non-blocking**: Ensure API responses return immediately while processing continues in background

### Database Optimization

- **Indexing**: Add indexes on frequently queried columns (username, slotTime, state, createdAt)
- **Lazy Loading**: Use `FetchType.LAZY` for relationships to avoid N+1 queries
- **Query Optimization**: Use JPQL with JOIN FETCH for queries requiring related entities

### Caching

Not implemented in this version. Focus is on core functionality.

## Security Considerations

### Authentication

- **Password Encryption**: Use BCrypt with appropriate strength factor (10-12)
- **JWT Security**: Use strong secret key, set appropriate expiration time (e.g., 24 hours)
- **Token Validation**: Validate token signature, expiration, and claims on every request

### Authorization

- **Role-Based Access Control**: Enforce role checks at service layer, not just controller
- **Resource Ownership**: Verify user owns resource before allowing access (bookings, reports)
- **Method Security**: Use `@PreAuthorize` annotations for additional security layer

### Input Validation

- **DTO Validation**: Validate all input at controller layer
- **SQL Injection Prevention**: Use parameterized queries (JPA handles this)
- **XSS Prevention**: Sanitize user input if displayed in frontend

### Data Protection

- **Sensitive Data**: Never log passwords or tokens
- **Error Messages**: Don't expose internal system details in error responses
- **HTTPS**: Enforce HTTPS in production (configuration outside application)

## Deployment Considerations

### Application Configuration

```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/lab_test_db
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# JPA
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=false

# JWT
jwt.secret=${JWT_SECRET}
jwt.expiration=86400000

# Async
spring.task.execution.pool.core-size=5
spring.task.execution.pool.max-size=10
spring.task.execution.pool.queue-capacity=100
```

### Environment Variables

- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password
- `JWT_SECRET`: Secret key for JWT signing (minimum 256 bits)

### Database Initialization

Use Spring Boot's `spring.jpa.hibernate.ddl-auto=update` for development to automatically create/update schema. For production, consider manual schema management.

## Future Enhancements

This is a backend-focused MVP. Potential improvements are intentionally kept minimal:

1. **Enhanced Validation**: More sophisticated input validation
2. **Pagination**: Add pagination for list endpoints
3. **Search/Filter**: Advanced filtering for bookings and samples
