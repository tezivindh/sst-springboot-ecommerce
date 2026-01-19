# Ecommerce API (Spring Boot + MongoDB)

A simple, clean ecommerce backend built with Spring Boot and MongoDB. It supports basic product management, cart operations, order creation, and a mock payment flow with webhook handling.

**Highlights**
- **Products:** create and list products
- **Cart:** add items, view per-user cart, clear cart
- **Orders:** create order from cart, list user orders
- **Payments:** create payment for order, auto-mock success, webhook to update status

## Tech Stack
- **Spring Boot 4.x** (Web MVC, Validation)
- **MongoDB** (Spring Data)
- **Java 17**
- **Lombok**

## Prerequisites
- Java 17 (check with `java -version`)
- MongoDB running locally on `mongodb://localhost:27017`
- Maven (or use the included wrapper `mvnw`)

## Quickstart
1. Ensure MongoDB is running locally.
2. Build and run:

```bash
# From project root
./mvnw clean package
./mvnw spring-boot:run
# Or:
java -jar target/ecommerce-0.0.1-SNAPSHOT.jar
```

Default config lives in [src/main/resources/application.properties](src/main/resources/application.properties) and sets:
- `spring.mongodb.uri=mongodb://localhost:27017/ecommerce`
- `server.port=8080`

## Project Layout
- Entry point: [src/main/java/com/example/ecommerce/EcommerceApplication.java](src/main/java/com/example/ecommerce/EcommerceApplication.java)
- Controllers: 
	- [ProductController](src/main/java/com/example/ecommerce/controller/ProductController.java)
	- [CartController](src/main/java/com/example/ecommerce/controller/CartController.java)
	- [OrderController](src/main/java/com/example/ecommerce/controller/OrderController.java)
	- [PaymentController](src/main/java/com/example/ecommerce/controller/PaymentController.java)
	- [PaymentWebhookController](src/main/java/com/example/ecommerce/webhook/PaymentWebhookController.java)
- Services: [ProductService](src/main/java/com/example/ecommerce/service/ProductService.java), [CartService](src/main/java/com/example/ecommerce/service/CartService.java), [OrderService](src/main/java/com/example/ecommerce/service/OrderService.java), [PaymentService](src/main/java/com/example/ecommerce/service/PaymentService.java)
- Models: [Product](src/main/java/com/example/ecommerce/model/Product.java), [CartItem](src/main/java/com/example/ecommerce/model/CartItem.java), [Order](src/main/java/com/example/ecommerce/model/Order.java), [OrderItem](src/main/java/com/example/ecommerce/model/OrderItem.java), [Payment](src/main/java/com/example/ecommerce/model/Payment.java), [User](src/main/java/com/example/ecommerce/model/User.java)

## API Reference
Base URL: `http://localhost:8080/api`

### Products
- Create product: `POST /products`

```bash
curl -X POST http://localhost:8080/api/products \
	-H "Content-Type: application/json" \
	-d '{
				"name": "Keyboard",
				"description": "Mechanical",
				"price": 49.99,
				"stock": 100
			}'
```

- List products: `GET /products`

```bash
curl http://localhost:8080/api/products
```

### Cart
- Add to cart: `POST /cart/add`

Request body (`AddToCartRequest`): `{ userId, productId, quantity }`

```bash
curl -X POST http://localhost:8080/api/cart/add \
	-H "Content-Type: application/json" \
	-d '{ "userId": "u1", "productId": "p1", "quantity": 2 }'
```

- Get user cart: `GET /cart/{userId}`

```bash
curl http://localhost:8080/api/cart/u1
```

- Clear cart: `DELETE /cart/{userId}/clear`

```bash
curl -X DELETE http://localhost:8080/api/cart/u1/clear
```

### Orders
- Create order: `POST /orders`

Request body (`CreateOrderRequest`): `{ userId }`

```bash
curl -X POST http://localhost:8080/api/orders \
	-H "Content-Type: application/json" \
	-d '{ "userId": "u1" }'
```

- List user orders: `GET /orders/{userId}`

```bash
curl http://localhost:8080/api/orders/u1
```

### Payments
- Create payment: `POST /payments/create`

Request body (`PaymentRequest`): `{ orderId, amount }`

Note: `amount` is ignored server-side and derived from the order total.

```bash
curl -X POST http://localhost:8080/api/payments/create \
	-H "Content-Type: application/json" \
	-d '{ "orderId": "<orderId>", "amount": 0 }'
```

### Webhook
- Handle payment webhook: `POST /webhook/payment`

Request body (`PaymentWebhookRequest`): `{ paymentId, orderId, status }` where `status ∈ { SUCCESS, FAILED }`

```bash
curl -X POST http://localhost:8080/api/webhook/payment \
	-H "Content-Type: application/json" \
	-d '{ "paymentId": "pay_mock_123", "orderId": "<orderId>", "status": "SUCCESS" }'
```

## Payment Flow
- Creating a payment sets it to `PENDING` and starts a mock background task.
- After ~3 seconds, the server auto-updates the payment to `SUCCESS` and marks the related order `PAID`.
- You can override via the webhook to set `SUCCESS` or `FAILED` explicitly.

## Testing
Run unit tests:

```bash
./mvnw test
```

## Notes & Tips
- DTOs live under [src/main/java/com/example/ecommerce/dto](src/main/java/com/example/ecommerce/dto).
- For real payment integration, wire a client in [src/main/java/com/example/ecommerce/client/PaymentServiceClient.java](src/main/java/com/example/ecommerce/client/PaymentServiceClient.java) and configure HTTP in [src/main/java/com/example/ecommerce/config/RestTemplateConfig.java](src/main/java/com/example/ecommerce/config/RestTemplateConfig.java).
- Error handling is minimal for simplicity; expand with proper exceptions and validation as needed.
