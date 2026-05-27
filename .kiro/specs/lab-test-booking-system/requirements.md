# Requirements Document

## Introduction

The Smart Lab Test Booking & Sample Queue Management System is a backend-focused application that manages the complete lifecycle of laboratory test samples from initial booking through report generation. The system handles concurrent booking requests, manages multi-stage sample processing queues, and provides dynamic queue time estimation. Built with Java and Spring Boot, it demonstrates production-grade backend engineering practices including clean architecture, RESTful API design, concurrency control, and asynchronous processing.

## Glossary

- **System**: The Smart Lab Test Booking & Sample Queue Management System
- **User**: Any authenticated person interacting with the System (Patient, Lab Technician, or Admin)
- **Patient**: A User role that can book lab tests and view reports
- **Lab Technician**: A User role that can update sample statuses and manage testing workflows
- **Admin**: A User role with full system access and management capabilities
- **Booking**: A reservation for a lab test at a specific time slot
- **Time Slot**: A specific date and time period with limited capacity for test bookings
- **Sample**: A physical specimen associated with a Booking that moves through processing stages
- **Sample State**: The current processing stage of a Sample (BOOKED, COLLECTED, IN_TEST, COMPLETED, REPORTED)
- **Queue**: A logical collection of Samples at a specific Sample State awaiting processing
- **Report**: The final test results document generated for a completed Sample
- **JWT**: JSON Web Token used for authentication
- **Optimistic Locking**: A concurrency control mechanism that prevents conflicting updates

## Requirements

### Requirement 1

**User Story:** As a Patient, I want to register and authenticate with the system, so that I can securely book lab tests and access my reports.

#### Acceptance Criteria

1. WHEN a new user submits registration information THEN the System SHALL create a user account with encrypted credentials and assigned role
2. WHEN a user submits valid credentials THEN the System SHALL generate and return a JWT token for subsequent requests
3. WHEN a user submits invalid credentials THEN the System SHALL reject the authentication attempt and return an error message
4. WHEN an authenticated request includes a valid JWT token THEN the System SHALL authorize the request based on the user's role
5. WHERE a user has the PATIENT role THEN the System SHALL restrict access to patient-specific operations only

### Requirement 2

**User Story:** As a Patient, I want to view available time slots for lab tests, so that I can choose a convenient booking time.

#### Acceptance Criteria

1. WHEN a Patient requests available time slots for a specific date range THEN the System SHALL return all time slots with remaining capacity
2. WHEN displaying time slots THEN the System SHALL include the slot time, total capacity, and remaining capacity
3. WHEN a time slot reaches full capacity THEN the System SHALL exclude it from available slots
4. WHEN a Patient requests time slots without authentication THEN the System SHALL reject the request

### Requirement 3

**User Story:** As a Patient, I want to book a lab test at an available time slot, so that I can schedule my test appointment.

#### Acceptance Criteria

1. WHEN a Patient submits a booking request for an available time slot THEN the System SHALL create a Booking and associated Sample with BOOKED state
2. WHEN multiple Patients attempt to book the same time slot simultaneously THEN the System SHALL use optimistic locking to prevent overbooking
3. WHEN a booking request would exceed time slot capacity THEN the System SHALL reject the request and return an error
4. WHEN a booking is successfully created THEN the System SHALL decrement the time slot's remaining capacity by one
5. WHEN a booking is created THEN the System SHALL persist the Booking and Sample in a single transaction

### Requirement 4

**User Story:** As a Lab Technician, I want to update sample statuses through valid state transitions, so that I can track samples through the testing workflow.

#### Acceptance Criteria

1. WHEN a Lab Technician updates a Sample from BOOKED to COLLECTED THEN the System SHALL transition the state and record the timestamp
2. WHEN a Lab Technician updates a Sample from COLLECTED to IN_TEST THEN the System SHALL transition the state and initiate asynchronous testing
3. WHEN a Lab Technician attempts an invalid state transition THEN the System SHALL reject the update and return an error
4. WHEN a Sample reaches COMPLETED state THEN the System SHALL trigger asynchronous report generation
5. WHEN a Report is generated THEN the System SHALL transition the Sample to REPORTED state

### Requirement 5

**User Story:** As a Lab Technician, I want to view samples in each processing queue, so that I can manage the testing workflow efficiently.

#### Acceptance Criteria

1. WHEN a Lab Technician requests samples by state THEN the System SHALL return all Samples matching that Sample State
2. WHEN displaying queue samples THEN the System SHALL include booking details, patient information, and timestamps
3. WHEN a Lab Technician requests the COLLECTED queue THEN the System SHALL return all Samples awaiting testing
4. WHEN a Lab Technician requests the IN_TEST queue THEN the System SHALL return all Samples currently being processed

### Requirement 6

**User Story:** As a Lab Technician, I want the system to process tests asynchronously, so that sample status updates do not block the API response.

#### Acceptance Criteria

1. WHEN a Sample transitions to IN_TEST state THEN the System SHALL process the test asynchronously without blocking the API response
2. WHEN asynchronous testing completes THEN the System SHALL update the Sample state to COMPLETED
3. WHEN a Sample transitions to COMPLETED state THEN the System SHALL generate the Report asynchronously
4. WHEN report generation completes THEN the System SHALL update the Sample state to REPORTED

### Requirement 7

**User Story:** As a Patient, I want to view my booking history and sample statuses, so that I can track the progress of my lab tests.

#### Acceptance Criteria

1. WHEN a Patient requests their bookings THEN the System SHALL return only Bookings associated with that Patient
2. WHEN displaying bookings THEN the System SHALL include the associated Sample state and timestamps
3. WHEN a Patient requests a specific booking THEN the System SHALL return detailed information including current Sample State
4. WHEN a Patient attempts to view another Patient's bookings THEN the System SHALL reject the request

### Requirement 8

**User Story:** As a Patient, I want to retrieve my test report when available, so that I can access my lab results.

#### Acceptance Criteria

1. WHEN a Patient requests a Report for their Sample THEN the System SHALL return the Report if the Sample is in REPORTED state
2. WHEN a Patient requests a Report for a Sample not yet reported THEN the System SHALL return an error indicating the report is not ready
3. WHEN a Patient attempts to access another Patient's Report THEN the System SHALL reject the request
4. WHEN a Report is retrieved THEN the System SHALL include test results and generation timestamp

### Requirement 9

**User Story:** As a Patient, I want to see estimated processing time for my sample, so that I can anticipate when my results will be ready.

#### Acceptance Criteria

1. WHEN a Patient requests processing time estimation for their Sample THEN the System SHALL calculate the estimate based on current queue size and average processing time
2. WHEN calculating estimation THEN the System SHALL consider all Samples ahead in the queue with earlier timestamps
3. WHEN the queue is empty THEN the System SHALL return a minimum baseline processing time
4. WHEN a Sample moves to a new state THEN the System SHALL recalculate the estimation for remaining stages

### Requirement 10

**User Story:** As an Admin, I want to manage lab tests and time slots, so that I can configure the system for operational needs.

#### Acceptance Criteria

1. WHEN an Admin creates a lab test definition THEN the System SHALL persist the test with name, description, and default processing time
2. WHEN an Admin creates time slots THEN the System SHALL persist slots with date, time, and capacity
3. WHEN an Admin updates time slot capacity THEN the System SHALL validate that new capacity is not less than current bookings
4. WHERE a User has the ADMIN role THEN the System SHALL grant access to all management operations

### Requirement 11

**User Story:** As a developer, I want the system to handle errors gracefully with proper validation, so that invalid operations are prevented and clearly communicated.

#### Acceptance Criteria

1. WHEN any API receives invalid input data THEN the System SHALL return a validation error with specific field errors
2. WHEN a database constraint violation occurs THEN the System SHALL return an appropriate error message without exposing internal details
3. WHEN a concurrent modification conflict occurs THEN the System SHALL return an optimistic locking error
4. WHEN an unauthorized access attempt occurs THEN the System SHALL return an authentication or authorization error
5. WHEN any exception occurs THEN the System SHALL log the error details for debugging purposes

### Requirement 12

**User Story:** As a developer, I want the system to follow clean architecture principles, so that the codebase is maintainable and scalable.

#### Acceptance Criteria

1. WHEN implementing API endpoints THEN the System SHALL use a Controller layer that delegates to Service layer
2. WHEN implementing business logic THEN the System SHALL use a Service layer that delegates to Repository layer
3. WHEN implementing data access THEN the System SHALL use a Repository layer that interacts with the database
4. WHEN defining entities THEN the System SHALL establish proper relationships using JPA annotations
5. WHEN implementing cross-cutting concerns THEN the System SHALL use appropriate Spring Boot features such as exception handlers and interceptors
