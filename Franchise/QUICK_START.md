# Quick Start Guide - Franchise Marketplace Platform

## Prerequisites

- Java 21+
- Maven 3.8+
- Node.js 16+
- MySQL 8.0+
- Git

## Database Setup

1. Create database:
```sql
CREATE DATABASE franchise_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE franchise_db;
```

2. Run schema:
```bash
mysql -u root -p franchise_db < database-schema.sql
```

3. Insert sample admin user (optional):
```sql
INSERT INTO users (email, password, name, role, is_active)
VALUES ('admin@example.com', '$2a$10$...', 'Admin', 'ROLE_ADMIN', true);
-- Use BCrypt hash for password
```

## Backend Setup

1. Navigate to project root:
```bash
cd "c:\Users\Aryan\Documents\New project\Franchise"
```

2. Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/franchise_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
spring.jpa.hibernate.ddl-auto=validate
```

3. Build and run:
```bash
mvn clean install
mvn spring-boot:run
```

Server runs on: `http://localhost:8080`

## Frontend Setup

1. Navigate to frontend:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Create `.env` file:
```
REACT_APP_API_URL=http://localhost:8080/api/v1
```

4. Start development server:
```bash
npm start
```

Frontend runs on: `http://localhost:3000`

## Key Features to Test

### 1. User Registration
- Go to `/register`
- Select role (Vendor or User)
- City/State fields show dropdowns (requires admin to add options first)
- Click Register

### 2. Admin Field Management
- Login with ROLE_ADMIN account
- (Admin dashboard would be at `/admin` - needs to be created)
- Use API directly:
```bash
curl -X POST http://localhost:8080/api/v1/admin/fields/city \
  -H "Authorization: Bearer {admin_token}" \
  -H "Content-Type: application/json" \
  -d '{"value":"New York"}'
```

### 3. Vendor Franchise Creation
- Login with ROLE_VENDOR account
- Go to `/dashboard/vendor`
- Click "Create New Franchise"
- Fill form with:
  - Title, Description, Category (dropdown), Investment range, etc.
  - Select City, State from dropdowns
- Click "Create Franchise"
- Upload image in the form that appears

### 4. User Browse & Apply
- Go to `/` (Home)
- Use search filters
- Click on franchise card
- Click "Apply for This Franchise"
- Fill application details
- Submit

### 5. Image Display
- After uploading image to franchise
- View franchise detail
- Images should display in gallery

## Testing with cURL

### Register
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email":"test@example.com",
    "password":"Password123!",
    "name":"Test User",
    "role":"ROLE_USER"
  }'
```

### Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email":"test@example.com",
    "password":"Password123!"
  }'
```

### Add Field Option (requires ROLE_ADMIN)
```bash
curl -X POST http://localhost:8080/api/v1/admin/fields/city \
  -H "Authorization: Bearer {token}" \
  -H "Content-Type: application/json" \
  -d '{"value":"New York"}'
```

### Get Field Options
```bash
curl -X GET http://localhost:8080/api/v1/admin/fields/city \
  -H "Authorization: Bearer {token}"
```

### Create Franchise (requires ROLE_VENDOR)
```bash
curl -X POST http://localhost:8080/api/v1/franchises \
  -H "Authorization: Bearer {vendor_token}" \
  -H "Content-Type: application/json" \
  -d '{
    "title":"Coffee Shop Franchise",
    "description":"Premium coffee franchise opportunity",
    "category":"Food & Beverage",
    "investmentMin":50000,
    "investmentMax":150000,
    "expectedROI":25,
    "city":"New York",
    "state":"NY",
    "country":"USA",
    "supportProvided":"Full training and marketing support",
    "requirements":"Minimum 2 years business experience"
  }'
```

### Upload Image
```bash
curl -X POST http://localhost:8080/api/v1/franchises/1/images \
  -H "Authorization: Bearer {vendor_token}" \
  -F "file=@/path/to/image.jpg"
```

## Common Issues

### CORS Error
- Check `SecurityConfig.java` - update allowed origins if needed
- Currently allows: `http://localhost:3000`

### Images Not Displaying
- Check `uploads/` directory exists and has write permissions
- Verify `WebConfig.java` resource handler is registered
- Check browser console for 404 errors

### Login Fails
- Verify database has users
- Check JWT token in localStorage
- Verify `JwtAuthenticationFilter` is registered

### Admin Endpoints 403
- Verify user has ROLE_ADMIN
- Check token is included in Authorization header
- Verify JWT token contains correct role

## Architecture

```
Frontend (React)
  ├── Components (Login, Register, Home, Dashboard)
  ├── Hooks (useFieldOptions for dropdowns)
  ├── Services (apiClient for API calls)
  ├── Context (AuthContext for authentication)
  └── Styles (Modern CSS with variables)

Backend (Spring Boot)
  ├── Controllers (Auth, Franchise, Admin, Application)
  ├── Services (Business logic)
  ├── Repositories (Database access)
  ├── Entities (JPA models)
  ├── Security (JWT, Auth filters)
  └── Config (Security, CORS, Web)

Database (MySQL)
  ├── users (with role-based access)
  ├── franchises (with vendor_id FK)
  ├── franchise_images
  ├── applications
  └── field_options (for dropdowns)
```

## Next Steps

1. Implement Admin Dashboard UI (`/admin` route)
2. Add profile management endpoint
3. Add file upload size limits
4. Implement image cropping/compression
5. Add email verification
6. Implement ratings/reviews system
7. Add search filters with autocomplete
8. Implement payment gateway integration
9. Add notification system
10. Deploy to production

## Support

For issues or questions:
1. Check error messages in console/network tab
2. Review API response status codes
3. Verify JWT token is valid
4. Check database connectivity
5. Review logs in console output
