# Spec: Shipping Quote API, version 1

Status: ready to be split into tickets. Test seam: proposed, awaiting confirmation.

## Problem Statement
A sender wants to know what it costs to send a parcel before deciding to send it.
This is a personal learning project. All rules and rates are invented.

## Solution
An API that takes the **Actual Weight**, the **Zone** and whether the sender is a **Member**,
returns a **Quote** with its price breakdown, and lets the Quote be read again later.

## User Stories
1. As a sender, I want to request a Quote with weight, Zone and Member status, so that I know the price.
2. As a sender, I want part of a kilogram rounded up to the **Chargeable Weight**, so that pricing is predictable.
3. As a sender, I want an exact whole-kilogram weight to stay unchanged, so that I am not overcharged.
4. As a sender, I want the first kilogram covered by a base price, so that small parcels have one clear price.
5. As a sender, I want each additional chargeable kilogram priced the same, so that I can check the sum.
6. As a sender, I want the Zone to affect the price, so that the destination is reflected.
7. As a Member, I want my discount applied, so that I pay less.
8. As a sender, I want to see the Chargeable Weight, price before discount, discount and final price, so that I understand the Quote.
9. As a sender, I want money shown to 2 decimal places, so that amounts are clear.
10. As a sender, I want each Quote to have an identifier, so that I can find it again.
11. As a sender, I want to read a saved Quote, so that I can check it later.
12. As a sender, I want a saved Quote to keep its original price, so that a later rate change does not alter it.
13. As a sender, I want a clear message when weight is zero or negative, so that I can correct it.
14. As a sender, I want a clear message when weight is over 30 kg, so that I know the limit.
15. As a sender, I want a parcel of exactly 30 kg accepted, so that the limit is unambiguous.
16. As a sender, I want a clear message when the Zone is unknown, so that I can choose A, B or C.
17. As a sender, I want a clear message when a required value is missing, so that nothing is guessed.
18. As a sender, I want to be told when a Quote does not exist, so that I know the identifier is wrong.
19. As a sender, I want repeating a request to create a separate Quote, so that each request has its own record.
20. As a reader of the project, I want setup and run instructions, so that I can try it.

## Implementation Decisions
- Java 25 and a current Spring Boot version that supports it, built with Maven and the Maven Wrapper.
- Create a Quote: `POST /quotes`. Read a Quote: `GET /quotes/{id}`.
- Pricing: RM8 covers the first kilogram, plus RM2 for each additional chargeable kilogram.
  Multiply by the Zone factor (A 1.0, B 1.3, C 1.6), then take 10% off for a Member.
- Money uses `BigDecimal`.
- Actual Weight must be above 0 and at most 30 kg.
- Invalid or missing input returns `400 Bad Request` with a clear message.
- An unknown Quote returns `404 Not Found`.
- The calculated price and breakdown are stored, and are not recalculated on reading.
- A Quote has no expiry. Duplicate requests create separate Quotes.
- Storage is H2 saved to a file.
- Member status is taken from the request. A real system would have to verify it.

## Testing Decisions
- Test external behaviour through the HTTP API: send a request, check status and body.
- Proposed single seam: the HTTP API, with the application running against a test database.
- First example: 2.5 kg, Zone B, Member gives Chargeable Weight 3 kg,
  price before discount RM15.60, discount RM1.56, final price RM14.04.
- Boundaries: 1.0 kg, 1.01 kg, 30 kg, just over 30 kg, 0 kg.
- Also: each Zone, non-Member, unknown Zone, missing values, unknown Quote, duplicate request.
- No earlier tests exist, as this is a new project.

## Out of Scope
Booking or delivery, quote expiry, login, membership verification, idempotency,
frontend, PostgreSQL, Docker, cloud deployment.

## Further Notes
Work split: Claude sets up the project and writes failing tests, the author writes the
business logic, and Claude reviews. No employer code, documents or data.
