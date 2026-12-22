# Cashback Rewards

A Spring Boot REST service that records credit card purchases, calculates the cashback each one earns, and reports totals per card.

## Requirements

- JDK 25
- Maven 3.9 or later

## Run

```bash
mvn spring-boot:run
```

The API is served at `http://localhost:8080/api/v1`. Data is kept in an in-memory H2 database and is lost when the application stops.

## Test

```bash
mvn test
```

## API

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/purchases` | Record a purchase and calculate its cashback |
| `GET` | `/api/v1/purchases/{id}` | Get one purchase |
| `GET` | `/api/v1/cards/{cardId}/cashback` | Get purchase count, total spent and total cashback for a card |

### Record a purchase

```bash
curl -X POST http://localhost:8080/api/v1/purchases \
  -H "Content-Type: application/json" \
  -d '{
    "cardId": "card-1",
    "merchant": "Shop",
    "category": "TRAVEL",
    "amount": 250.50,
    "purchaseDate": "2025-01-15"
  }'
```

Response, `201 Created`:

```json
{
  "id": 1,
  "cardId": "card-1",
  "merchant": "Shop",
  "category": "TRAVEL",
  "amount": 250.50,
  "purchaseDate": "2025-01-15",
  "cashbackRate": 5.0,
  "cashbackAmount": 12.53
}
```

All fields are required:

| Field | Rules |
|---|---|
| `cardId` | Up to 64 characters. Use an internal ID or token, never a real card number. |
| `merchant` | Up to 100 characters |
| `category` | `GROCERIES`, `DINING`, `TRAVEL`, `FUEL` or `OTHER` |
| `amount` | Greater than 0, with at most 2 decimal places |
| `purchaseDate` | `YYYY-MM-DD`, not in the future |

### Get a card's totals

```bash
curl http://localhost:8080/api/v1/cards/card-1/cashback
```

```json
{
  "cardId": "card-1",
  "purchaseCount": 1,
  "totalSpent": 250.50,
  "totalCashback": 12.53
}
```

A card with no purchases returns zero totals.

### Errors

Errors are returned as [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem details. Invalid input returns `400`, and an unknown purchase returns `404`. When fields fail validation, `errors` lists them:

```json
{
  "title": "Bad Request",
  "status": 400,
  "detail": "Invalid request content.",
  "errors": {
    "amount": "must be greater than 0",
    "cardId": "must not be blank"
  }
}
```

## Cashback rates

Rates are percentages, set in [`application.yaml`](src/main/resources/application.yaml). The values below are examples:

```yaml
cashback:
  default-rate: 1.0   # used for any category not listed below
  rates:
    groceries: 3.0
    dining: 4.0
    travel: 5.0
    fuel: 2.0
```

Cashback is `amount × rate / 100`, rounded half up to 2 decimal places. Each purchase stores the rate it was given, so changing the configuration does not affect past purchases.

## Limitations

- No authentication or authorization
- No duplicate detection: submitting the same purchase twice earns cashback twice
- No refunds, cashback caps or multiple currencies
