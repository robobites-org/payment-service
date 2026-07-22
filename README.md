# Robobites Payment Service

Payment Service owns payment authorization, capture, refunds, and gateway event intake for Robobites orders. It is a compact Spring Boot service used by checkout, dispatch, and support tooling.

## Features

- Authorize card payments for food and delivery charges
- Capture authorized funds after a robot is assigned
- Issue full or partial refunds from support workflows
- Receive gateway events and update local payment state
- Build daily merchant settlement summaries

## Setup

Requirements:

- Java 17+
- Maven 3.9+

Run locally:

```powershell
mvn spring-boot:run
```

Compile:

```powershell
mvn compile
```

## Usage

Create an authorization:

```powershell
curl -Method Post http://localhost:8080/payments/authorizations -ContentType 'application/json' -Body '{"orderId":"ord_1001","merchantId":"mch_pike","customerId":"cus_87","amountCents":2199,"tipCents":400,"deliveryFeeCents":299,"currency":"USD"}'
```

Capture funds:

```powershell
curl -Method Post http://localhost:8080/payments/pay_1001/capture
```

Refund a payment:

```powershell
curl -Method Post http://localhost:8080/payments/pay_1001/refunds -ContentType 'application/json' -Body '{"amountCents":500,"reason":"missing drink","requestedBy":"support@robobites.io"}'
```
