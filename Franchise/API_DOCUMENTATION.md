# Franchise Marketplace Platform - API Documentation

## Base URL
```
http://localhost:8080/api/v1
```

## Authentication
All authenticated endpoints require a JWT token in the Authorization header:
```
Authorization: Bearer <your_jwt_token>
```

---

## Authentication Endpoints

### 1. Register User
**Endpoint:** `POST /auth/register`
**Access:** Public
**Description:** Register a new user (vendor or investor)

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "password123",
  "name": "John Doe",
  "role": "ROLE_USER",
  "phone": "+1234567890",
  "city": "New York",
  "state": "NY",
  "country": "USA",
  "bio": "Optional bio"
}
```

**Response (201):**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe",
    "role": "ROLE_USER",
    "phone": "+1234567890",
    "city": "New York",
    "state": "NY",
    "country": "USA",
    "isActive": true,
    "createdAt": "2026-04-24T10:00:00"
  },
  "timestamp": "2026-04-24T10:00:00"
}
```

---

### 2. Login User
**Endpoint:** `POST /auth/login`
**Access:** Public
**Description:** Authenticate user and get JWT token

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response (200):**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzUxMiJ9...",
    "refreshToken": null,
    "userId": 1,
    "email": "user@example.com",
    "name": "John Doe",
    "role": "ROLE_USER",
    "expiresIn": "3600"
  },
  "timestamp": "2026-04-24T10:00:00"
}
```

**Error (401):**
```json
{
  "success": false,
  "message": "Invalid email or password",
  "timestamp": "2026-04-24T10:00:00"
}
```

---

### 3. Get User Profile
**Endpoint:** `GET /auth/profile`
**Access:** Authenticated
**Description:** Get current user profile information

**Response (200):**
```json
{
  "success": true,
  "message": "Profile fetched successfully",
  "data": {
    "id": 1,
    "email": "user@example.com",
    "name": "John Doe",
    "role": "ROLE_USER",
    "phone": "+1234567890",
    "city": "New York",
    "state": "NY",
    "country": "USA",
    "bio": "Bio text",
    "isActive": true,
    "createdAt": "2026-04-24T10:00:00"
  },
  "timestamp": "2026-04-24T10:00:00"
}
```

---

### 4. Update User Profile
**Endpoint:** `PUT /auth/profile`
**Access:** Authenticated
**Description:** Update current user profile

**Request Body:**
```json
{
  "name": "John Updated",
  "phone": "+0987654321",
  "bio": "Updated bio"
}
```

**Response (200):**
```json
{
  "success": true,
  "message": "Profile updated successfully",
  "data": { /* Updated user data */ },
  "timestamp": "2026-04-24T10:00:00"
}
```

---

## Franchise Endpoints

### 1. Get All Franchises (Public)
**Endpoint:** `GET /franchises?page=0&size=10`
**Access:** Public
**Description:** Get paginated list of all active franchises

**Query Parameters:**
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 10)

**Response (200):**
```json
{
  "success": true,
  "message": "Franchises fetched successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "title": "Quick Coffee Shop",
        "description": "Premium coffee franchise",
        "category": "Food & Beverage",
        "investmentMin": 50000,
        "investmentMax": 150000,
        "expectedROI": 25.0,
        "city": "New York",
        "state": "NY",
        "country": "USA",
        "supportProvided": "Training and ongoing support",
        "requirements": "Minimum 2 years business experience",
        "isActive": true,
        "rating": 4.5,
        "totalApplications": 12,
        "vendor": { /* Vendor info */ },
        "images": [ /* Array of images */ ],
        "createdAt": "2026-04-20T10:00:00",
        "updatedAt": "2026-04-24T10:00:00"
      }
    ],
    "totalPages": 5,
    "totalElements": 45,
    "currentPage": 0,
    "size": 10
  },
  "timestamp": "2026-04-24T10:00:00"
}
```

---

### 2. Get Franchise by ID
**Endpoint:** `GET /franchises/{id}`
**Access:** Public
**Description:** Get detailed information about a specific franchise

**Response (200):**
```json
{
  "success": true,
  "message": "Franchise fetched successfully",
  "data": { /* Franchise details */ },
  "timestamp": "2026-04-24T10:00:00"
}
```

---

### 3. Search Franchises
**Endpoint:** `GET /franchises/search?category=Food&city=NYC&minInvestment=50000&maxInvestment=200000&page=0&size=10`
**Access:** Public
**Description:** Search franchises with multiple filters

**Query Parameters:**
- `category` (optional): Franchise category
- `city` (optional): City name
- `state` (optional): State name
- `minInvestment` (optional): Minimum investment amount
- `maxInvestment` (optional): Maximum investment amount
- `page` (optional): Page number
- `size` (optional): Page size

**Response (200):** Same as Get All Franchises

---

### 4. Create Franchise
**Endpoint:** `POST /franchises`
**Access:** Authenticated (ROLE_VENDOR only)
**Description:** Create a new franchise listing

**Request Body:**
```json
{
  "title": "Tech Hub Franchise",
  "description": "Professional IT solutions franchise",
  "category": "Technology",
  "investmentMin": 100000,
  "investmentMax": 500000,
  "expectedROI": 30.0,
  "city": "San Francisco",
  "state": "CA",
  "country": "USA",
  "supportProvided": "Full technical support and marketing",
  "requirements": "IT background required"
}
```

**Response (201):**
```json
{
  "success": true,
  "message": "Franchise created successfully",
  "data": { /* Created franchise data */ },
  "timestamp": "2026-04-24T10:00:00"
}
```

---

### 5. Update Franchise
**Endpoint:** `PUT /franchises/{id}`
**Access:** Authenticated (Vendor owner only)
**Description:** Update franchise details

**Request Body:** (Same structure as create, all fields optional)
```json
{
  "title": "Updated Title",
  "expectedROI": 35.0
}
```

**Response (200):**
```json
{
  "success": true,
  "message": "Franchise updated successfully",
  "data": { /* Updated franchise data */ },
  "timestamp": "2026-04-24T10:00:00"
}
```

---

### 6. Delete Franchise
**Endpoint:** `DELETE /franchises/{id}`
**Access:** Authenticated (Vendor owner only)
**Description:** Delete a franchise listing

**Response (200):**
```json
{
  "success": true,
  "message": "Franchise deleted successfully",
  "data": null,
  "timestamp": "2026-04-24T10:00:00"
}
```

---

### 7. Get Vendor's Franchises
**Endpoint:** `GET /franchises/vendor/my-franchises?page=0&size=10`
**Access:** Authenticated (ROLE_VENDOR)
**Description:** Get franchises created by the authenticated vendor

**Response (200):** Paginated list of vendor's franchises

---

### 8. Add Franchise Image
**Endpoint:** `POST /franchises/{id}/images`
**Access:** Authenticated (Vendor owner only)
**Description:** Add an image to a franchise

**Request Body:**
```json
{
  "imageUrl": "https://example.com/image.jpg",
  "isPrimary": true
}
```

**Response (201):**
```json
{
  "success": true,
  "message": "Image added successfully",
  "data": null,
  "timestamp": "2026-04-24T10:00:00"
}
```

---

## Application Endpoints

### 1. Apply for Franchise
**Endpoint:** `POST /applications/franchise/{franchiseId}`
**Access:** Authenticated (ROLE_USER)
**Description:** Submit an application for a franchise

**Request Body:**
```json
{
  "message": "I am very interested in this franchise opportunity with my business experience...",
  "proposedInvestment": 100000
}
```

**Response (201):**
```json
{
  "success": true,
  "message": "Application submitted successfully",
  "data": {
    "id": 1,
    "status": "PENDING",
    "message": "Application message...",
    "proposedInvestment": 100000,
    "franchise": { /* Franchise info */ },
    "applicant": { /* Applicant info */ },
    "appliedAt": "2026-04-24T10:00:00",
    "updatedAt": "2026-04-24T10:00:00",
    "approvedAt": null,
    "rejectedAt": null
  },
  "timestamp": "2026-04-24T10:00:00"
}
```

---

### 2. Get Application by ID
**Endpoint:** `GET /applications/{id}`
**Access:** Authenticated
**Description:** Get details of a specific application

**Response (200):**
```json
{
  "success": true,
  "message": "Application fetched successfully",
  "data": { /* Application details */ },
  "timestamp": "2026-04-24T10:00:00"
}
```

---

### 3. Get My Applications
**Endpoint:** `GET /applications/my-applications?page=0&size=10`
**Access:** Authenticated (ROLE_USER)
**Description:** Get all applications submitted by the current user

**Response (200):** Paginated list of user's applications

---

### 4. Get Vendor's Received Applications
**Endpoint:** `GET /applications/vendor/received?page=0&size=10`
**Access:** Authenticated (ROLE_VENDOR)
**Description:** Get all applications received for vendor's franchises

**Response (200):** Paginated list of received applications

---

### 5. Get Applications for Franchise
**Endpoint:** `GET /applications/franchise/{franchiseId}?page=0&size=10`
**Access:** Authenticated (Vendor owner only)
**Description:** Get all applications for a specific franchise

**Response (200):** Paginated list of franchise applications

---

### 6. Approve Application
**Endpoint:** `POST /applications/{applicationId}/approve`
**Access:** Authenticated (Vendor owner only)
**Description:** Approve a franchise application

**Response (200):**
```json
{
  "success": true,
  "message": "Application approved successfully",
  "data": {
    "id": 1,
    "status": "APPROVED",
    "approvedAt": "2026-04-24T10:00:00",
    /* ... other fields ... */
  },
  "timestamp": "2026-04-24T10:00:00"
}
```

---

### 7. Reject Application
**Endpoint:** `POST /applications/{applicationId}/reject?comment=Reason for rejection`
**Access:** Authenticated (Vendor owner only)
**Description:** Reject a franchise application with optional comment

**Query Parameters:**
- `comment` (optional): Reason for rejection

**Response (200):**
```json
{
  "success": true,
  "message": "Application rejected successfully",
  "data": {
    "id": 1,
    "status": "REJECTED",
    "vendorComment": "Reason for rejection",
    "rejectedAt": "2026-04-24T10:00:00",
    /* ... other fields ... */
  },
  "timestamp": "2026-04-24T10:00:00"
}
```

---

## Error Responses

### 400 Bad Request
```json
{
  "success": false,
  "message": "Validation failed: {errors}",
  "timestamp": "2026-04-24T10:00:00"
}
```

### 401 Unauthorized
```json
{
  "success": false,
  "message": "Invalid email or password",
  "timestamp": "2026-04-24T10:00:00"
}
```

### 403 Forbidden
```json
{
  "success": false,
  "message": "You are not authorized to modify this franchise",
  "timestamp": "2026-04-24T10:00:00"
}
```

### 404 Not Found
```json
{
  "success": false,
  "message": "Resource not found",
  "timestamp": "2026-04-24T10:00:00"
}
```

### 409 Conflict
```json
{
  "success": false,
  "message": "Email already registered",
  "timestamp": "2026-04-24T10:00:00"
}
```

### 500 Internal Server Error
```json
{
  "success": false,
  "message": "An unexpected error occurred: error details",
  "timestamp": "2026-04-24T10:00:00"
}
```

---

## Examples: Using Axios in React

### Example 1: Login and Get Token
```javascript
import apiClient from './services/apiClient';

const loginUser = async (email, password) => {
  try {
    const response = await apiClient.post('/auth/login', {
      email,
      password
    });
    
    const token = response.data.data.token;
    localStorage.setItem('token', token);
    // Token is automatically added to all future requests
    
    return response.data.data;
  } catch (error) {
    console.error('Login failed:', error.response?.data?.message);
  }
};
```

### Example 2: Search Franchises
```javascript
const searchFranchises = async (filters) => {
  try {
    const response = await apiClient.get('/franchises/search', {
      params: {
        category: filters.category,
        city: filters.city,
        minInvestment: filters.minInvestment,
        maxInvestment: filters.maxInvestment,
        page: 0,
        size: 10
      }
    });
    
    return response.data.data.content;
  } catch (error) {
    console.error('Search failed:', error);
  }
};
```

### Example 3: Create Franchise (Vendor)
```javascript
const createFranchise = async (franchiseData) => {
  try {
    const response = await apiClient.post('/franchises', franchiseData);
    return response.data.data;
  } catch (error) {
    console.error('Creation failed:', error.response?.data?.message);
  }
};
```

### Example 4: Apply for Franchise
```javascript
const applyForFranchise = async (franchiseId, message, investment) => {
  try {
    const response = await apiClient.post(
      `/applications/franchise/${franchiseId}`,
      {
        message,
        proposedInvestment: investment
      }
    );
    
    return response.data.data;
  } catch (error) {
    console.error('Application failed:', error.response?.data?.message);
  }
};
```

### Example 5: Approve Application (Vendor)
```javascript
const approveApplication = async (applicationId) => {
  try {
    const response = await apiClient.post(
      `/applications/${applicationId}/approve`
    );
    
    return response.data.data;
  } catch (error) {
    console.error('Approval failed:', error.response?.data?.message);
  }
};
```

---

## HTTP Status Codes

| Code | Meaning | Use Case |
|------|---------|----------|
| 200  | OK | Successful GET, PUT, POST |
| 201  | Created | Resource successfully created |
| 400  | Bad Request | Invalid input/validation error |
| 401  | Unauthorized | Authentication required or failed |
| 403  | Forbidden | Insufficient permissions |
| 404  | Not Found | Resource not found |
| 409  | Conflict | Resource already exists |
| 500  | Internal Server Error | Server error |

---

## Rate Limiting & Pagination

### Pagination
- All list endpoints support pagination
- Default page size: 10
- Maximum page size: 100
- Pages are 0-indexed

### Request Format
```
GET /franchises?page=0&size=10
```

### Response Format
```json
{
  "content": [ /* array of items */ ],
  "totalPages": 5,
  "totalElements": 45,
  "currentPage": 0,
  "size": 10
}
```

---

## CORS Configuration

The API supports Cross-Origin Resource Sharing (CORS) for the following origins:
- http://localhost:3000 (Dev frontend)
- http://localhost:3001 (Alternative port)

Additional origins can be configured in `application.properties`.

---

## Security Notes

1. **Token Expiration**: JWT tokens expire after 1 hour
2. **HTTPS**: Use HTTPS in production
3. **API Keys**: Don't expose tokens in client-side code
4. **CORS**: Only trusted origins should have access
5. **SQL Injection**: All queries use prepared statements
6. **Password Safety**: Passwords are hashed with BCrypt
