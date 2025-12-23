# AI Staffing Hub - Spring Boot Backend

A comprehensive Spring Boot backend application for the AI Staffing Hub system that connects employees with internal job opportunities using AI-powered matching.

## Features

- **Dual Portal System**: Separate interfaces for Employees and Staffers
- **JWT Authentication**: Secure authentication with role-based access control
- **OTP Email Verification**: Email-based verification system
- **Job Management**: Complete job posting and application system
- **RESTful APIs**: Comprehensive API endpoints for all operations

## Technology Stack

- **Framework**: Spring Boot 3.5.5
- **Java Version**: 21
- **Database**: PostgreSQL
- **Authentication**: JWT with Spring Security
- **Email**: Gmail SMTP

- **Build Tool**: Maven

## Prerequisites

- Java 21
- PostgreSQL database
- Gmail account for SMTP
- AWS account with S3 access


## Setup Instructions

### 1. Database Setup

Create a PostgreSQL database:
```sql
CREATE DATABASE ai_staffing_hub;
```

### 2. Environment Configuration

Copy the example environment file and update with your values:

```bash
cp .env
```

Update `.env` with your actual values:

```properties
# Database Configuration
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password

# JWT Configuration
JWT_SECRET=your_jwt_secret_key_at_least_32_characters

# Email Configuration
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-gmail-app-password

# AWS Configuration
AWS_REGION=us-east-1
AWS_S3_BUCKET_NAME=your-s3-bucket-name
```

### 3. Gmail Setup

1. Enable 2-factor authentication on your Gmail account
2. Generate an App Password
3. Use the App Password in the configuration

### 4. AWS Setup

1. Configure AWS credentials (AWS CLI, IAM roles, or environment variables)
2. Create an S3 bucket for file uploads

### 5. Run the Application

```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## API Documentation

### Authentication Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/signup` | Register new user |
| POST | `/api/v1/auth/verify-otp` | Verify OTP |
| POST | `/api/v1/auth/set-password` | Set password after OTP verification |
| POST | `/api/v1/auth/login` | User login |
| POST | `/api/v1/auth/forgot-password` | Request password reset |
| POST | `/api/v1/auth/reset-password` | Reset password with OTP |

### Employee Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/employee/dashboard` | Get dashboard data |
| GET | `/api/v1/employee/jobs` | Browse available jobs |
| GET | `/api/v1/employee/jobs/{id}` | Get job details |
| POST | `/api/v1/employee/jobs/{id}/apply` | Apply for a job |
| GET | `/api/v1/employee/applications` | Get user applications |
| GET | `/api/v1/employee/profile` | Get user profile |
| PUT | `/api/v1/employee/profile` | Update user profile |
| POST | `/api/v1/employee/projects` | Add recent project |
| PUT | `/api/v1/employee/projects/{id}` | Update project |
| DELETE | `/api/v1/employee/projects/{id}` | Delete project |

### Staffer Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/staffer/dashboard` | Get dashboard data |
| GET | `/api/v1/staffer/jobs` | Get all jobs |
| POST | `/api/v1/staffer/jobs` | Create new job |
| PUT | `/api/v1/staffer/jobs/{id}` | Update job |
| DELETE | `/api/v1/staffer/jobs/{id}` | Delete job |
| GET | `/api/v1/staffer/jobs/{id}/applicants` | Get job applicants |
| PUT | `/api/v1/staffer/applications/{id}/status` | Update application status |
| GET | `/api/v1/staffer/analytics` | Get analytics data |

### File Upload

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/files/upload` | Upload file to S3 |



## Database Schema

The application uses the following main entities:

- **User**: Core user information
- **Employee**: Employee profile and skills
- **Job**: Job postings
- **JobApplication**: Job applications

- **RecentProject**: Employee project history
- **OtpToken**: OTP verification tokens

## Security

- JWT-based authentication
- Password encryption using BCrypt
- Email domain validation (@amalitech.com)
- CORS configuration for frontend integration
- Input validation and sanitization

## Error Handling

- Global exception handler
- Custom exceptions for business logic
- Validation error responses
- Structured error messages

## Testing

Run tests with:
```bash
./mvnw test
```

## Deployment

### Docker Deployment

Create a `Dockerfile`:
```dockerfile
FROM openjdk:21-jdk-slim
COPY target/smart-staffer-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

Build and run:
```bash
./mvnw clean package
docker build -t ai-staffing-hub .
docker run -p 8080:8080 ai-staffing-hub
```

### Production Considerations

1. Use environment variables for sensitive configuration
2. Set up proper logging and monitoring
3. Configure database connection pooling
4. Implement rate limiting
5. Set up SSL/TLS certificates
6. Configure proper CORS origins

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

This project is licensed under the MIT License.