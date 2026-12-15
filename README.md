# Smart Parking Management System

Software Design Techniques (SDT) project workspace.

## Project objective

Build a Smart Parking Management System that allows drivers to:

- find available parking spaces;
- reserve and cancel parking spots;
- enter and leave parking areas;
- start and end parking sessions;
- make simulated payments;
- receive notifications.

Parking administrators should be able to manage parking locations, spaces, prices, and availability.

## Functional scope

1. Parking location management
   - Create and manage parking locations.
   - Configure parking spaces and their properties.
   - Define pricing rules for each location.
2. Parking availability
   - Display available and occupied spaces.
   - Update space status when reservations and sessions change.
3. Reservation management
   - Reserve an available parking space.
   - Cancel or expire reservations.
   - Prevent multiple reservations for the same space.
4. Parking sessions
   - Start and end a parking session.
   - Record entry and exit times.
   - Calculate the cost based on duration.
5. Payments and notifications
   - Simulate payment processing.
   - Notify users about reservations, expirations, and completed sessions.

## Required exercises

### Exercises 1–6 — first deliverable

- [x] Exercise 1: Identify at least four design patterns used in the project.
- [x] Exercise 2: Explain why each pattern is appropriate, including the problem solved and its advantages.
- [x] Exercise 3: Create one comprehensive UML class diagram for the whole project and identify the patterns in the diagram.
- [x] Exercise 4: Create two detailed UML sequence diagrams for the main use cases.
- [x] Exercise 5: Implement a Java/Spring Boot proof of concept based on the design patterns. The implementation should demonstrate core interactions rather than the complete product.
- [x] Exercise 6: Investigate and evaluate three architectures:
  - Monolithic architecture.
  - Microservices architecture.
  - A third distributed style, selected as event-driven architecture.
  - Include structure, interactions, data flow, component/deployment diagrams, advantages, disadvantages, comparison, and a recommendation.

### Exercises 7–9 — final deliverable

- [x] Exercise 7: Implement the project using microservices, with at least two independent services, inter-service communication, Postman requests, Docker packaging, and run instructions.
- [x] Exercise 8: Add asynchronous communication through a message queue such as RabbitMQ or Kafka.
- [x] Exercise 9: Add a CI/CD pipeline that builds, tests, and deploys the services to a local Docker environment.

## Agreed design direction

For the first deliverable, use only design patterns covered in the laboratories:

- **Builder** — construct parking locations with spaces and pricing configuration.
- **Strategy** — support different pricing calculations.
- **Observer** — notify users and other components about parking events.
- **Adapter** — connect the application to a simulated payment provider through a common payment interface.

The first implementation will be a small Spring Boot monolith with in-memory data. The later microservices implementation belongs to Exercises 7–9.

## Initial proof-of-concept scope

- Create a parking location and configure its spaces.
- Display space availability.
- Reserve and cancel a parking space.
- Start and end a parking session.
- Calculate a parking cost using a pricing strategy.
- Process a simulated payment through the payment adapter.
- Publish notifications through observers.

## Technology baseline

- Java.
- Spring Boot.
- Maven.
- JUnit tests.
- PlantUML or another UML tool for diagrams.
- Docker, RabbitMQ, Postman, and GitHub Actions for Exercises 7–9.

## Progress

- [x] Exercises 1–6 documentation completed.
- [x] Exercise 1 and Exercise 2 pattern documentation completed.
- [x] Exercise 3 comprehensive class diagram created.
- [x] Exercise 4 sequence diagrams created.
- [x] Exercise 5 Spring Boot proof of concept completed.
- [x] Exercise 6 architecture comparison and diagrams completed.

Rendered UML diagrams are available as SVG files in `docs/diagrams/svg/`.

Presentation explanations for Exercises 1–6 are included at the end of `DELIVERABLES.md`.
- [x] Exercises 7–9 implementation completed.

## Exercises 7–9 microservices

The microservices implementation is in `microservices/`; it runs separately from the Exercise 5 monolith.

Architecture and communication:

- Parking Service (`8081`) owns locations, spaces, reservations, and sessions.
- Payment Service (`8082`) owns payment records and processes payment requests sent synchronously by Parking Service over REST.
- Notification Service (`8083`) consumes `SESSION_COMPLETED` messages from RabbitMQ and stores simulated notifications.
- Each service has a separate PostgreSQL database. Services access only their own database.
- RabbitMQ management UI is exposed at `http://localhost:15672` (guest/guest in this local development setup).
The code is organized by component inside each service:

- Parking: `controller/`, `service/`, `domain/`, `repository/`, `dto/`, and `integration/payment/` plus `integration/messaging/`.
- Payment: `controller/`, `service/`, `domain/`, `repository/`, and `dto/`.
- Notification: `controller/`, `service/`, `domain/`, `repository/`, and `messaging/`.

Run all services and databases from the repository root:

```powershell
docker compose -p sdt-project -f microservices/docker-compose.yml up --build
```

Stop them with:

```powershell
docker compose -p sdt-project -f microservices/docker-compose.yml down
```

Run all microservice tests from the `microservices/` directory with `mvn -B test`. The current suite has eight passing unit tests: four for parking, three for payments, and one for notifications. These tests passed after the service-layer restructure. Import `microservices/postman/smart-parking-microservices.postman_collection.json` into Postman and run the requests in order. The collection saves location, reservation, and session IDs automatically. Notification delivery is asynchronous, so allow a moment after ending a session before running the final notification request. `microservices/postman/sample-successful-run.json` contains example responses from a successful end-to-end run.

The GitHub Actions workflow at `.github/workflows/microservices-ci.yml` runs each service test suite, builds and starts the `sdt-project` Docker Compose environment, checks all three health endpoints, and stops the environment. It runs on relevant pushes and pull requests, or manually through `workflow_dispatch`. The workflow passed on commit `a980bce`; [view that successful run](https://github.com/AndreiSa05/SDT-Project/actions/runs/49100895175). That run predates the current uncommitted service-layer restructure. The next push that changes `microservices/**` will run CI on the refactored code. Its Docker deployment runs on a temporary GitHub-hosted runner and is stopped after the health checks.
