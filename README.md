# Leave Management System (LMS)

A Mini Leave Management System built with Spring Boot that allows HR to manage employee leave requests efficiently.

## Features

- **Employee Management**
  - Add new employees with details (name, email, department, joining date)
  - Track leave balance for each employee

- **Leave Management**
  - Employees can apply for leave with start and end dates
  - HR can approve or reject leave requests
  - Automatic leave balance deduction upon approval
  - Prevents overlapping leave requests

- **Validation & Edge Cases**
  - Cannot apply leave before joining date
  - Cannot exceed available leave balance
  - Prevents overlapping leave requests
  - Input validation for all API endpoints
  - Proper error handling and meaningful error messages

## Tech Stack

- **Backend**: Spring Boot 3.2.0
- **Database**: MySQL 8.0+
- **Java**: 17
- **Build Tool**: Maven
- **Validation**: Jakarta Bean Validation
- **API Documentation**: Spring Web MVC

## Prerequisites

- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6.0 or higher
- Your favorite IDE (IntelliJ IDEA, VSCode, etc.)

## Database Setup

1. Create a new MySQL database:
   ```sql
   CREATE DATABASE leave_mgmt;
   ```

2. Update the database configuration in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/leave_mgmt?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

## Running the Application

1. Clone the repository
2. Navigate to the project directory
3. Build the project:
   ```bash
   mvn clean install
   ```
4. Run the application:
   ```bash
   mvn spring-boot:run
   ```

The application will be available at `http://localhost:8080`

## API Endpoints

### 1. Employee Management

#### 1.1 Add New Employee
- **Endpoint**: `POST /employees`
- **Description**: Register a new employee in the system
- **Request Body**:
  ```json
  {
    "name": "Jai Singh",
    "email": "jaisingh@example.com",
    "department": "Engineering",
    "joiningDate": "2023-01-01"
  }
  ```
- **Success Response**: `201 Created`
  ```json
  {
    "id": 1,
    "name": "Jai Singh",
    "email": "jaisingh@example.com",
    "department": "Engineering",
    "joiningDate": "2023-01-01",
    "leaveBalance": 20
  }
  ```
- **Error Responses**:
  - `400 Bad Request` - If required fields are missing or invalid
  - `409 Conflict` - If email already exists

#### 1.2 Get Employee Leave Balance
- **Endpoint**: `GET /employees/{id}/balance`
- **Description**: Retrieve the current leave balance for an employee
- **Path Parameters**:
  - `id` (required): Employee ID
- **Success Response**: `200 OK`
  ```json
  {
    "employeeId": 1,
    "balance": 18
  }
  ```
- **Error Responses**:
  - `404 Not Found` - If employee doesn't exist

### 2. Leave Management

#### 2.1 Apply for Leave
- **Endpoint**: `POST /leave/apply`
- **Description**: Submit a new leave request
- **Request Body**:
  ```json
  {
    "employeeId": 1,
    "startDate": "2023-06-01",
    "endDate": "2023-06-05"
  }
  ```
- **Success Response**: `201 Created`
  ```json
  {
    "id": 1,
    "employee": {
      "id": 1,
      "name": "Jai Singh"
    },
    "startDate": "2023-06-01",
    "endDate": "2023-06-05",
    "status": "PENDING"
  }
  ```
- **Error Responses**:
  - `400 Bad Request` - For invalid dates, insufficient balance, or overlapping leaves
  - `404 Not Found` - If employee doesn't exist

#### 2.2 Approve/Reject Leave
- **Endpoint**: `PUT /leave/approve/{leaveId}`
- **Description**: Process a pending leave request (approve/reject)
- **Path Parameters**:
  - `leaveId` (required): ID of the leave request to process
- **Request Body**:
  ```json
  {
    "approve": true,
    "comments": "Enjoy your vacation!",
    "processedBy": "hr@example.com"
  }
  ```
- **Success Response**: `200 OK`
  ```json
  {
    "id": 1,
    "employee": {
      "id": 1,
      "name": "Jai Singh"
    },
    "startDate": "2023-06-01",
    "endDate": "2023-06-05",
    "status": "APPROVED",
    "comments": "Enjoy your vacation!"
  }
  ```
- **Error Responses**:
  - `400 Bad Request` - If leave is already processed or invalid data
  - `404 Not Found` - If leave request doesn't exist

### 3. Error Handling

All error responses follow this format:
```json
{
  "timestamp": "2023-08-18T16:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Detailed error message"
}
```

### 4. Status Codes
- `200 OK` - Request successful
- `201 Created` - Resource created successfully
- `400 Bad Request` - Invalid request data
- `404 Not Found` - Resource not found
- `409 Conflict` - Resource already exists
- `500 Internal Server Error` - Server error

## Error Handling

The API returns appropriate HTTP status codes and error messages in the following format:

```json
{
  "timestamp": "2023-05-18T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Detailed error message"
}
```

## Database Schema

### Employees Table
```sql
CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    department VARCHAR(100) NOT NULL,
    joining_date DATE NOT NULL,
    leave_balance INT NOT NULL DEFAULT 20
);
```

### Leave Requests Table
```sql
CREATE TABLE leave_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(id)
);
```

     


## Future Enhancements

- Add user authentication and authorization
- Implement different leave types (sick, casual, etc.)
- Add leave cancellation feature
- Email notifications for leave status updates
- Leave history and reports
- Admin dashboard for HR
