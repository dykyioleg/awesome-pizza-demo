# Awesome Pizza Demo - REST API

A Spring Boot application for managing pizza orders using Java Virtual Threads. This application provides REST APIs for a pizzeria to manage customer orders without requiring user registration.

## Features

- **Create Orders**: Customers can place pizza orders
- **Track Orders**: Users can track their order status using an order code
- **Order Queue**: Pizza chefs can view pending and in-progress orders
- **Update Status**: Chefs can update order status through the preparation workflow
- **Java Virtual Threads**: Leverages Java 21's virtual threads for improved scalability

## Technology Stack

- **Java 21** with Virtual Threads
- **Spring Boot 4.0.6**
- **Spring Data JPA** with H2 in-memory database
- **Spring Web MVC**
- **JUnit 5** for unit testing
- **Mockito** for mocking

## Order Status Workflow

Orders follow a strict status progression:

1. **PENDING** → Order received, waiting to be processed
2. **PREPARING** → Chef is preparing the pizza
3. **READY** → Pizza is ready for pickup/delivery
4. **COMPLETED** → Order fulfilled

## API Endpoints

### 1. Create a New Order

**POST** `/api/orders`

Creates a new pizza order.

**Request Body:**
```json
{
  "customerName": "John Doe",
  "pizzas": ["Margherita", "Pepperoni", "Hawaiian"]
}
```

**Response:** (201 Created)
```json
{
  "id": 1,
  "orderCode": "ABC123XY",
  "customerName": "John Doe",
  "pizzas": ["Margherita", "Pepperoni", "Hawaiian"],
  "status": "PENDING",
  "createdAt": "2026-04-27T10:30:00",
  "updatedAt": "2026-04-27T10:30:00"
}
```

### 2. Get Order Status

**GET** `/api/orders/{orderCode}`

Retrieve order details and current status using the order code.

**Response:** (200 OK)
```json
{
  "id": 1,
  "orderCode": "ABC123XY",
  "customerName": "John Doe",
  "pizzas": ["Margherita", "Pepperoni", "Hawaiian"],
  "status": "PREPARING",
  "createdAt": "2026-04-27T10:30:00",
  "updatedAt": "2026-04-27T10:35:00"
}
```

### 3. Get Order Queue (For Chef)

**GET** `/api/orders/queue`

Returns all orders that are PENDING or PREPARING, sorted by creation time.

**Response:** (200 OK)
```json
[
  {
    "id": 1,
    "orderCode": "ABC123XY",
    "customerName": "John Doe",
    "pizzas": ["Margherita", "Pepperoni"],
    "status": "PENDING",
    "createdAt": "2026-04-27T10:30:00",
    "updatedAt": "2026-04-27T10:30:00"
  },
  {
    "id": 2,
    "orderCode": "DEF456UV",
    "customerName": "Jane Smith",
    "pizzas": ["Quattro Formaggi"],
    "status": "PREPARING",
    "createdAt": "2026-04-27T10:32:00",
    "updatedAt": "2026-04-27T10:35:00"
  }
]
```

### 4. Get All Orders

**GET** `/api/orders`

Returns all orders in the system.

**Response:** (200 OK)
```json
[
  {
    "id": 1,
    "orderCode": "ABC123XY",
    "customerName": "John Doe",
    "pizzas": ["Margherita"],
    "status": "COMPLETED",
    "createdAt": "2026-04-27T10:30:00",
    "updatedAt": "2026-04-27T11:00:00"
  }
]
```

### 5. Update Order Status (For Chef)

**PATCH** `/api/orders/{orderCode}/status`

Updates the status of an order. Status transitions must follow the workflow.

**Request Body:**
```json
{
  "status": "PREPARING"
}
```

**Response:** (200 OK)
```json
{
  "id": 1,
  "orderCode": "ABC123XY",
  "customerName": "John Doe",
  "pizzas": ["Margherita", "Pepperoni"],
  "status": "PREPARING",
  "createdAt": "2026-04-27T10:30:00",
  "updatedAt": "2026-04-27T10:35:00"
}
```

## Error Responses

### 400 Bad Request
```json
{
  "message": "Customer name is required"
}
```

### 404 Not Found
```json
{
  "message": "Order not found with code: INVALID"
}
```

### 400 Bad Request (Invalid Status Transition)
```json
{
  "message": "Invalid status transition from PENDING to COMPLETED"
}
```

## Running the Application

### Prerequisites

- Java 21 or higher
- Gradle (included via Gradle Wrapper)

### Build the Project

```bash
./gradlew clean build
```

### Run the Application

```bash
./gradlew bootRun
```

The application will start on `http://localhost:8080`

### Run Tests

```bash
./gradlew test
```

## Virtual Threads Configuration

The application is configured to use Java Virtual Threads for improved concurrency:

- **application.properties**: `spring.threads.virtual.enabled=true`
- **VirtualThreadConfig.java**: Custom async executor using virtual threads

## Testing with cURL or REST Clients

### Create an Order

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "pizzas": ["Margherita", "Pepperoni"]
  }'
```

### Get Order Status

```bash
curl http://localhost:8080/api/orders/{orderCode}
```

### Get Order Queue

```bash
curl http://localhost:8080/api/orders/queue
```

### Update Order Status

```bash
curl -X PATCH http://localhost:8080/api/orders/{orderCode}/status \
  -H "Content-Type: application/json" \
  -d '{
    "status": "PREPARING"
  }'
```

## Database Console

The H2 database console is available at: `http://localhost:8080/h2-console`

- **JDBC URL**: `jdbc:h2:mem:pizzadb`
- **Username**: `sa`
- **Password**: (empty)

## Project Structure

```
src/main/java/com/example/awesome_pizza_demo/
├── AwesomePizzaDemoApplication.java      # Main application class
├── config/
│   └── VirtualThreadConfig.java           # Virtual threads configuration
├── controller/
│   └── OrderController.java               # REST API endpoints
├── dto/
│   ├── CreateOrderRequest.java            # Request DTOs
│   ├── OrderResponse.java                 # Response DTOs
│   └── UpdateOrderStatusRequest.java
├── model/
│   ├── Order.java                         # Order entity
│   └── OrderStatus.java                   # Status enum
├── repository/
│   └── OrderRepository.java               # JPA repository
└── service/
    └── OrderService.java                  # Business logic

src/test/java/com/example/awesome_pizza_demo/
├── AwesomePizzaDemoApplicationTests.java  # Application tests
└── service/
    └── OrderServiceTest.java              # Service unit tests
```
