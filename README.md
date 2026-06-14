# 🧪 Lab Test Booking System

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen?style=for-the-badge&logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-8.x-blue?style=for-the-badge&logo=mysql)
![JWT](https://img.shields.io/badge/JWT-Auth-black?style=for-the-badge&logo=jsonwebtokens)
![React](https://img.shields.io/badge/React-18-61DAFB?style=for-the-badge&logo=react)

**A modern, intelligent lab test booking and sample queue management system with real-time processing estimation**

[Features](#-features) • [Quick Start](#-quick-start) • [API Docs](#-api-documentation) • [Tech Stack](#-tech-stack) • [Demo](#-demo)

</div>

---

## 🌟 Features

### For Patients
- 🗓️ **Smart Booking** - View available time slots and book lab tests
- 📊 **Real-time Tracking** - Monitor sample status from collection to report
- ⏱️ **Processing Estimation** - Get estimated wait times for your test results
- 📄 **Digital Reports** - Access your test reports securely online

### For Lab Technicians
- 🔬 **Sample Queue Management** - Prioritized queue based on test type and booking time
- 📋 **Status Updates** - Update sample status through the workflow
- 📈 **Workload Visibility** - View pending samples by state

### For Administrators
- 🏥 **Lab Test Management** - Create and manage different types of lab tests
- 🕐 **Time Slot Configuration** - Set up available time slots with capacity limits
- 👥 **User Management** - Role-based access control (Admin, Technician, Patient)
- 📊 **Multi-lab Support** - Manage multiple laboratories

---

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.x
- Node.js 16+ (for frontend)

### Backend Setup

1. **Clone the repository**
   ```bash
   git clone https://github.com/utkarsh1303803/lab-test-booking-system.git
   cd lab-test-booking-system
   ```

2. **Configure Database**
   
   Create a MySQL database:
   ```sql
   CREATE DATABASE lab_test_db;
   ```

3. **Set Environment Variables**
   ```bash
   export DB_USERNAME=root
   export DB_PASSWORD=your_password
   export JWT_SECRET=your-secret-key-min-256-bits
   ```

   Or update `src/main/resources/application.properties`

4. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

   Backend API will be available at `http://localhost:8080`

### Frontend Setup

1. **Navigate to frontend directory**
   ```bash
   cd frontend
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Run development server**
   ```bash
   npm run dev
   ```

   Frontend will be available at `http://localhost:5173`

---

## 🎯 Demo

### Default Test Users

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin1` | `password123` |
| Lab Technician | `tech1` | `password123` |
| Patient | `patient1` | `password123` |

---

## 📚 API Documentation

### Authentication Endpoints

```http
POST /api/auth/register - Register new user
POST /api/auth/login    - Login and get JWT token
```

### Patient Endpoints

```http
GET  /api/bookings/slots      - View available time slots
POST /api/bookings            - Create a booking
GET  /api/bookings            - View my bookings
GET  /api/reports/{sampleId}  - Get test report
GET  /api/samples/{id}/estimation - Get processing time estimate
```

### Technician Endpoints

```http
GET /api/samples/queue/{state}    - View sample queue by state
PUT /api/samples/{id}/status      - Update sample status
```

### Admin Endpoints

```http
POST /api/admin/lab-tests             - Create lab test
POST /api/admin/time-slots            - Create time slot
PUT  /api/admin/time-slots/{id}       - Update slot capacity
POST /api/admin/laboratories          - Create laboratory
GET  /api/admin/laboratories          - List laboratories
```

For complete API documentation with request/response examples, visit the OpenAPI documentation at `/swagger-ui.html` when running the application.

---

## 🛠️ Tech Stack

### Backend
- **Framework:** Spring Boot 3.2.0
- **Language:** Java 17
- **Security:** Spring Security + JWT
- **Database:** MySQL 8.x with Spring Data JPA
- **Build Tool:** Maven
- **Additional:** Lombok, Bean Validation

### Frontend
- **Framework:** React 18
- **Build Tool:** Vite
- **Styling:** Modern CSS3

---

## 📁 Project Structure

```
lab-test-booking-system/
├── src/main/java/com/labtest/
│   ├── config/           # Security, JWT, async configuration
│   ├── controller/       # REST API controllers
│   ├── dto/              # Request/Response objects
│   ├── entity/           # JPA entities
│   ├── exception/        # Custom exceptions & global handler
│   ├── repository/       # Data access layer
│   ├── service/          # Business logic
│   └── util/             # Helper utilities
├── frontend/
│   └── src/
│       ├── components/   # React components
│       ├── services/     # API service layer
│       └── styles/       # CSS styles
└── pom.xml              # Maven configuration
```

---

## 🔒 Security

- JWT-based authentication with secure token generation
- Role-based access control (RBAC)
- Password encryption with BCrypt
- Protected endpoints with Spring Security
- CORS configuration for frontend integration

---

## 🎨 Key Highlights

- ✅ **Smart Queue Management** - Priority-based sample processing
- ✅ **Real-time Estimation** - Calculate wait times based on queue position
- ✅ **State Machine** - Validated sample state transitions
- ✅ **Multi-laboratory Support** - Scalable to multiple lab locations
- ✅ **RESTful API** - Clean, well-documented API design
- ✅ **Responsive UI** - Modern, mobile-friendly interface

---

## 📝 License

This project is open source and available for educational purposes.

---

## 👤 Author

**Utkarsh**

- GitHub: [@utkarsh1303803](https://github.com/utkarsh1303803)

---

<div align="center">

**⭐ Star this repo if you find it helpful!**

Made with ❤️ using Spring Boot and React

</div>
