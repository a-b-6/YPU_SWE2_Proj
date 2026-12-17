# Order App

A small order service used in the testing course. The backend is a Spring Boot
application; the end-to-end tests use Playwright.

## Layout

```
backend/   Spring Boot application (Java 25, Maven)
e2e/       Playwright tests, split into tests/api and tests/ui
.github/   CI workflow
```

## Run locally

Start the backend:

```
cd backend
mvn spring-boot:run
```

The app is then available on http://localhost:8080. There is a simple order
form on the home page.

Run the end-to-end tests in a second terminal:

```
cd e2e
npm install
npx playwright install chromium
npx playwright test
```

## API

| Method | Path | Description |
| --- | --- | --- |
| POST | /api/orders | Create an order |
| GET | /api/orders/{id} | Read one order |

Example request body:

```json
{ "customerId": "C-1", "quantity": 2, "unitPrice": 30 }
```

## Business rules

- A customer id is required.
- Quantity must be greater than zero.
- Unit price must be greater than zero.
- A 10% discount applies when the subtotal is greater than 100.

Read those rules carefully before writing your tests.
