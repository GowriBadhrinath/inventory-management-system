# Inventory Management System

A RESTful Inventory Management System built with **Java, Spring Boot, Spring Data JPA, and MySQL**. This project demonstrates backend development concepts through product and supplier management, purchase order processing, and stock tracking.

## Features

### 1. Product Management
- Create, retrieve, update, and delete products
- Store product details such as SKU, name, price, and stock quantity
- Prevent duplicate product SKUs
- Validate product information

### 2. Category Management
- Create, retrieve, update, and delete product categories
- Prevent deletion of categories associated with products

### 3. Supplier Management
- Create, retrieve, update, and delete suppliers
- Check supplier email uniqueness
- Prevent deletion of suppliers associated with products

### 4. Purchase Order Management
- Create and manage purchase orders
- Associate purchase orders with suppliers
- Add products and quantities to purchase orders
- Place purchase orders
- Track purchase order statuses:
  - DRAFT
  - ORDERED
  - PARTIALLY_RECEIVED
  - RECEIVED

### 5. Stock Receiving
- Receive stock against purchase order items
- Support partial and full stock receiving
- Automatically update product stock quantities
- Prevent receiving quantities greater than the outstanding ordered quantity
- Record stock movements in stock transaction history

### 6. Backend Concepts Implemented
- Layered architecture
- RESTful API development
- Spring Dependency Injection
- Spring Data JPA and entity relationships
- Bean Validation
- Custom exceptions and global exception handling
- Pagination and sorting
- JUnit and Mockito testing
- Swagger/OpenAPI documentation

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 25 | Programming language |
| Spring Boot 4.2.0 | Backend framework |
| Spring Data JPA | Database access |
| MySQL | Relational database |
| Maven | Build and dependency management |
| JUnit 5 and Mockito | Testing |
| Swagger / OpenAPI | API documentation |
| Postman | API testing |


## Project Structure

```text
src
├── main
│   ├── java/com/portfolio/inventory_management
│   │   ├── config
│   │   ├── controller
│   │   ├── entity
│   │   ├── exception
│   │   ├── repository
│   │   └── service
│   └── resources
│       └── application.properties
└── test
    └── java/com/portfolio/inventory_management
        ├── controller
        └── service
```

## API Documentation

After starting the application, access the Swagger UI at:

```text
http://localhost:8080/swagger-ui/index.html
```

Swagger UI provides an interactive interface for exploring and testing the REST API endpoints.

---
## Getting Started

### Prerequisites
- Java 25
- Maven
- MySQL

### 1. Clone the repository

```bash
git clone https://github.com/GowriBadhrinath/inventory-management-system.git
```

### 2. Navigate to the project directory

```bash
cd inventory-management-system
```

### 3. Configure MySQL

Create a MySQL database for the application.

Configure your database connection in `src/main/resources/application.properties`.

Use environment variables for sensitive values such as database passwords. Do not commit passwords or other secrets to GitHub.

### 4. Run the application

```bash
mvn spring-boot:run
```

The application will start at:

```text
http://localhost:8080
```

### 5. Run the tests

```bash
mvn clean test
```

## Future Enhancements

- Product search and filtering
- Additional reporting features
- Deployment

## Author

**Gowri Badhrinath**

GitHub: [GowriBadhrinath](https://github.com/GowriBadhrinath)

---

This project was developed as a hands-on learning experience to strengthen backend development skills using Java and Spring Boot.
