# High-Throughput Event-Driven Flash-Sale Ticketing Engine

An industry-grade distributed ticketing engine engineered in **Java 21 (Spring Boot 3)**, **JavaScript (React)**, **Redis**, **Apache Kafka**, **PostgreSQL**, and **Python (Locust)**. Built to handle high-concurrency flash sales with **0% inventory oversell**.

## Architecture Highlights
- **Distributed Mutual Exclusion:** Uses Redis `SETNX` (`setIfAbsent`) locks with TTLs so 10,000 concurrent buyers clicking checkout on the same seat never cause double-booking.
- **Idempotent Retries:** Enforces `Idempotency-Key` headers stored in Redis so flaky mobile networks never double-charge a user.
- **Asynchronous Event-Driven Queue:** Decouples seat reservation from slow payment & database writes via **Apache Kafka** (`ticket-orders` topic), returning `202 Accepted` in `<15ms`.
- **Optimistic Locking:** Protects PostgreSQL `SeatInventory` rows using JPA `@Version` annotations.
- **Multi-Environment CI/CD:** Full GitHub Actions workflow (`ci-cd.yml`) running JUnit 5 + Mockito unit tests, a JaCoCo coverage gate, Docker Compose smoke tests, and Kubernetes HPA manifests.

## Quick Start (Local Development)

```bash
# 1. Boot PostgreSQL, Redis, Kafka, Spring Boot Backend, and React Frontend
docker compose -f deploy/docker-compose.dev.yml up --build -d

# 2. Run End-to-End Smoke Tests (Health + Idempotency + 409 Lock Contention)
pip install -r load-tests/requirements.txt
python load-tests/smoke_test.py

# 3. Run High-Concurrency Load Test (Locust UI at http://localhost:8089)
locust -f load-tests/locustfile.py --host http://localhost:8080
```
