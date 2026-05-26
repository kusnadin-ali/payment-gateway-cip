# Payment Gateway CIP

## Prerequisites

- [Docker Desktop](https://www.docker.com/products/docker-desktop/) ≥ 24.x (for Docker setup)
- Java 21 + Maven 3.9+ (for local setup)
- PostgreSQL 15 (for local setup)

---

## Run with Docker (Recommended)

```bash
docker-compose up --build
```

Semua service akan otomatis berjalan setelah build selesai.

| Service | URL |
|---|---|
| Payment Gateway | http://localhost:8080 |
| Core Banking | http://localhost:8081 |
| Biller Aggregator | http://localhost:8082 |

**Stop:**
```bash
docker-compose down
```
---
## Get Token :

Username -> admin

Password -> R@h4sia!

---

## Show Consumer Kafka
1. Move to Docker terminal
```bash
docker exec -it kafka-payment-gateway /bin/bash
```
2. Run this syntax
```bash
 kafka-console-consumer --topic transaction.success --from-beginning --bootstrap-server localhost:9092
```

## Swagger UI

| Service | URL |
|---|---|
| Payment Gateway | http://localhost:8080/swagger-ui.html |
| Core Banking | http://localhost:8081/swagger-ui.html |
| Biller Aggregator | http://localhost:8082/swagger-ui.html |
