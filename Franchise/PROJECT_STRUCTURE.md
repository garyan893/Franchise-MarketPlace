# Project Structure Overview

## Complete Directory Structure

```
Franchise/
│
├── src/
│   ├── main/
│   │   ├── java/com/Franchise/Franchise/
│   │   │   │
│   │   │   ├── FranchiseApplication.java
│   │   │   │   └── Main Spring Boot application entry point
│   │   │   │
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java
│   │   │   │   │   └── Spring Security & JWT configuration
│   │   │   │   │   └── Enable method-level security
│   │   │   │   │   └── Configure CORS
│   │   │   │   └── ModelMapperConfig.java
│   │   │   │       └── DTO to Entity mapping configuration
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   │   ├── POST   /api/v1/auth/register
│   │   │   │   │   ├── POST   /api/v1/auth/login
│   │   │   │   │   ├── GET    /api/v1/auth/profile
│   │   │   │   │   └── PUT    /api/v1/auth/profile
│   │   │   │   │
│   │   │   │   ├── FranchiseController.java
│   │   │   │   │   ├── GET    /api/v1/franchises
│   │   │   │   │   ├── GET    /api/v1/franchises/{id}
│   │   │   │   │   ├── GET    /api/v1/franchises/search
│   │   │   │   │   ├── POST   /api/v1/franchises (vendor)
│   │   │   │   │   ├── PUT    /api/v1/franchises/{id} (vendor)
│   │   │   │   │   ├── DELETE /api/v1/franchises/{id} (vendor)
│   │   │   │   │   ├── GET    /api/v1/franchises/vendor/my-franchises (vendor)
│   │   │   │   │   └── POST   /api/v1/franchises/{id}/images (vendor)
│   │   │   │   │
│   │   │   │   └── ApplicationController.java
│   │   │   │       ├── POST   /api/v1/applications/franchise/{id} (user)
│   │   │   │       ├── GET    /api/v1/applications/{id}
│   │   │   │       ├── GET    /api/v1/applications/my-applications (user)
│   │   │   │       ├── GET    /api/v1/applications/vendor/received (vendor)
│   │   │   │       ├── GET    /api/v1/applications/franchise/{id} (vendor)
│   │   │   │       ├── POST   /api/v1/applications/{id}/approve (vendor)
│   │   │   │       └── POST   /api/v1/applications/{id}/reject (vendor)
│   │   │   │
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   │   ├── register()
│   │   │   │   │   ├── login()
│   │   │   │   │   ├── getUserProfile()
│   │   │   │   │   └── updateUserProfile()
│   │   │   │   │
│   │   │   │   ├── FranchiseService.java
│   │   │   │   │   ├── createFranchise()
│   │   │   │   │   ├── updateFranchise()
│   │   │   │   │   ├── deleteFranchise()
│   │   │   │   │   ├── getFranchiseById()
│   │   │   │   │   ├── getAllActiveFranchises()
│   │   │   │   │   ├── searchFranchises()
│   │   │   │   │   ├── getFranchisesByVendor()
│   │   │   │   │   └── addFranchiseImage()
│   │   │   │   │
│   │   │   │   └── ApplicationService.java
│   │   │   │       ├── applyForFranchise()
│   │   │   │       ├── getApplicationById()
│   │   │   │       ├── getApplicationsByApplicant()
│   │   │   │       ├── getApplicationsByVendor()
│   │   │   │       ├── getApplicationsByFranchise()
│   │   │   │       ├── approveApplication()
│   │   │   │       └── rejectApplication()
│   │   │   │
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   │   ├── findByEmail()
│   │   │   │   │   └── existsByEmail()
│   │   │   │   │
│   │   │   │   ├── FranchiseRepository.java
│   │   │   │   │   ├── findByVendorId()
│   │   │   │   │   ├── findByIsActiveTrue()
│   │   │   │   │   ├── searchFranchises() [Custom query]
│   │   │   │   │   ├── findByCategory()
│   │   │   │   │   ├── findByCity()
│   │   │   │   │   └── findByState()
│   │   │   │   │
│   │   │   │   ├── FranchiseImageRepository.java
│   │   │   │   │   └── findByFranchiseId()
│   │   │   │   │
│   │   │   │   └── ApplicationRepository.java
│   │   │   │       ├── findByApplicantId()
│   │   │   │       ├── findByVendorId() [Custom query]
│   │   │   │       ├── findByFranchiseId()
│   │   │   │       ├── findByStatus()
│   │   │   │       ├── findByFranchiseIdAndStatus()
│   │   │   │       ├── findByApplicantIdAndFranchiseId()
│   │   │   │       └── countByFranchiseIdAndStatus() [Custom query]
│   │   │   │
│   │   │   ├── entity/
│   │   │   │   ├── User.java
│   │   │   │   │   ├── @Entity mapping to 'users' table
│   │   │   │   │   ├── id, email, password, name, role
│   │   │   │   │   ├── phone, city, state, country, bio
│   │   │   │   │   ├── isActive, emailVerified, createdAt, updatedAt
│   │   │   │   │   ├── @OneToMany franchises
│   │   │   │   │   └── @OneToMany applications
│   │   │   │   │
│   │   │   │   ├── UserRole.java
│   │   │   │   │   ├── ROLE_VENDOR
│   │   │   │   │   └── ROLE_USER
│   │   │   │   │
│   │   │   │   ├── Franchise.java
│   │   │   │   │   ├── @Entity mapping to 'franchises' table
│   │   │   │   │   ├── id, title, description, category
│   │   │   │   │   ├── investmentMin, investmentMax, expectedROI
│   │   │   │   │   ├── city, state, country, supportProvided, requirements
│   │   │   │   │   ├── isActive, rating, totalApplications
│   │   │   │   │   ├── @ManyToOne vendor
│   │   │   │   │   ├── @OneToMany images
│   │   │   │   │   └── @OneToMany applications
│   │   │   │   │
│   │   │   │   ├── FranchiseImage.java
│   │   │   │   │   ├── @Entity mapping to 'franchise_images' table
│   │   │   │   │   ├── id, imageUrl, isPrimary, createdAt
│   │   │   │   │   └── @ManyToOne franchise
│   │   │   │   │
│   │   │   │   ├── Application.java
│   │   │   │   │   ├── @Entity mapping to 'applications' table
│   │   │   │   │   ├── id, status, message, vendorComment
│   │   │   │   │   ├── proposedInvestment, appliedAt, updatedAt
│   │   │   │   │   ├── approvedAt, rejectedAt
│   │   │   │   │   ├── @ManyToOne franchise
│   │   │   │   │   └── @ManyToOne applicant
│   │   │   │   │
│   │   │   │   └── ApplicationStatus.java
│   │   │   │       ├── PENDING
│   │   │   │       ├── APPROVED
│   │   │   │       └── REJECTED
│   │   │   │
│   │   │   ├── dto/
│   │   │   │   ├── UserDTO.java
│   │   │   │   ├── FranchiseDTO.java
│   │   │   │   ├── FranchiseImageDTO.java
│   │   │   │   ├── ApplicationDTO.java
│   │   │   │   ├── RegisterRequestDTO.java
│   │   │   │   ├── LoginRequestDTO.java
│   │   │   │   ├── LoginResponseDTO.java
│   │   │   │   └── ApiResponseDTO.java (Generic response wrapper)
│   │   │   │
│   │   │   ├── exception/
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   │   └── Thrown when entity not found
│   │   │   │   │
│   │   │   │   ├── DuplicateEmailException.java
│   │   │   │   │   └── Thrown when email already registered
│   │   │   │   │
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │       ├── @RestControllerAdvice
│   │   │   │       └── Handles all exceptions globally
│   │   │   │
│   │   │   ├── security/
│   │   │   │   ├── AuthUserDetailsService.java
│   │   │   │   │   ├── Extends UserDetailsService
│   │   │   │   │   └── loadUserByUsername(email)
│   │   │   │   │
│   │   │   │   └── JwtAuthenticationFilter.java
│   │   │   │       ├── Extends OncePerRequestFilter
│   │   │   │       ├── Validates JWT token on each request
│   │   │   │       └── Sets authentication in SecurityContext
│   │   │   │
│   │   │   └── util/
│   │   │       └── JwtUtil.java
│   │   │           ├── generateToken()
│   │   │           ├── getEmailFromToken()
│   │   │           ├── getRoleFromToken()
│   │   │           ├── validateToken()
│   │   │           └── getExpirationTime()
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │           ├── Database configuration
│   │           ├── JPA/Hibernate configuration
│   │           ├── JWT configuration
│   │           ├── Server configuration
│   │           └── Logging configuration
│   │
│   └── test/
│       └── java/com/Franchise/Franchise/
│           └── FranchiseApplicationTests.java
│
├── frontend/
│   ├── public/
│   │   └── index.html
│   │
│   ├── src/
│   │   ├── components/
│   │   │   ├── Login.jsx
│   │   │   │   └── Login page component
│   │   │   │
│   │   │   ├── Register.jsx
│   │   │   │   └── Registration page component
│   │   │   │
│   │   │   ├── Home.jsx
│   │   │   │   ├── Franchise listing page
│   │   │   │   ├── Search and filter functionality
│   │   │   │   └── Pagination
│   │   │   │
│   │   │   ├── FranchiseDetail.jsx
│   │   │   │   ├── Franchise details page
│   │   │   │   ├── Image gallery
│   │   │   │   ├── Apply form
│   │   │   │   └── Vendor information
│   │   │   │
│   │   │   ├── UserDashboard.jsx
│   │   │   │   ├── User applications dashboard
│   │   │   │   ├── Filter by status
│   │   │   │   └── View application details
│   │   │   │
│   │   │   └── VendorDashboard.jsx
│   │   │       ├── Vendor franchises management
│   │   │       ├── Vendor applications Tab
│   │   │       ├── Create franchise form
│   │   │       └── Approve/Reject applications
│   │   │
│   │   ├── context/
│   │   │   └── AuthContext.jsx
│   │   │       ├── Authentication state management
│   │   │       ├── login(), logout(), register()
│   │   │       └── useAuth() hook
│   │   │
│   │   ├── services/
│   │   │   └── apiClient.js
│   │   │       ├── Axios instance with interceptors
│   │   │       ├── franchiseAPI object with endpoints
│   │   │       └── applicationAPI object with endpoints
│   │   │
│   │   ├── styles/
│   │   │   ├── Auth.css
│   │   │   │   └── Login & Register page styles
│   │   │   │
│   │   │   ├── Home.css
│   │   │   │   └── Home page styles
│   │   │   │
│   │   │   ├── FranchiseDetail.css
│   │   │   │   └── Franchise detail page styles
│   │   │   │
│   │   │   └── Dashboard.css
│   │   │       └── Dashboard page styles
│   │   │
│   │   ├── App.jsx
│   │   │   ├── Main App component
│   │   │   ├── Routes configuration
│   │   │   ├── ProtectedRoute component
│   │   │   └── Navigation bar
│   │   │
│   │   ├── App.css
│   │   │   └── Main app styles
│   │   │
│   │   └── index.jsx
│   │       └── React DOM render entry point
│   │
│   ├── package.json
│   │   └── Frontend dependencies
│   │
│   ├── .env
│   │   └── Frontend environment variables
│   │
│   └── .env.example
│       └── Example environment variables
│
├── pom.xml
│   └── Backend dependencies and build configuration
│
├── database-schema.sql
│   └── Complete database schema with tables, indexes, relationships
│
├── README.md
│   └── Complete documentation
│
├── QUICKSTART.md
│   └── Quick start guide and troubleshooting
│
├── API_DOCUMENTATION.md
│   └── Complete API reference with examples
│
└── PROJECT_STRUCTURE.md
    └── This file - Project structure overview
```

## Key Design Patterns

### Backend Architecture
- **MVC Pattern**: Model (Entity/DTO), View (REST Response), Controller (REST Controller)
- **Service Layer Pattern**: Business logic separated from controller
- **Repository Pattern**: Data access abstraction
- **DTO Pattern**: Data Transfer Objects for API requests/responses
- **Singleton Pattern**: Spring Beans
- **Builder Pattern**: Used in entities and DTOs
- **Strategy Pattern**: Different franchise search strategies

### Frontend Architecture
- **Component-Based**: Reusable React components
- **Container/Presentational**: Smart and dumb components
- **Context API**: State management
- **Hooks Pattern**: useState, useEffect custom hooks
- **Service Layer**: API integration layer
- **Higher-Order Components**: Protected routes

## Data Flow

### User Registration & Login
```
React Component (Register.jsx)
    ↓
useAuth() hook (AuthContext)
    ↓
apiClient (axios POST /auth/register)
    ↓
AuthController.register()
    ↓
AuthService.register()
    ↓
UserRepository.save()
    ↓
MySQL Database (users table)
```

### Franchise Listing
```
React Component (Home.jsx)
    ↓
franchiseAPI.getAllFranchises()
    ↓
FranchiseController.getAllFranchises()
    ↓
FranchiseService.getAllActiveFranchises()
    ↓
FranchiseRepository.findByIsActiveTrue()
    ↓
MySQL Database
    ↓
Response → Display in Grid
```

### Application Submission
```
React Component (FranchiseDetail.jsx)
    ↓
applicationAPI.applyForFranchise()
    ↓
ApplicationController.applyForFranchise()
    ↓
ApplicationService.applyForFranchise()
    ↓
ApplicationRepository.save()
    ↓
Update Franchise totalApplications
    ↓
MySQL Database (applications, franchises tables)
```

## Database Relationships

```
┌─────────────┐         ┌──────────────┐
│   Users     │         │ Franchises   │
├─────────────┤         ├──────────────┤
│ id (PK)     │────────1│ id (PK)      │
│ email (UQ)  │         │ vendor_id(FK)│
│ name        │         │ title        │
│ role        │         │ category     │
└─────────────┘         └──────────────┘
        │                      │
        │ (1:M)                │ (1:M)
        │               ┌──────┴──────┐
        │               │             │
        │          ┌────▼──────┐  ┌──┴──────────┐
        │          │ Franchise │  │ Franchise   │
        │          │ Images    │  │ Applications│
        │          ├───────────┤  ├─────────────┤
        │          │franchise_ │  │ id (PK)     │
        │          │id (FK)    │  │ franchise_id│
        │          │imageUrl   │  │ applicant_  │
        │          │isPrimary  │  │ id (FK)     │
        │          └───────────┘  │ status      │
        │                         │ message     │
        └────────────────────────▶│ proposed_   │
             (1:M)                │ investment  │
                                  └─────────────┘
                                        ▲
                                        │
                                        │ (M:1)
```

## Configuration Files

### application.properties
- Database connection settings
- JPA/Hibernate configuration
- JWT token settings
- Server port configuration
- Logging settings
- Jackson JSON configuration

### .env (Frontend)
- API base URL
- Environment-specific settings
- Optional feature flags

## Dependencies Summary

### Backend (Maven)
- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- Spring Boot Starter Security
- Spring Boot Starter Validation
- MySQL Connector/J
- JWT (JJWT)
- Lombok
- ModelMapper

### Frontend (npm)
- React 18+
- React Router v6
- Axios
- React Scripts 5

## Performance Considerations

### Database
- Indexed columns: email, role, category, city, state, is_active, franchise_id, applicant_id, vendor_id, is_primary
- Unique constraints: email, applicant+franchise_id combination
- Foreign key relationships for data integrity

### Backend
- Pagination on all list endpoints
- DTOs to avoid N+1 queries
- Spring Security for authorization
- JWT for stateless authentication
- Lazy loading on relationships

### Frontend
- React.lazy() for code splitting
- Context API instead of Redux (simpler)
- Axios interceptors for token management
- Responsive design with CSS Grid/Flexbox

## Testing

### Backend Testing
- Place test files in: `src/test/java/com/Franchise/Franchise/`
- Use MockMvc for controller tests
- Use Spring Boot Test annotations
- Mock repositories with Mockito

### Frontend Testing
- Place test files in: `src/__tests__/`
- Use Jest and React Testing Library
- Test component rendering
- Test user interactions
- Mock API calls

---

This structure ensures:
✅ Clean, maintainable code
✅ Clear separation of concerns
✅ Easy to scale and extend
✅ Best practices for both backend and frontend
✅ Comprehensive documentation
✅ Production-ready architecture
