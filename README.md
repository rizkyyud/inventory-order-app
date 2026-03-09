# Inventory Order App

Spring Boot 3 + Java 17 application for managing `Item`, `Inventory`, and `Order` using H2 database.

## Features
- CRUD Item
- CRUD Inventory
- CRUD Order
- Pagination support
- Optional remaining stock on item API
- Validation for mandatory fields
- Global exception handling
- JUnit tests
- Postman collection included

## Stock Formula
Remaining stock per item is calculated as:

`TOP_UP(T) - WITHDRAWAL(W) - ORDER_QTY`

## Tech Stack
- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- H2 Database
- JUnit / MockMvc

## Run
```bash
mvn spring-boot:run
```

## Test
```bash
mvn test
```

## H2 Console
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: *(empty)*

## API Examples
### Item
- `GET /api/items?page=0&size=10&includeStock=true`
- `GET /api/items/{id}?includeStock=true`
- `POST /api/items`
- `PUT /api/items/{id}`
- `DELETE /api/items/{id}`

### Inventory
- `GET /api/inventories?page=0&size=10`
- `GET /api/inventories/{id}`
- `POST /api/inventories`
- `PUT /api/inventories/{id}`
- `DELETE /api/inventories/{id}`

### Order
- `GET /api/orders?page=0&size=10`
- `GET /api/orders/{id}`
- `POST /api/orders`
- `PUT /api/orders/{id}`
- `DELETE /api/orders/{id}`
