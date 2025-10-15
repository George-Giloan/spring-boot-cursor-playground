# Spring Boot Demo Application

A complete Spring Boot application with REST API endpoints for managing Users and Products using H2 in-memory database.

## Features

- **User Management**: CRUD operations for users with validation
- **Product Management**: CRUD operations for products with validation
- **Database**: H2 in-memory database with sample data
- **Relationships**: One-to-Many relationship between Users and Products
- **REST API**: Complete REST endpoints with proper HTTP status codes
- **Validation**: Input validation using Bean Validation annotations
- **Search**: Advanced search capabilities for users and products

## Project Structure

```
src/
├── main/
│   ├── java/com/example/demo/
│   │   ├── controller/     # REST Controllers
│   │   ├── service/        # Business Logic Layer
│   │   ├── repository/     # Data Access Layer
│   │   ├── entity/         # JPA Entities
│   │   └── DemoApplication.java
│   └── resources/
│       ├── application.properties
│       └── data.sql        # Sample data
└── test/                   # Test classes
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## How to Run

1. Navigate to the project directory:
   ```bash
   cd C:\Users\giloa\workspace\cursor\spring-boot-app
   ```

2. Run the application using Maven:
   ```bash
   mvn spring-boot:run
   ```

3. The application will start on `http://localhost:8080`

## API Endpoints

### User Endpoints

- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/username/{username}` - Get user by username
- `GET /api/users/email/{email}` - Get user by email
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user
- `GET /api/users/search/firstname?firstName={name}` - Search users by first name
- `GET /api/users/search/lastname?lastName={name}` - Search users by last name
- `GET /api/users/exists/username/{username}` - Check if username exists
- `GET /api/users/exists/email/{email}` - Check if email exists

### Product Endpoints

- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `POST /api/products` - Create new product
- `POST /api/products/user/{userId}` - Create product for specific user
- `PUT /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product
- `GET /api/products/search/name?name={name}` - Search products by name
- `GET /api/products/search?keyword={keyword}` - Search products by name or description
- `GET /api/products/category/{category}` - Get products by category
- `GET /api/products/price-range?minPrice={min}&maxPrice={max}` - Get products by price range
- `GET /api/products/low-stock?quantity={qty}` - Get products with low stock
- `GET /api/products/user/{userId}` - Get products by user
- `GET /api/products/user/{userId}/category/{category}` - Get products by user and category
- `PUT /api/products/{id}/stock?stockQuantity={qty}` - Update product stock
- `PUT /api/products/{id}/reduce-stock?quantity={qty}` - Reduce product stock

## H2 Database Console

Access the H2 database console at: `http://localhost:8080/h2-console`

- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: `password`

## Sample Data

The application comes with pre-loaded sample data:
- 4 sample users
- 8 sample products with different categories

## Testing the API

You can test the API using tools like:
- Postman
- curl
- Any REST client

### Example API Calls

Create a new user:
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "newuser",
    "email": "newuser@email.com",
    "firstName": "New",
    "lastName": "User"
  }'
```

Get all users:
```bash
curl http://localhost:8080/api/users
```

Create a new product:
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "New Product",
    "description": "A new product",
    "price": 99.99,
    "stockQuantity": 10,
    "category": "Electronics"
  }'
```

## Configuration

The application configuration is in `src/main/resources/application.properties`:
- Server runs on port 8080
- H2 in-memory database is configured
- JPA/Hibernate settings for development
- Logging configuration

## Dependencies

- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- H2 Database
- Spring Boot Starter Validation
- Spring Boot DevTools (for development)
- Spring Boot Starter Test

## Future Enhancements

This project is ready for future enhancements such as:
- Adding a persistent database (PostgreSQL, MySQL)
- Implementing security with Spring Security
- Adding more complex business logic
- Creating a frontend interface
- Adding unit and integration tests
- Implementing caching
- Adding API documentation with Swagger
