# Spring Boot MongoDB Playground

A reference project demonstrating Spring Boot + MongoDB techniques: CRUD, pagination strategies, document relationships, query approaches, and Docker deployment.

## Stack

- Java 21, Spring Boot 4.0.6, Gradle 9.5
- Spring Data MongoDB
- Springdoc OpenAPI (Swagger UI)
- Lombok
- Docker + Docker Compose

## Running

**With Docker (recommended):**
```bash
docker compose up --build
```

**Locally (requires MongoDB on localhost:27017):**
```bash
./gradlew bootRun
```

Swagger UI: `http://localhost:8080`

---

## Techniques

### Embedded vs Referenced Documents

Two relationship strategies are demonstrated side by side.

**Embedded** — `Address` lives inside the `User` document. No extra query needed, always returned with the user. Best for data that has no independent lifecycle and is always accessed together.

```json
{
  "name": "Eliezer",
  "email": "eliezer@example.com",
  "address": {
    "street": "123 Main St",
    "city": "Miami",
    "state": "FL"
  }
}
```

**Referenced** — `Order` is a separate collection linked to `User` by `userId`. Fetched only when needed. Best for data that grows large or is queried independently.

```json
{
  "userId": "64f1a2b3c4d5e6f7a8b9c0d1",
  "status": "PENDING",
  "items": [
    { "productName": "Shirt", "quantity": 2, "price": 49.99 }
  ],
  "totalAmount": 99.98
}
```

---

### Partial Update with $set

`PUT /api/users/{id}` accepts only the fields you want to change. Uses `MongoTemplate` with `Update` under the hood — equivalent to MongoDB's `$set`.

```json
{ "name": "New Name" }
```

Fields not included in the body are left untouched.

---

### Pagination

Two strategies are implemented for comparison.

**Offset-based** (`GET /api/users?page=0&size=10&sort=name,asc`)

Built on `Pageable`. Simple but slower on large collections — MongoDB scans and discards skipped documents (`skip/limit`). Returns full page metadata.

**Cursor-based** (`GET /api/users/cursor?size=10`)

Uses `_id` as a cursor (`$gt` on an indexed field). Jumps directly to the next page without scanning. Returns `nextCursor` — pass it back to get the next page. `null` means no more pages.

```json
{
  "content": [...],
  "nextCursor": "64f1a2b3c4d5e6f7a8b9c0d1"
}
```

Uses a `size + 1` trick: fetches one extra document to determine if a next page exists, avoiding a false non-null cursor on the last page.

---

### Four Query Approaches

All four are demonstrated on the `Order` model.

**1. Derived methods** — Spring generates the query from the method name. No implementation needed.

```java
List<Order> findByUserIdAndStatus(String userId, String status);
List<Order> findByTotalAmountGreaterThan(double amount);
```

**2. `@Query`** — raw MongoDB query as a JSON string. Useful when the derived method name gets too long, or when querying nested fields.

```java
@Query("{ 'userId': ?0, 'items.productName': { $regex: ?1, $options: 'i' } }")
List<Order> findByUserIdAndProduct(String userId, String productName);
```

**3. Criteria + MongoTemplate** — programmatic query builder. Best when conditions are optional or built dynamically at runtime.

```java
List<Criteria> filters = new ArrayList<>();
if (status != null) filters.add(Criteria.where("status").is(status));
if (minAmount != null) filters.add(Criteria.where("totalAmount").gte(minAmount));
```

**4. Aggregation pipeline** — for grouping, computing, and transforming data across documents.

```java
Aggregation.newAggregation(
    Aggregation.group("userId")
        .count().as("orderCount")
        .sum("totalAmount").as("totalSpent")
)
```
`GET /api/users/{userId}/orders/summary` returns total spent and order count per user.

---

### Custom Repository Pattern

When `MongoRepository` derived methods aren't enough, a custom interface + implementation is wired in automatically by Spring Data via the `Impl` naming convention — no extra configuration needed.

```
UserRepository        extends MongoRepository + UserRepositoryCustom
UserRepositoryCustom  interface with custom method signatures
UserRepositoryCustomImpl  implementation using MongoTemplate
```

---

## API Reference

### Users — `/api/users`

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/users` | List all users (offset pagination) |
| GET | `/api/users/cursor` | List users (cursor pagination) |
| GET | `/api/users/{id}` | Get user by ID |
| POST | `/api/users` | Create user |
| PUT | `/api/users/{id}` | Partial update (only sent fields change) |
| DELETE | `/api/users/{id}` | Delete user |

### Orders — `/api/users/{userId}/orders`

| Method | Path | Description |
|--------|------|-------------|
| GET | `/orders` | List all orders for a user |
| GET | `/orders/by-status?status=` | Filter by status (derived method) |
| GET | `/orders/by-product?productName=` | Search by product name (@Query) |
| GET | `/orders/search?status=&minAmount=` | Dynamic search (Criteria) |
| GET | `/orders/summary` | Totals per user (Aggregation) |
| POST | `/orders` | Create order (`totalAmount` auto-calculated) |
| DELETE | `/orders/{id}` | Delete order |
