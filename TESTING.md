# Testing Guide: system-integration-producer

This document explains how to test the Java producer application, including unit tests, coverage reports, and end-to-end integration.

## 📋 Prerequisites

- **Java 17+**: The project uses records and Spring Boot 3 features that require Java 17.
- **Docker & Docker Compose**: For running the message broker and mock APIs.
- **Maven**: Use the provided `./mvnw` wrapper.

---

## 🧪 Unit Testing

We use **JUnit 5** and **Mockito** for unit testing. The tests are located in `src/test/java`.

### Run all tests
```bash
./mvnw clean test
```

### Run a specific test
```bash
./mvnw test -Dtest=IntegrationServiceTest
```

---

## 📊 Test Coverage

We use **Jacoco** to measure code coverage. The plugin is configured to run automatically during the `test` phase.

### Generate Coverage Report
1.  Run the tests:
    ```bash
    ./mvnw test
    ```
2.  Open the report in your browser:
    ```bash
    # On macOS
    open target/site/jacoco/index.html
    ```

---

## 🚀 End-to-End (Integration) Testing

To verify the integration between the Producer, Mock API, and RabbitMQ, use the provided Docker Compose setup.

### 1. Start the Stack
From the project root (or parent directory containing `docker-compose.yml`):
```bash
docker compose up -d
```

### 2. Verify Producer Logs
Check if the application is fetching and publishing data:
```bash
docker logs -f system-integration-producer
```

### 3. Check RabbitMQ Management UI
1.  Navigate to `http://localhost:15672`
2.  Login with `guest` / `guest`.
3.  Go to the **Queues** tab.
4.  Verify that `customer_data` and `inventory_data` queues are receiving messages.

---

## 🔍 Troubleshooting

### `UnsupportedClassVersionError`
If you see this error, it means you are using an older version of Java (e.g., Java 8).
- **Check version**: `java -version`
- **Fix**: Install Java 17 or higher and ensure your `PATH` points to it.

### `Connection Refused` to RabbitMQ
Ensure the RabbitMQ container is healthy before starting the producer app manually.
```bash
docker ps
```
The `rabbitmq-broker` container should show `(healthy)`.
