# Spring Boot Project

A modern Spring Boot REST API application with Gradle build system.

## Features

- ✅ Spring Boot 3.2.1
- ✅ Java 17
- ✅ Gradle Build System
- ✅ Spring Data JPA
- ✅ H2 In-Memory Database
- ✅ REST API with CRUD operations
- ✅ Lombok for reducing boilerplate
- ✅ Bean Validation
- ✅ Spring Boot DevTools

## Prerequisites

- Java 17 or higher
- Gradle 8.5 or higher (or use the included wrapper)

## Getting Started

### 1. Clone or navigate to the project directory

```bash
cd SpringProject
```

### 2. Build the project

```bash
./gradlew build
```

### 3. Run the application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

## API Endpoints

### Home
- **GET** `/` - Welcome message
- **GET** `/health` - Health check

### Users
- **GET** `/api/users` - Get all users
- **GET** `/api/users/{id}` - Get user by ID
- **GET** `/api/users/email/{email}` - Get user by email
- **POST** `/api/users` - Create a new user
- **PUT** `/api/users/{id}` - Update a user
- **DELETE** `/api/users/{id}` - Delete a user

### Sample Request (Create User)

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john.doe@example.com",
    "phone": "123-456-7890"
  }'
```

## H2 Database Console

Access the H2 database console at: `http://localhost:8080/h2-console`

- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: (leave empty)

## Project Structure

```
SpringProject/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/springproject/
│   │   │       ├── SpringProjectApplication.java
│   │   │       ├── controller/
│   │   │       │   ├── HomeController.java
│   │   │       │   └── UserController.java
│   │   │       ├── model/
│   │   │       │   └── User.java
│   │   │       ├── repository/
│   │   │       │   └── UserRepository.java
│   │   │       └── service/
│   │   │           └── UserService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
└── README.md
```

## Configuration

Application configuration can be found in `src/main/resources/application.properties`

## Development

### Running Tests

```bash
./gradlew test
```

### Building without Tests

```bash
./gradlew build -x test
```

### Clean Build

```bash
./gradlew clean build
```

## Technologies Used

- **Spring Boot** - Application framework
- **Spring Web** - REST API
- **Spring Data JPA** - Database operations
- **H2 Database** - In-memory database
- **Lombok** - Reduce boilerplate code
- **Hibernate Validator** - Bean validation
- **Gradle** - Build automation

## License

This project is open source and available for educational purposes.
