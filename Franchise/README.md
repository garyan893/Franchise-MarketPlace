# Franchise Marketplace Platform - Full Stack Web Application

A complete full-stack application for managing franchise opportunities with separate platforms for vendors (business owners) and investors/customers.

## Technology Stack

### Backend
- **Framework**: Java Spring Boot 3.5.13
- **Authentication**: JWT (JSON Web Tokens) with Spring Security
- **ORM**: Hibernate (JPA)
- **Database**: MySQL
- **API**: RESTful APIs with Spring MVC
- **Build Tool**: Maven

### Frontend
- **Framework**: React 18+ with Functional Components and Hooks
- **HTTP Client**: Axios
- **Routing**: React Router v6
- **Styling**: CSS3
- **State Management**: React Context API

### Database
- **MySQL** with proper indexing and foreign key relationships

## Project Structure

```
Franchise/
├── src/
│   ├── main/
│   │   ├── java/com/Franchise/Franchise/
│   │   │   ├── FranchiseApplication.java          (Main Spring Boot Application)
│   │   │   ├── config/                             (Configuration classes)
│   │   │   │   ├── SecurityConfig.java            (Spring Security & JWT)
│   │   │   │   └── ModelMapperConfig.java         (DTO mapping configuration)
│   │   │   ├── controller/                         (REST Controllers)
│   │   │   │   ├── AuthController.java            (Authentication endpoints)
│   │   │   │   ├── FranchiseController.java       (Franchise management endpoints)
│   │   │   │   └── ApplicationController.java     (Application management endpoints)
│   │   │   ├── service/                            (Business Logic Layer)
│   │   │   │   ├── AuthService.java               (Authentication logic)
│   │   │   │   ├── FranchiseService.java          (Franchise management logic)
│   │   │   │   └── ApplicationService.java        (Application logic)
│   │   │   ├── repository/                         (Data Access Layer)
│   │   │   │   ├── UserRepository.java
│   │   │   │   ├── FranchiseRepository.java
│   │   │   │   ├── FranchiseImageRepository.java
│   │   │   │   └── ApplicationRepository.java
│   │   │   ├── entity/                             (JPA Entities)
│   │   │   │   ├── User.java
│   │   │   │   ├── UserRole.java
│   │   │   │   ├── Franchise.java
│   │   │   │   ├── FranchiseImage.java
│   │   │   │   ├── Application.java
│   │   │   │   └── ApplicationStatus.java
│   │   │   ├── dto/                                (Data Transfer Objects)
│   │   │   │   ├── UserDTO.java
│   │   │   │   ├── FranchiseDTO.java
│   │   │   │   ├── FranchiseImageDTO.java
│   │   │   │   ├── ApplicationDTO.java
│   │   │   │   ├── RegisterRequestDTO.java
│   │   │   │   ├── LoginRequestDTO.java
│   │   │   │   ├── LoginResponseDTO.java
│   │   │   │   └── ApiResponseDTO.java
│   │   │   ├── exception/                          (Custom Exceptions & Global Handler)
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── DuplicateEmailException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   ├── security/                           (JWT & Security Classes)
│   │   │   │   ├── AuthUserDetailsService.java
│   │   │   │   └── JwtAuthenticationFilter.java
│   │   │   └── util/                               (Utility Classes)
│   │   │       └── JwtUtil.java                   (JWT token generation/validation)
│   │   └── resources/
│   │       └── application.properties             (Configuration properties)
│   └── test/
│       └── java/com/Franchise/Franchise/
│           └── FranchiseApplicationTests.java
├── pom.xml                                         (Maven dependencies)
└── database-schema.sql                            (Database schema)

frontend/
├── src/
│   ├── components/                                 (React Components)
│   │   ├── Login.jsx                              (Login page)
│   │   ├── Register.jsx                           (Registration page)
│   │   ├── Home.jsx                               (Franchise listing & search)
│   │   ├── FranchiseDetail.jsx                    (Franchise details & apply)
│   │   ├── UserDashboard.jsx                      (User applications dashboard)
│   │   └── VendorDashboard.jsx                    (Vendor franchises & applications dashboard)
│   ├── context/
│   │   └── AuthContext.jsx                        (Authentication context)
│   ├── services/
│   │   └── apiClient.js                           (Axios client with API methods)
│   ├── styles/                                     (CSS files)
│   │   ├── Auth.css
│   │   ├── Home.css
│   │   ├── FranchiseDetail.css
│   │   └── Dashboard.css
│   ├── App.jsx                                     (Main App component)
│   ├── App.css
│   └── index.jsx
└── package.json
```

## Database Schema

### Users Table
- Stores user information (vendors and investors)
- Roles: ROLE_VENDOR, ROLE_USER
- Includes location, phone, and profile information

### Franchises Table
- Stores franchise listings
- Related to Users (vendor) via foreign key
- Includes investment range, ROI, location, and support information

### Franchise Images Table
- Stores images for franchises
- Multiple images per franchise
- Primary image flag for main display

### Applications Table
- Stores applications from users for franchises
- Status: PENDING, APPROVED, REJECTED
- Tracks timestamps for all statuses

## API Endpoints

### Authentication Endpoints
```
POST   /api/v1/auth/register      - Register new user
POST   /api/v1/auth/login         - Login user (returns JWT token)
GET    /api/v1/auth/profile       - Get user profile (authenticated)
PUT    /api/v1/auth/profile       - Update user profile (authenticated)
```

### Franchise Endpoints
```
GET    /api/v1/franchises                  - Get all active franchises (paginated)
GET    /api/v1/franchises/{id}             - Get franchise details
GET    /api/v1/franchises/search            - Search franchises with filters
POST   /api/v1/franchises                  - Create new franchise (vendor only)
PUT    /api/v1/franchises/{id}             - Update franchise (vendor only)
DELETE /api/v1/franchises/{id}             - Delete franchise (vendor only)
GET    /api/v1/franchises/vendor/my-franchises - Get vendor's franchises
POST   /api/v1/franchises/{id}/images      - Add image to franchise (vendor only)
```

### Application Endpoints
```
POST   /api/v1/applications/franchise/{franchiseId}     - Apply for franchise
GET    /api/v1/applications/{id}                        - Get application details
GET    /api/v1/applications/my-applications             - Get user's applications
GET    /api/v1/applications/vendor/received             - Get applications received by vendor
GET    /api/v1/applications/franchise/{franchiseId}     - Get franchise applications
POST   /api/v1/applications/{applicationId}/approve     - Approve application (vendor only)
POST   /api/v1/applications/{applicationId}/reject      - Reject application (vendor only)
```

## Setup Instructions

### Backend Setup

1. **Prerequisites**
   - Java 21 or higher
   - MySQL Server running
   - Maven 3.6 or higher

2. **Database Setup**
   - Create MySQL database: `franchise_marketplace`
   - Run the SQL schema file: `database-schema.sql`

3. **Application Configuration**
   - Update `src/main/resources/application.properties`:
     ```properties
     spring.datasource.url=jdbc:mysql://localhost:3306/franchise_marketplace
     spring.datasource.username=root
     spring.datasource.password=your_password
     jwt.secret=your_secret_key_at_least_32_chars
     ```

4. **Build and Run**
   ```bash
   cd Franchise
   mvn clean install
   mvn spring-boot:run
   ```
   - Backend runs on: `http://localhost:8080`

### Frontend Setup

1. **Prerequisites**
   - Node.js 16+ and npm

2. **Installation**
   ```bash
   cd frontend
   npm install
   ```

3. **Configuration**
   - Create `.env` file:
     ```
     REACT_APP_API_URL=http://localhost:8080/api/v1
     ```

4. **Run Development Server**
   ```bash
   npm start
   ```
   - Frontend runs on: `http://localhost:3000`

## Key Features

### For Vendors
- Register and create multiple franchise listings
- Manage franchise details (title, description, investment range, ROI, location, etc.)
- Upload images for franchises
- View applications received from potential investors
- Approve or reject applications with comments
- Dashboard with franchises and applications statistics

### For Investors/Users
- Browse all available franchise opportunities
- Search and filter franchises by:
  - Category
  - Location (city, state)
  - Investment budget
- View detailed franchise information
- Apply for franchises with proposed investment amount
- Track application status (pending, approved, rejected)
- View vendor feedback and comments
- Manage saved franchises

### Security Features
- JWT-based authentication
- Role-based authorization (ROLE_VENDOR, ROLE_USER)
- Password encryption using BCrypt
- Secure endpoints with Spring Security
- CORS configuration for cross-origin requests

## Best Practices Implemented

1. **Clean Architecture**
   - Clear separation of concerns (Controller, Service, Repository)
   - DTOs for data transfer
   - Custom exceptions for error handling

2. **Error Handling**
   - Global exception handler with detailed error messages
   - Validation on both backend and frontend
   - Proper HTTP status codes

3. **Security**
   - JWT token-based authentication
   - Password hashing with BCrypt
   - Role-based access control
   - CORS configuration

4. **Database Design**
   - Proper indexing on frequently queried columns
   - Foreign key relationships
   - Unique constraints for integrity
   - Timestamps for audit trail

5. **API Design**
   - RESTful endpoints
   - Pagination support
   - Consistent response format
   - Proper HTTP methods and status codes

6. **Frontend Best Practices**
   - Functional components with hooks
   - Context API for state management
   - Axios interceptors for API calls
   - Protected routes based on user roles
   - Responsive design

7. **Code Quality**
   - Logging with SLF4J
   - Proper naming conventions
   - Comprehensive DTOs and entities
   - Reusable components

## Sample Data

To test the application, you can insert sample data:

```sql
-- Insert sample vendor
INSERT INTO users (email, password, name, role, city, state, country, is_active)
VALUES ('vendor1@example.com', '$2a$10$YOUR_ENCRYPTED_PASSWORD', 'Tech Franchises Inc', 'ROLE_VENDOR', 'New York', 'NY', 'USA', true);

-- Insert sample user
INSERT INTO users (email, password, name, role, city, state, country, is_active)
VALUES ('investor1@example.com', '$2a$10$YOUR_ENCRYPTED_PASSWORD', 'John Investor', 'ROLE_USER', 'Los Angeles', 'CA', 'USA', true);

-- Insert sample franchise
INSERT INTO franchises (title, description, category, investment_min, investment_max, expected_roi, city, state, country, is_active, vendor_id)
VALUES ('Quick Coffee Shop', 'Premium coffee franchise opportunity', 'Food & Beverage', 50000, 150000, 25, 'New York', 'NY', 'USA', true, 1);
```

**Note**: Passwords should be encrypted using BCrypt before insertion.

## Future Enhancements

1. Payment integration for franchise fees
2. Email notifications for applications
3. Review and rating system
4. Advanced search filters and saved searches
5. Admin dashboard for platform management
6. Analytics and reporting
7. Video tutorials and support documentation
8. Mobile app development
9. Social media integration
10. Real-time chat between vendors and investors

## Troubleshooting

### Common Issues

1. **JWT Token Expired**
   - Token expires after 1 hour by default
   - User needs to login again

2. **CORS Errors**
   - Check if frontend URL is in CORS allowed origins in SecurityConfig
   - Update `application.properties` if needed

3. **Database Connection Issues**
   - Verify MySQL is running
   - Check credentials in `application.properties`
   - Ensure database `franchise_marketplace` exists

4. **Port Already in Use**
   - Change port in `application.properties`: `server.port=8081`
   - Or kill the process using the port

## Support & Documentation

For more information, refer to:
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [React Documentation](https://react.dev)
- [JWT.io](https://jwt.io)
- [MySQL Documentation](https://dev.mysql.com/doc/)

## License

This project is open source and available for learning and educational purposes.
