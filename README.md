# Order and Inventory Microservices

A Spring Boot microservices application implementing an order management system with inventory tracking. The system consists of two independent microservices that communicate via REST APIs.

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Project Setup](#project-setup)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [Design Patterns](#design-patterns)

## Overview

This project implements a distributed system with two microservices:

1. **Inventory Service** - Manages product inventory with batch tracking and expiry date management
2. **Order Service** - Handles order placement and communicates with Inventory Service to update stock

### Key Features

- Multiple batches per product with different expiry dates
- FIFO (First In First Out) inventory management based on expiry dates
- Factory Pattern for extensible inventory handling logic
- RESTful API communication between services
- Comprehensive test coverage with unit and integration tests
- H2 in-memory database for development

## Architecture

```
┌─────────────────┐         REST API         ┌──────────────────┐
│  Order Service  │ ───────────────────────> │ Inventory Service│
│   (Port 8082)   │                           │   (Port 8081)    │
└─────────────────┘                           └──────────────────┘
       │                                              │
       │                                              │
   H2 Database                                  H2 Database
```

## Prerequisites

Before you begin, ensure you have the following installed:

- **Java 17** or higher
- **Maven 3.6+** or higher
- **IDE** (IntelliJ IDEA, Eclipse, or VS Code) - optional but recommended

## Project Setup

### 1. Clone or Navigate to the Project

```bash
cd order-inventory-microservices-assignment
```

### 2. Build the Projects

Build both services:

```bash
# Build Inventory Service
cd inventory-service
mvn clean install

# Build Order Service
cd ../order-service
mvn clean install
```

### 3. Verify Dependencies

Both services use Spring Boot 3.5.9-SNAPSHOT with the following key dependencies:
- Spring Boot Web
- Spring Data JPA
- H2 Database
- Lombok
- SpringDoc OpenAPI (Swagger)

## Running the Application

### Start Inventory Service

```bash
cd inventory-service
mvn spring-boot:run
```

The service will start on **http://localhost:8081**

### Start Order Service

In a new terminal window:

```bash
cd order-service
mvn spring-boot:run
```

The service will start on **http://localhost:8082**

**Note:** Make sure Inventory Service is running before starting Order Service, as Order Service needs to communicate with it.

### Access H2 Console

Both services have H2 console enabled:

- **Inventory Service:** http://localhost:8081/h2-console
  - JDBC URL: `jdbc:h2:mem:inventorydb`
  - Username: `sa`
  - Password: (leave empty)

- **Order Service:** http://localhost:8082/h2-console
  - JDBC URL: `jdbc:h2:mem:orderdb`
  - Username: `sa`
  - Password: (leave empty)

### Access Swagger Documentation

- **Inventory Service:** http://localhost:8081/swagger-ui.html
- **Order Service:** http://localhost:8082/swagger-ui.html

## API Documentation

### Inventory Service

Base URL: `http://localhost:8081`

#### 1. Add Product Batches

**Endpoint:** `POST /inventory/add`

**Description:** Adds inventory batches for a product. Each product can have multiple batches with different expiry dates.

**Request Body:**
```json
{
  "productId": "PROD001",
  "batches": [
    {
      "quantity": 100,
      "expiryDate": "2024-12-31"
    },
    {
      "quantity": 50,
      "expiryDate": "2025-01-15"
    }
  ]
}
```

**Response:**
```
Product and batches added successfully!
```

**Example using cURL:**
```bash
curl -X POST http://localhost:8081/inventory/add \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "PROD001",
    "batches": [
      {"quantity": 100, "expiryDate": "2024-12-31"},
      {"quantity": 50, "expiryDate": "2025-01-15"}
    ]
  }'
```

#### 2. Get Inventory by Product ID

**Endpoint:** `GET /inventory/{productId}`

**Description:** Retrieves all inventory batches for a product, sorted by expiry date (earliest first).

**Path Parameters:**
- `productId` (String) - The product identifier

**Response:**
```json
[
  {
    "id": 1,
    "productId": "PROD001",
    "quantity": 100,
    "expiryDate": "2024-12-31"
  },
  {
    "id": 2,
    "productId": "PROD001",
    "quantity": 50,
    "expiryDate": "2025-01-15"
  }
]
```

**Example using cURL:**
```bash
curl http://localhost:8081/inventory/PROD001
```

#### 3. Update Inventory

**Endpoint:** `POST /inventory/update`

**Description:** Updates inventory by deducting quantity. Uses FIFO logic - deducts from batches with earliest expiry dates first.

**Query Parameters:**
- `productId` (String) - The product identifier
- `quantity` (Integer) - The quantity to deduct

**Response:**
```
Inventory updated
```

**Example using cURL:**
```bash
curl -X POST "http://localhost:8081/inventory/update?productId=PROD001&quantity=30"
```

### Order Service

Base URL: `http://localhost:8082`

#### 1. Place Order

**Endpoint:** `POST /order`

**Description:** Places an order for a product. Automatically communicates with Inventory Service to update stock.

**Query Parameters:**
- `productId` (String) - The product identifier
- `quantity` (Integer) - The quantity to order

**Response:**
```json
{
  "id": 1,
  "productId": "PROD001",
  "quantity": 10,
  "date": "2024-11-23"
}
```

**Example using cURL:**
```bash
curl -X POST "http://localhost:8082/order?productId=PROD001&quantity=10"
```

## Testing

### Running All Tests

#### Inventory Service Tests

```bash
cd inventory-service
mvn test
```

**Test Coverage:**
- Unit tests for `InventoryService` (5 tests)
- Unit tests for `DefaultInventoryHandler` (3 tests)
- Integration tests for `InventoryController` (4 tests)
- **Total: 13 tests**

#### Order Service Tests

```bash
cd order-service
mvn test
```

**Test Coverage:**
- Unit tests for `OrderService` (2 tests)
- Integration tests for `OrderController` (2 tests)
- **Total: 5 tests (including application context test)**

### Test Structure

#### Unit Tests

Unit tests use **JUnit 5** and **Mockito** to test service logic in isolation:

- `InventoryServiceTest.java` - Tests inventory service methods with mocked dependencies
- `DefaultInventoryHandlerTest.java` - Tests FIFO inventory deduction logic
- `OrderServiceTest.java` - Tests order placement and inventory service communication

#### Integration Tests

Integration tests use **@SpringBootTest** and **MockMvc** to test REST endpoints with real Spring context:

- `InventoryControllerIntegrationTest.java` - Tests all inventory endpoints with H2 database
- `OrderControllerIntegrationTest.java` - Tests order endpoint with mocked RestTemplate

### Running Specific Test Classes

```bash
# Run specific test class
mvn test -Dtest=InventoryServiceTest

# Run specific test method
mvn test -Dtest=InventoryServiceTest#testAddProductWithBatches_Success
```

### Test Results

All tests should pass successfully:

```
Inventory Service: 13 tests - All passing ✅
Order Service: 5 tests - All passing ✅
Total: 18 tests - 100% success rate
```

## Project Structure

### Inventory Service

```
inventory-service/
├── src/
│   ├── main/
│   │   ├── java/com/example/inventory_service/
│   │   │   ├── controller/
│   │   │   │   └── InventoryController.java
│   │   │   ├── service/
│   │   │   │   └── InventoryService.java
│   │   │   ├── repository/
│   │   │   │   └── InventoryBatchRepository.java
│   │   │   ├── model/
│   │   │   │   ├── InventoryBatch.java
│   │   │   │   └── Product.java
│   │   │   ├── dto/
│   │   │   │   └── CreateInventoryRequest.java
│   │   │   ├── factory/
│   │   │   │   ├── InventoryHandler.java
│   │   │   │   ├── DefaultInventoryHandler.java
│   │   │   │   └── InventoryHandlerFactory.java
│   │   │   └── InventoryServiceApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/inventory_service/
│           ├── service/
│           │   └── InventoryServiceTest.java
│           ├── factory/
│           │   └── DefaultInventoryHandlerTest.java
│           └── controller/
│               └── InventoryControllerIntegrationTest.java
└── pom.xml
```

### Order Service

```
order-service/
├── src/
│   ├── main/
│   │   ├── java/com/example/order_service/
│   │   │   ├── controller/
│   │   │   │   └── OrderController.java
│   │   │   ├── service/
│   │   │   │   └── OrderService.java
│   │   │   ├── model/
│   │   │   │   ├── OrderEntity.java
│   │   │   │   └── repository/
│   │   │   │       └── OrderRepository.java
│   │   │   └── OrderServiceApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/order_service/
│           ├── service/
│           │   └── OrderServiceTest.java
│           └── controller/
│               └── OrderControllerIntegrationTest.java
└── pom.xml
```

## Design Patterns

### Factory Pattern

The Inventory Service implements the Factory Pattern for extensible inventory handling:

- **InventoryHandler** - Interface defining inventory update contract
- **DefaultInventoryHandler** - Implements FIFO logic (earliest expiry first)
- **InventoryHandlerFactory** - Factory class that can be extended to support different strategies

**Future Extensibility:**
The factory can easily be extended to support:
- LIFO (Last In First Out)
- Priority-based handling
- Custom business rules

**Example Extension:**
```java
public InventoryHandler getHandler(String type) {
    switch(type) {
        case "fifo": return defaultHandler;
        case "lifo": return lifoHandler;
        case "priority": return priorityHandler;
        default: return defaultHandler;
    }
}
```

## Configuration

### Inventory Service Configuration

File: `inventory-service/src/main/resources/application.properties`

```properties
server.port=8081
spring.h2.console.enabled=true
spring.datasource.url=jdbc:h2:mem:inventorydb
spring.jpa.hibernate.ddl-auto=create
spring.jpa.show-sql=true
```

### Order Service Configuration

File: `order-service/src/main/resources/application.properties`

```properties
server.port=8082
spring.h2.console.enabled=true
spring.datasource.url=jdbc:h2:mem:orderdb
spring.jpa.hibernate.ddl-auto=create
spring.jpa.show-sql=true
inventory.service.url=http://localhost:8081
```

## Troubleshooting

### Common Issues

1. **Port Already in Use**
   - Change the port in `application.properties`
   - Or stop the process using the port

2. **Order Service Cannot Connect to Inventory Service**
   - Ensure Inventory Service is running on port 8081
   - Check `inventory.service.url` in Order Service configuration

3. **Tests Failing**
   - Ensure both services are built: `mvn clean install`
   - Check Java version: `java -version` (should be 17+)

4. **Database Issues**
   - H2 databases are in-memory and reset on application restart
   - Use H2 console to verify data

## License

This project is for educational purposes.

## Author

Created as part of a microservices assignment demonstrating Spring Boot, REST APIs, and design patterns.

