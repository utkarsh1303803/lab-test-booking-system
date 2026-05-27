# Implementation Plan

- [x] 1. Set up Spring Boot project structure





  - Create Maven project with Spring Boot 3.x
  - Add dependencies: Spring Web, Spring Data JPA, MySQL Driver, Spring Security, Lombok, Validation
  - Configure application.properties for MySQL connection
  - Set up base package structure (controller, service, repository, entity, dto, config, exception)
  - _Requirements: 12.1, 12.2, 12.3_

- [x] 2. Implement core domain entities and enums



  - Create UserRole enum (PATIENT, LAB_TECHNICIAN, ADMIN)
  - Create SampleState enum (BOOKED, COLLECTED, IN_TEST, COMPLETED, REPORTED)
  - Create User entity with JPA annotations and relationships
  - Create LabTest entity with processing time field
  - Create TimeSlot entity with optimistic locking (@Version)
  - Create Booking entity with relationships to User, TimeSlot, and LabTest
  - Create Sample entity with state field and timestamps
  - Create Report entity with relationship to Sample
  - _Requirements: 12.4, 1.1, 3.1, 4.1_

- [x] 3. Create repository interfaces



  - Create UserRepository with findByUsername and existsByUsername methods
  - Create LabTestRepository with findByName method
  - Create TimeSlotRepository with query for available slots
  - Create BookingRepository with findByUser and countByTimeSlot methods
  - Create SampleRepository with findByState and timestamp queries
  - Create ReportRepository with findBySample method
  - _Requirements: 12.3_

- [x] 4. Implement JWT authentication infrastructure



  - Create JwtTokenProvider utility class for token generation and validation
  - Create JwtAuthenticationFilter to intercept and validate requests
  - Create SecurityConfig to configure Spring Security with JWT
  - Define public endpoints (register, login) and protected endpoints
  - _Requirements: 1.2, 1.4_

- [x] 5. Implement authentication service and DTOs



  - Create RegisterRequest and LoginRequest DTOs with validation
  - Create AuthResponse DTO with JWT token
  - Create AuthService with registerUser method (password encryption with BCrypt)
  - Implement authenticateUser method to validate credentials and generate JWT
  - _Requirements: 1.1, 1.2, 1.3_

- [x] 6. Create authentication controller
  - Create AuthController with POST /api/auth/register endpoint
  - Implement POST /api/auth/login endpoint
  - Add input validation and error handling
  - _Requirements: 1.1, 1.2, 1.3_

- [x] 7. Implement global exception handling
  - Create custom exception classes (ValidationException, ResourceNotFoundException, UnauthorizedException, ForbiddenException, ConflictException, InvalidStateTransitionException)
  - Create GlobalExceptionHandler with @ControllerAdvice
  - Implement exception handlers for each exception type with appropriate HTTP status codes
  - Create ErrorResponse DTO with timestamp, status, error, message, and path fields
  - _Requirements: 11.1, 11.2, 11.3, 11.4_

- [x] 8. Implement time slot and booking services


  - Create TimeSlotRequest and TimeSlotResponse DTOs
  - Create BookingRequest and BookingResponse DTOs
  - Create AdminService with createTimeSlots and updateTimeSlotCapacity methods
  - Implement capacity validation in updateTimeSlotCapacity
  - Create BookingService with getAvailableTimeSlots method
  - Implement createBooking method with optimistic locking and capacity check
  - Ensure booking and sample creation in single transaction
  - _Requirements: 2.1, 2.2, 3.1, 3.2, 3.3, 3.4, 3.5, 10.2, 10.3_

- [x] 9. Create booking and admin controllers


  - Create BookingController with GET /api/bookings/slots endpoint
  - Implement POST /api/bookings endpoint with @PreAuthorize for PATIENT role
  - Create AdminController with POST /api/admin/time-slots endpoint
  - Implement PUT /api/admin/time-slots/{id} endpoint with @PreAuthorize for ADMIN role
  - Add POST /api/admin/lab-tests endpoint for creating lab test definitions
  - _Requirements: 2.1, 2.4, 3.1, 10.1, 10.2, 10.3, 10.4_

- [x] 10. Implement sample state transition logic


  - Create SampleStateTransitionValidator utility to validate state transitions
  - Define valid transition rules (BOOKED→COLLECTED, COLLECTED→IN_TEST, IN_TEST→COMPLETED, COMPLETED→REPORTED)
  - Create UpdateSampleStatusRequest DTO
  - Create SampleService with updateSampleStatus method
  - Implement state transition validation and timestamp recording
  - Throw InvalidStateTransitionException for invalid transitions
  - _Requirements: 4.1, 4.2, 4.3_



- [x] 11. Implement asynchronous processing infrastructure
  - Create AsyncConfig with @EnableAsync and ThreadPoolTaskExecutor configuration
  - Set core pool size, max pool size, and queue capacity
  - Create TestProcessingService with @Async methods
  - Implement processTestAsync method to simulate test processing with delay
  - Implement generateReportAsync method to create report with simulated results
  - _Requirements: 6.1, 6.2, 6.3, 6.4_

- [x] 12. Integrate async processing with state transitions


  - Update SampleService.updateSampleStatus to trigger processTestAsync when transitioning to IN_TEST
  - Ensure processTestAsync updates sample to COMPLETED state after processing
  - Trigger generateReportAsync when sample reaches COMPLETED state
  - Ensure generateReportAsync creates Report entity and updates sample to REPORTED state
  - _Requirements: 4.2, 4.4, 4.5, 6.1, 6.2, 6.3, 6.4_

- [x] 13. Implement queue management endpoints


  - Create SampleQueueResponse DTO with booking, patient, and timestamp details
  - Add getSamplesByState method to SampleService
  - Create SampleController with GET /api/samples/queue/{state} endpoint
  - Implement PUT /api/samples/{id}/status endpoint with @PreAuthorize for LAB_TECHNICIAN role
  - _Requirements: 5.1, 5.2, 5.3, 5.4_



- [x] 14. Implement booking history and authorization
  - Add getUserBookings method to BookingService
  - Add getBookingById method with ownership verification
  - Add GET /api/bookings endpoint to BookingController for user's bookings
  - Add GET /api/bookings/{id} endpoint with authorization check
  - Ensure patients can only access their own bookings
  - _Requirements: 7.1, 7.2, 7.3, 7.4_

- [x] 15. Implement report retrieval with authorization


  - Create ReportResponse DTO with test results and timestamp
  - Create ReportService with getReportBySampleId method
  - Verify sample is in REPORTED state before returning report
  - Verify requesting user owns the sample
  - Create ReportController with GET /api/reports/{sampleId} endpoint
  - Return appropriate errors for premature requests or unauthorized access
  - _Requirements: 8.1, 8.2, 8.3, 8.4_

- [x] 16. Implement dynamic queue time estimation


  - Create ProcessingEstimationResponse DTO
  - Add getProcessingTimeEstimation method to SampleService
  - Calculate estimate based on samples ahead in queue with earlier timestamps
  - Use lab test's average processing time in calculation
  - Return baseline time for empty queue
  - Add GET /api/samples/{id}/estimation endpoint to SampleController
  - _Requirements: 9.1, 9.2, 9.3, 9.4_

- [x] 17. Add role-based authorization checks


  - Verify PATIENT role can only access patient endpoints
  - Verify LAB_TECHNICIAN role can access sample management endpoints
  - Verify ADMIN role can access all management endpoints
  - Add @PreAuthorize annotations to all protected endpoints
  - Test authorization with different roles
  - _Requirements: 1.5, 10.4_

- [x] 18. Create minimal frontend for testing
  - Create simple HTML page with forms for registration and login
  - Add form for viewing available time slots
  - Add form for creating bookings
  - Add form for lab technicians to update sample status
  - Add form for viewing reports
  - Use vanilla JavaScript to make API calls with JWT token
  - Focus on functionality, not styling
  - _Requirements: N/A (Testing support)_

- [ ] 19. Add logging and final validation
  - Add SLF4J logging statements for key operations (registration, booking, state transitions)
  - Log errors with appropriate levels (WARN for business rule violations, ERROR for system errors)
  - Test all endpoints manually with Postman or curl
  - Verify concurrent booking scenario with multiple requests
  - Verify async processing completes correctly
  - Verify state transition validation works
  - Verify authorization prevents unauthorized access
  - _Requirements: 11.5_

- [x] 20. Create database initialization data
  - Create data initialization class with @PostConstruct or CommandLineRunner
  - Add sample lab tests (Blood Test, X-Ray, MRI) with processing times
  - Add sample time slots for testing
  - Add sample users for each role (patient, technician, admin)
  - _Requirements: N/A (Testing support)_
