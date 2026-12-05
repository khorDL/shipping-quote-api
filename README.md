# Shipping Quote API

A REST API that calculates the price of sending a parcel, saves the quote, and lets you read it again.
This is a personal learning project, and all pricing rules and data are invented.

Built with Java 25, Spring Boot, Spring Data JPA, an H2 database and Maven.

## Pricing rules

- The weight is rounded up to a whole kilogram (the chargeable weight).
- The first kilogram costs RM8. Each additional kilogram costs RM2.
- The price is multiplied by the zone factor: A = 1.0, B = 1.3, C = 1.6.
- Members get 10% off.
- The weight must be more than 0 kg and at most 30 kg.
- A saved quote keeps its original price. It is not recalculated when read.

## Run it

Needs Java 25. Commands are for Windows PowerShell. On macOS or Linux, use `./mvnw` instead of `.\mvnw.cmd`.

```powershell
.\mvnw.cmd spring-boot:run
```

Run the tests:

```powershell
.\mvnw.cmd test
```

## Example

Create a quote:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/quotes -ContentType "application/json" -Body '{"weightKg": 2.5, "zone": "B", "member": true}'
```

Response (`201 Created`):

```json
{"id": 1, "chargeableWeightKg": 3, "priceBeforeDiscount": 15.60, "discount": 1.56, "finalPrice": 14.04}
```

Read it again with `GET /quotes/1`. Invalid input returns `400`, and an unknown id returns `404`, each with a `message`.

## Limitations

- Member status is taken from the request and not verified. A real system would check it through a login.
- There is no login, so anyone who knows or guesses an id can read that quote.
- There is no rate limiting.
- Sending the same request twice creates two quotes.
- It only gives quotes. It does not book or deliver parcels.
- It runs locally with an H2 file database and is not deployed.

## How I built it

I planned the spec and tickets with Claude Code. Claude set up the project and wrote the tests. I worked on the business logic with its hints and fixes.
