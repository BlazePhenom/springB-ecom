## Minimal E‑Commerce Backend (Spring Boot + MongoDB)

**Tech stack**: Spring Boot, Spring Web, Spring Data MongoDB, Lombok, WebClient (mock payment).

### Architecture Overview
- **Client**: Postman or any HTTP client.
- **E‑Commerce API (this project)**: Runs on port **8080**.
- **Database**: MongoDB (`ecommerce_db`).
- **Payment Gateway (Mock)**:
  - `POST /api/payments/create` creates a `Payment` with status `PENDING`.
  - After 3 seconds, the app calls its own webhook `POST /api/webhooks/payment` to mark payment as `SUCCESS` and update the `Order` to `PAID`.

Main packages:
- `model`: `User`, `Product`, `CartItem`, `Order`, `OrderItem`, `Payment`
- `repository`: Spring Data MongoDB repositories
- `dto`: request DTOs (`AddToCartRequest`, `CreateOrderRequest`, `PaymentRequest`, `PaymentWebhookRequest`)
- `service`: business logic (`ProductService`, `CartService`, `OrderService`, `PaymentService`)
- `controller`: REST controllers for Products, Cart, Orders, Payments
- `webhook`: `PaymentWebhookController` for payment callbacks
- `config`: `WebClientConfig` for mock payment callback client

### ER Model (Text Description)
- **USER** (`id`, `username`, `email`, `role`)
- **PRODUCT** (`id`, `name`, `description`, `price`, `stock`)
- **CART_ITEM** (`id`, `userId`, `productId`, `quantity`)
- **ORDER** (`id`, `userId`, `totalAmount`, `status`, `createdAt`)
- **ORDER_ITEM** (`id`, `orderId`, `productId`, `quantity`, `price`)
- **PAYMENT** (`id`, `orderId`, `amount`, `status`, `paymentId`, `createdAt`)

Relationships:
- `USER 1‑N CART_ITEM`
- `USER 1‑N ORDER`
- `PRODUCT 1‑N CART_ITEM`
- `PRODUCT 1‑N ORDER_ITEM`
- `ORDER 1‑N ORDER_ITEM`
- `ORDER 1‑1 PAYMENT`

### How to Run
1. Start MongoDB (default port `27017`).
2. Check `src/main/resources/application.properties`:
   - `spring.data.mongodb.uri=mongodb://localhost:27017/ecommerce_db`
3. Build and run:
   - `./mvnw spring-boot:run`
4. The API will run on `http://localhost:8080`.

### Key APIs (for Postman)

#### 1. Product APIs
- **POST** `/api/products`
  - Body:
    ```json
    {
      "name": "Laptop",
      "description": "Gaming Laptop",
      "price": 50000.0,
      "stock": 10
    }
    ```
- **GET** `/api/products`

#### 2. Cart APIs
- **POST** `/api/cart/add`
  - Body:
    ```json
    {
      "userId": "user123",
      "productId": "prod123",
      "quantity": 2
    }
    ```
- **GET** `/api/cart/{userId}`
- **DELETE** `/api/cart/{userId}/clear`

#### 3. Order APIs
- **POST** `/api/orders`
  - Body:
    ```json
    {
      "userId": "user123"
    }
    ```
- **GET** `/api/orders/{orderId}`

#### 4. Payment + Webhook (Mock)
- **POST** `/api/payments/create`
  - Body:
    ```json
    {
      "orderId": "order123",
      "amount": 100000.0
    }
    ```
  - Returns `Payment` with status `PENDING`.
- Internally, after ~3 seconds the app calls:
  - **POST** `/api/webhooks/payment`
    ```json
    {
      "orderId": "order123",
      "paymentId": "pay_mock_...",
      "status": "SUCCESS"
    }
    ```
  - This updates:
    - `Payment.status` → `SUCCESS`
    - `Order.status` → `PAID`

Then you can:
- **GET** `/api/orders/{orderId}` to confirm the updated status and payment details.

### Suggested Test Flow
1. **Create products** via `POST /api/products`.
2. **Add items to cart** via `POST /api/cart/add`.
3. **View cart** via `GET /api/cart/{userId}`.
4. **Create order** via `POST /api/orders`.
5. **Initiate payment** via `POST /api/payments/create`.
6. Wait ~3 seconds for the webhook to fire.
7. **Check order** via `GET /api/orders/{orderId}` and verify `status: "PAID"`.

