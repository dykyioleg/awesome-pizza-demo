# UML Diagrams - Awesome Pizza System

## Component Diagram

Shows the main components and their relationships.

```plantuml
@startuml

title Component Diagram - Awesome Pizza System

actor Customer
actor Chef

package "Spring Boot Application" {
    [OrderController] as Controller
    [OrderService] as Service
    [OrderRepository] as Repository
}

database "H2 Database" as DB

Customer --> Controller : HTTP REST
Chef --> Controller : HTTP REST
Controller --> Service : calls
Service --> Repository : calls
Repository --> DB : JPA

note right of Controller
  REST API:
  - POST /api/orders
  - GET /api/orders/{code}
  - GET /api/orders/queue
  - PATCH /api/orders/{code}/status
end note

note right of Service
  Business Logic:
  - Validation
  - Status transitions
  - Queue management
end note

note right of DB
  Tables:
  - pizza_orders
  - order_pizzas
end note

@enduml
```

---

## Sequence Diagram

Shows the complete order flow from creation to fulfillment.

```plantuml
@startuml

title Sequence Diagram - Complete Order Flow

actor Customer
participant Controller
participant Service
participant Repository
database Database
actor Chef

== Create Order ==

Customer -> Controller : POST /api/orders
Controller -> Service : createOrder()
Service -> Service : validate
Service -> Repository : save()
Repository -> Database : INSERT
Database --> Repository : order saved
Repository --> Service : Order
Service --> Controller : Order
Controller --> Customer : 201 Created\n{orderCode: "ABC123"}

== Track Order ==

Customer -> Controller : GET /api/orders/ABC123
Controller -> Service : getOrderByCode()
Service -> Repository : findByOrderCode()
Repository -> Database : SELECT
Database --> Repository : order data
Repository --> Service : Order
Service --> Controller : Order
Controller --> Customer : 200 OK\n{status: "PENDING"}

== Chef Views Queue ==

Chef -> Controller : GET /api/orders/queue
Controller -> Service : getOrderQueue()
Service -> Repository : findByStatusIn()
Repository -> Database : SELECT WHERE status\nIN ('PENDING', 'PREPARING')
Database --> Repository : orders list
Repository --> Service : List<Order>
Service --> Controller : List<Order>
Controller --> Chef : 200 OK\nQueue list

== Update Status ==

Chef -> Controller : PATCH /api/orders/ABC123/status\n{status: "PREPARING"}
Controller -> Service : updateOrderStatus()
Service -> Service : validateStatusTransition()
Service -> Repository : save()
Repository -> Database : UPDATE status
Database --> Repository : updated
Repository --> Service : Order
Service --> Controller : Order
Controller --> Chef : 200 OK\n{status: "PREPARING"}

note over Customer, Chef
  Order lifecycle:
  PENDING → PREPARING → READY → COMPLETED
end note

@enduml
```

---

## How to Render

**Online** (easiest):
1. Go to: https://www.plantuml.com/plantuml
2. Copy diagram code
3. Paste and click "Submit"
4. Download as PNG

**VS Code**:
1. Install "PlantUML" extension
2. Open this file
3. Press Alt+D to preview

