# Quick Start Guide - Franchise Marketplace Platform

## Prerequisites Installation

### Windows Users

#### 1. Install Java JDK 21
- Download from: https://www.oracle.com/java/technologies/downloads/
- Or use: `choco install temurin21`
- Verify: `java -version`

#### 2. Install MySQL
- Download from: https://dev.mysql.com/downloads/mysql/
- Or use: `choco install mysql`
- Default port: 3306
- Start MySQL service

#### 3. Install Node.js
- Download from: https://nodejs.org/ (LTS version)
- Or use: `choco install nodejs`
- Verify: `node --version` and `npm --version`

#### 4. Install Maven
- Download from: https://maven.apache.org/download.cgi
- Or use: `choco install maven`
- Verify: `mvn --version`

---

## Database Setup

### Step 1: Create Database
```sql
CREATE DATABASE franchise_marketplace;
USE franchise_marketplace;
```

### Step 2: Run Schema
```bash
# From Franchise project root directory
mysql -u root -p franchise_marketplace < database-schema.sql
```

Or import manually in MySQL Workbench:
1. Open MySQL Workbench
2. Create new connection to localhost:3306
3. Create database `franchise_marketplace`
4. Execute SQL script from `database-schema.sql`

---

## Backend Setup (Spring Boot)

### Step 1: Configure application.properties
```bash
# Edit: src/main/resources/application.properties
# Update these lines:
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

### Step 2: Build Backend
```bash
cd Franchise
mvn clean install
```

### Step 3: Run Backend
```bash
mvn spring-boot:run
```

Backend will start on: **http://localhost:8080**

Check if running:
```bash
curl http://localhost:8080/api/v1/franchises
```

---

## Frontend Setup (React)

### Step 1: Install Dependencies
```bash
cd frontend
npm install
```

### Step 2: Create .env File
```bash
# Create: frontend/.env
REACT_APP_API_URL=http://localhost:8080/api/v1
```

### Step 3: Start Frontend
```bash
npm start
```

Frontend will start on: **http://localhost:3000**

---

## Testing the Application

### 1. Register as Vendor
1. Go to http://localhost:3000/register
2. Fill form:
   - Email: `vendor@test.com`
   - Password: `test123456`
   - Name: `Test Vendor`
   - Role: **Franchise Vendor**
   - Location details (optional)
3. Click Register

### 2. Register as User/Investor
1. Go to http://localhost:3000/register
2. Fill form:
   - Email: `investor@test.com`
   - Password: `test123456`
   - Name: `Test Investor`
   - Role: **Investor/Customer**
3. Click Register

### 3. Vendor - Create Franchise
1. Login as vendor
2. Go to Dashboard
3. Click "Create New Franchise"
4. Fill in details:
   - Title: `Premium Coffee Shop`
   - Category: `Food & Beverage`
   - Investment Min: `50000`
   - Investment Max: `150000`
   - Expected ROI: `25`
   - Location details
5. Submit

### 4. Investor - Apply for Franchise
1. Login as investor
2. Browse home page franchises
3. Click "Apply Now"
4. Fill application:
   - Message: "I'm interested in this franchise..."
   - Proposed Investment: `100000`
5. Submit

### 5. Vendor - Review Applications
1. Login as vendor
2. Go to Dashboard
3. Go to "Applications Received" tab
4. Review applications
5. Approve or Reject

---

## Common Commands

### Backend Commands
```bash
# Build
mvn clean install

# Run
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"

# Package as JAR
mvn clean package
java -jar target/Franchise-0.0.1-SNAPSHOT.jar

# Maven clean
mvn clean

# Check dependencies
mvn dependency:tree
```

### Frontend Commands
```bash
# Install dependencies
npm install

# Start development server
npm start

# Build for production
npm run build

# Run tests
npm test

# Clear node_modules and reinstall
rm -rf node_modules package-lock.json && npm install
```

### Database Commands
```bash
# Login to MySQL
mysql -u root -p

# Create database
CREATE DATABASE franchise_marketplace;

# Show tables
SHOW TABLES;

# View data
SELECT * FROM users;
SELECT * FROM franchises;
SELECT * FROM applications;

# Reset database
DROP DATABASE franchise_marketplace;
CREATE DATABASE franchise_marketplace;
```

---

## Troubleshooting

### Backend Issues

#### Port 8080 Already in Use
```bash
# Find process using port 8080
netstat -ano | findstr :8080

# Kill process (Windows)
taskkill /PID <PID> /F

# Or change port in application.properties
server.port=8081
```

#### Database Connection Failed
- Check MySQL is running: `mysql -u root -p`
- Check credentials in `application.properties`
- Verify database exists: `mysql -u root -p -e "SHOW DATABASES;"`

#### Maven Build Fails
```bash
# Clear Maven cache
mvn clean
rmdir /s %USERPROFILE%\.m2\repository

# Rebuild
mvn clean install
```

### Frontend Issues

#### Port 3000 Already in Use
```bash
# Use different port
PORT=3001 npm start

# Or kill process using port 3000
# Find PID: Get-NetTCPConnection -LocalPort 3000
# Kill: Stop-Process -Id <PID> -Force
```

#### Axios Requests Failing
- Check backend is running on 8080
- Check `.env` has correct `REACT_APP_API_URL`
- Check browser console for CORS errors
- Verify token is being sent in Authorization header

#### Module Not Found
```bash
cd frontend
rm -rf node_modules package-lock.json
npm install
npm start
```

### API Response Errors

#### 401 Unauthorized
- Token expired (login again)
- Token not included in header
- Invalid token format

#### 403 Forbidden
- User doesn't have required role
- Trying to modify someone else's resource

#### 409 Conflict
- Email already registered
- Duplicate application for same franchise

---

## API Testing with cURL

### Register
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email":"test@example.com",
    "password":"test123456",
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
    "password":"test123456"
  }'
```

### Get Franchises (Save token first)
```bash
set TOKEN=your_jwt_token_here

curl -X GET http://localhost:8080/api/v1/franchises \
  -H "Authorization: Bearer %TOKEN%"
```

### Create Franchise (Vendor)
```bash
curl -X POST http://localhost:8080/api/v1/franchises \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer %TOKEN%" \
  -d '{
    "title":"New Franchise",
    "category":"Food",
    "investmentMin":50000,
    "investmentMax":150000,
    "city":"NYC",
    "state":"NY",
    "country":"USA"
  }'
```

---

## Development Tips

### Useful VS Code Extensions
- Java Extension Pack
- Spring Boot Extension Pack
- MySQL
- REST Client
- Thunder Client (API testing)

### Debug Backend
1. Add breakpoints in code
2. Run with: `java -agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005 -jar target/Franchise-0.0.1-SNAPSHOT.jar`
3. Connect debugger to port 5005

### React DevTools
1. Install React Developer Tools browser extension
2. Open developer tools (F12)
3. Go to "Components" tab
4. Inspect component state and props

### Monitor Database
```sql
-- See active queries
SHOW PROCESSLIST;

-- Check table size
SELECT 
  table_name, 
  ROUND(((data_length + index_length) / 1024 / 1024), 2) as size_mb
FROM information_schema.TABLES
WHERE table_schema = 'franchise_marketplace';

-- View table structure
DESCRIBE franchise;
```

---

## Production Checklist

### Before Deploying

#### Backend
- [ ] Change `jwt.secret` to a strong random string
- [ ] Update database credentials
- [ ] Set `spring.jpa.hibernate.ddl-auto=validate` (don't use update/create)
- [ ] Enable HTTPS
- [ ] Set `server.servlet.context-path=/api` for API versioning
- [ ] Configure production database connection pool
- [ ] Set up logging to file
- [ ] Enable GZIP compression

#### Frontend
- [ ] Update `.env` with production API URL
- [ ] Build for production: `npm run build`
- [ ] Test production build locally
- [ ] Configure nginx/apache reverse proxy
- [ ] Set up CDN for static files
- [ ] Enable caching headers
- [ ] Configure CORS for production domain

#### Database
- [ ] Backup database regularly
- [ ] Set up automated backups
- [ ] Configure replication for HA
- [ ] Monitor performance
- [ ] Set up monitoring alerts

#### Security
- [ ] Enable HTTPS/SSL
- [ ] Set strong database password
- [ ] Configure firewall rules
- [ ] Enable API rate limiting
- [ ] Set up Web Application Firewall (WAF)
- [ ] Regular security audits

---

## Next Steps

1. **Documentation**: Read `README.md` for full documentation
2. **API Reference**: Check `API_DOCUMENTATION.md` for detailed endpoints
3. **Database**: Review `database-schema.sql` for data model
4. **Features**: Implement additional features like:
   - Payment integration
   - Email notifications
   - User reviews and ratings
   - Advanced search with saved filters
   - Real-time chat
   - Analytics dashboard

---

## Support & Resources

- **Spring Boot**: https://spring.io/projects/spring-boot
- **React**: https://react.dev
- **MySQL**: https://dev.mysql.com/doc/
- **JWT**: https://jwt.io
- **Axios**: https://axios-http.com
- **Stack Overflow**: Search for specific error messages

---

## Performance Optimization

### Backend
- Add caching with Redis
- Implement pagination (already done)
- Use indexes on frequently searched columns (already done)
- Compress API responses
- Database connection pooling

### Frontend
- Code splitting with React.lazy
- Image optimization
- Minification (built-in with npm build)
- Browser caching
- CDN for static assets

---

Good luck with your Franchise Marketplace Platform! 🚀
