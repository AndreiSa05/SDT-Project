# Smart Parking Management System — Deliverables

This file records the completed project deliverables and presentation notes. Exercises 1–6 form the first milestone; Exercises 7–9 form the final microservices milestone. Implementation, tests, Docker deployment, Postman artifacts, and the CI/CD workflow are complete.

## Current decisions

- The project will use four patterns learned in the laboratories: Builder, Strategy, Observer, and Adapter.
- The first milestone will use a small Spring Boot monolith with in-memory data.
- The implementation will focus on a core proof of concept, not every production feature.
- Exercises 7–9 are implemented in a separate microservices project under `microservices/`, with REST, RabbitMQ, Docker Compose, Postman, tests, and GitHub Actions.

## Exercise 1 — Design patterns

The project will use four design patterns studied in the laboratories. Together, they cover object construction, interchangeable business rules, event notification, and integration with an external service:

| No. | Pattern | Category | Planned use in the parking system |
|---|---|---|---|
| 1 | Builder | Creational | Builds a parking location together with its spaces, properties, and pricing configuration. |
| 2 | Strategy | Behavioral | Allows the system to switch between pricing rules, such as hourly pricing or a flat-rate rule. |
| 3 | Observer | Behavioral | Sends notifications when reservations, expirations, and parking sessions change. |
| 4 | Adapter | Structural | Converts the interface of a simulated external payment provider into the payment interface expected by the application. |

### Exercise 1 conclusion

These four patterns are selected because they are directly relevant to the system's core responsibilities and were covered in the laboratories. They will be integrated into one Spring Boot design rather than implemented as isolated examples. Their detailed justification and advantages are described in Exercise 2.

## Exercise 2 — Pattern justification

### 2.1 Builder

**Problem:** A parking location can contain several configuration values: its name, address, opening information, parking spaces, space properties, and pricing configuration. Creating it with a long constructor would make the code difficult to read and easy to misuse. It would also become harder to add optional properties later.

**Application:** `ParkingLocationBuilder` will provide readable methods such as `withName(...)`, `withAddress(...)`, `addSpace(...)`, and `withPricingStrategy(...)`. Calling `build()` will validate the required values and create a configured `ParkingLocation` object.

**Why it is useful:** Builder separates the construction process from the final domain object. Compared with a large constructor or many setter calls, it makes object creation more readable, supports optional values, and allows validation to happen in one place. It also reduces the risk of creating partially configured parking locations.

### 2.2 Strategy

**Problem:** Parking costs can be calculated using different rules. For example, one location may charge by the hour, another may use a flat rate, and a future rule may apply discounts or weekend pricing. Putting all these rules into one method would create conditional logic that becomes difficult to maintain.

**Application:** A `PricingStrategy` interface will define the cost-calculation operation. Concrete strategies such as `HourlyPricingStrategy` and `FlatRatePricingStrategy` will implement that interface. The parking session service will use the selected strategy without needing to know the details of the calculation.

**Why it is useful:** Strategy keeps pricing algorithms separate and interchangeable. Compared with a large `if/else` or `switch` statement, adding a new pricing rule does not require changing the session service. Each rule can also be tested independently.

### 2.3 Observer

**Problem:** Several components may need to react when a parking event occurs. For example, creating a reservation may require a user notification, an availability update, and an audit entry. Directly calling every dependent component from the reservation service would tightly couple them together.

**Application:** A parking event subject will publish events such as `ReservationCreated`, `ReservationCancelled`, `ReservationExpired`, and `SessionCompleted`. Observers such as `UserNotificationObserver` and `AvailabilityObserver` will subscribe to these events and react independently.

**Why it is useful:** Observer separates the component that produces an event from the components that consume it. Compared with direct method calls, new reactions can be added without modifying the reservation or session service. This improves extensibility and prepares the design for the asynchronous messaging required in Exercise 8.

### 2.4 Adapter

**Problem:** The application should use a stable payment interface, but an external or simulated payment provider may expose different method names, parameter formats, or result types. Coupling the parking session service directly to that provider would make the application harder to replace or test.

**Application:** The application will define a `PaymentGateway` interface with an operation such as `pay(amount, reservationId)`. A `SimulatedPaymentProviderAdapter` will translate this call into the interface of the simulated provider and convert its response into the application's payment result.

**Why it is useful:** Adapter isolates provider-specific details from the rest of the system. Compared with calling the provider directly from the session service, it allows the provider to be replaced with another implementation and makes testing possible with a fake or mock gateway. The core application depends on its own interface rather than on a third-party API.

### Exercise 2 conclusion

The four patterns address different design problems and work together: Builder creates valid parking configuration, Strategy calculates prices, Observer distributes parking events, and Adapter isolates payment integration. This combination keeps the proof of concept modular while remaining small enough to implement and demonstrate in Spring Boot.

## Exercise 3 — Comprehensive UML class diagram

The comprehensive class diagram has been created. It includes the domain model, application services, REST controllers, in-memory repositories, payment integration, notification components, and the four pattern areas.

Diagram file: `docs/diagrams/class-diagram.puml`

## Exercise 4 — Sequence diagrams

Two detailed sequence diagrams have been created for the main use cases:

1. **Reserve a parking space** — the user requests availability, the reservation service validates the space, creates the reservation, updates availability, and triggers a notification.
2. **End a parking session and pay** — the user leaves, the session is closed, the cost is calculated, payment is processed through the adapter, and a completion notification is sent.

Diagram files:

- `docs/diagrams/sequence-reserve-space.puml`
- `docs/diagrams/sequence-end-session-and-pay.puml`

## Exercise 5 — Spring Boot proof of concept

The Spring Boot proof of concept has been implemented. It demonstrates the interaction between the selected patterns and the core parking flow without implementing a complete production system.

Implemented components:

- Parking location and parking space domain classes.
- Reservation and parking session services.
- Builder for location creation.
- Pricing strategy interface and concrete pricing strategies.
- Observer-based notification components.
- Payment interface and simulated-provider adapter.
- REST endpoints for the core operations.
- Unit tests for the Builder, Strategy, Observer, and Adapter.

Source directory: `src/`

### Implemented demonstration flow

1. `ParkingLocationBuilder` creates a location with spaces and a pricing strategy.
2. `ReservationService` reserves an available space.
3. `ParkingEventSubject` publishes a reservation event.
4. Observers react to the event and record a notification or availability update.
5. `ParkingSessionService` starts and ends a session.
6. The selected `PricingStrategy` calculates the cost.
7. `SimulatedPaymentProviderAdapter` processes the payment through `PaymentGateway`.
8. A session-completed event is published.

### Running the proof of concept

From the project root:

```text
mvn test
mvn spring-boot:run
```

The main endpoints are:

- `POST /api/locations`
- `GET /api/locations/{id}/spaces/available`
- `POST /api/reservations`
- `DELETE /api/reservations/{id}`
- `POST /api/sessions`
- `POST /api/sessions/{id}/end`

The application uses in-memory repositories, so data is reset when the application restarts.

## Exercise 6 — Architecture investigation and evaluation

The system is evaluated using three alternatives:

| Architecture | Main focus |
|---|---|
| Monolithic | One Spring Boot application containing the domain, API, persistence, payments, and notifications. |
| Microservices | Separate Parking, Payment, and Notification services communicating through REST APIs or messages. |
| Event-driven | Services publish and consume events such as `ReservationCreated` and `SessionCompleted` through a broker. |

For each alternative, the final document must include:

- system structure and main components;
- interactions and data flow;
- component diagram;
- deployment diagram;
- advantages and disadvantages for this project.

The final comparison will recommend the most suitable architecture for the project and explain the trade-offs.

Diagram directory: `docs/diagrams/architecture/`
Rendered SVG diagrams: `docs/diagrams/svg/`

### 6.1 Monolithic architecture

**Structure and data flow:** A single Spring Boot application contains the REST API, parking domain, reservation and session services, payment integration, notification logic, and the design-pattern implementations. The application reads and writes the parking data in one database. External payment and notification providers are called by the same application.

**Advantages:** It is simple to develop, test, deploy, and explain. Transactions across parking operations are straightforward, and there is little network overhead.

**Disadvantages:** All features must be deployed together. A failure or resource problem in one module can affect the whole application. Independent scaling is difficult, and the codebase can become tightly coupled as the system grows.

### 6.2 Microservices architecture

**Structure and data flow:** The Parking Service owns locations, spaces, reservations, and sessions. The Payment Service owns payment processing, while the Notification Service owns notifications. An API Gateway routes client requests. Services communicate through REST for immediate operations and can later use messages for asynchronous events. Each service has its own data store.

**Advantages:** Services have clear responsibilities and can be developed, deployed, and scaled independently. The architecture matches the later project requirement for at least two independent services and makes technology or team separation easier.

**Disadvantages:** It introduces network failures, distributed debugging, service discovery, data consistency problems, multiple deployments, and more operational configuration than a monolith.

### 6.3 Event-driven architecture

**Structure and data flow:** Parking and session services publish domain events to a message broker. Payment, notification, and availability consumers react to those events independently. For example, `SessionCompleted` can trigger payment processing and a user notification without the session service calling both components synchronously.

**Advantages:** Components are loosely coupled and new consumers can be added without changing the event producer. Consumers can process events asynchronously and independently, which is useful for notifications and future message-queue requirements.

**Disadvantages:** Eventual consistency makes the system harder to reason about. Events may be duplicated or delivered out of order, so consumers need idempotency and retry handling. Debugging the complete flow requires tracing messages across the broker and services.

### 6.4 Comparison and recommendation

| Criteria | Monolith | Microservices | Event-driven |
|---|---|---|---|
| Initial complexity | Low | Medium/high | High |
| Deployment effort | Low | Medium | High |
| Independent scaling | Limited | Strong | Strong |
| Data consistency | Simple | Distributed | Eventual by default |
| Fit for this assignment | Good for Exercise 5 | Best overall fit | Best for asynchronous features |

For a real small parking application, the monolith would be the simplest starting point. For this assignment, **microservices are the recommended primary architecture** because Exercise 7 explicitly requires independent services, inter-service communication, Docker, and Postman testing. Exercise 8 adds RabbitMQ-based asynchronous notification messaging alongside the synchronous REST calls between Parking and Payment.

## Exercises 7–9 — Completed final milestone

### Exercise 7 — Microservices implementation

Implemented under `microservices/` as three independent Spring Boot services, each with a separate PostgreSQL database:

- **Parking Service** owns locations, spaces, reservations, and parking sessions (`microservices/parking-service/`).
- **Payment Service** owns payment records and processes payment requests from Parking over REST (`microservices/payment-service/`).
- **Notification Service** stores notifications and consumes session-completion messages (`microservices/notification-service/`).
- Docker Compose packages all services, databases, and RabbitMQ in `microservices/docker-compose.yml`.
- The Postman collection is `microservices/postman/smart-parking-microservices.postman_collection.json`; example successful responses are in `microservices/postman/sample-successful-run.json`.
- Start and stop instructions are in `README.md`.

Verification: the Postman request sequence was used for the end-to-end API flow. The services also built and started successfully in Docker, and all three Actuator health endpoints returned `UP`.

### Exercise 8 — Message queue

Implemented with RabbitMQ using the durable `parking.session.completed` queue. Parking publishes a `SESSION_COMPLETED` event after a session is completed and paid; Notification consumes it asynchronously and saves a notification. Relevant files:

- Publisher and queue configuration: `microservices/parking-service/src/main/java/com/sdt/parking/integration/messaging/ParkingEventPublisher.java`.
- Consumer event model and listener: `microservices/notification-service/src/main/java/com/sdt/notification/messaging/SessionCompletedEvent.java` and `microservices/notification-service/src/main/java/com/sdt/notification/messaging/SessionCompletedListener.java`.
- Notification queue configuration: `microservices/notification-service/src/main/java/com/sdt/notification/messaging/RabbitConfiguration.java`.

The asynchronous notification flow was verified through the Notifications API.

### Exercise 9 — CI/CD

Implemented in `.github/workflows/microservices-ci.yml`. On relevant pushes and pull requests (or manual `workflow_dispatch`), it:

1. Runs `mvn -B test` for Parking, Payment, and Notification.
2. Builds and starts the complete Docker Compose environment.
3. Checks the three Actuator health endpoints.
4. Stops the temporary Docker environment even if a prior step fails.

The tests are in each service's `src/test/java/` directory. The current service-layer suite has eight passing tests: four for Parking, three for Payment, and one for Notification. The workflow completed successfully on commit `a980bce`; [view that run](https://github.com/AndreiSa05/SDT-Project/actions/runs/49100895175). That run predates the current uncommitted service-layer restructure. The next push that changes `microservices/**` will run the workflow against this structure. The GitHub-hosted runner is the local Docker environment for each pipeline run; it is temporary and is cleaned up at the end.

## Final submission checklist

- [x] Exercise 1–6 explanations and diagrams are documented above; rendered diagrams are in `docs/diagrams/svg/`.
- [x] Exercise 7–9 implementation, Postman collection, sample run, and run instructions are included in the repository.
- [x] All three microservices have automated unit tests; all eight pass locally after the refactor.
- [ ] Run the GitHub Actions workflow on the refactored code after it is pushed.
- [ ] Before submission/presentation, import and run the Postman collection in Postman and retain any screenshots or exported evidence your instructor requests.

---

# Presentation Notes — Exercises 1–6

This section explains what was done and how the work can be presented.

## Exercise 1 — Selected design patterns

The project uses four patterns studied in the laboratories:

- **Builder** creates a configured parking location with its spaces and pricing rule.
- **Strategy** supports different pricing algorithms, such as hourly and flat-rate pricing.
- **Observer** handles parking events and notifications.
- **Adapter** connects the application to the simulated payment provider.

The patterns were selected because each one solves a different problem in the parking system. They are integrated into the same application instead of being demonstrated as unrelated examples.

## Exercise 2 — Why the patterns are appropriate

### Builder

A parking location has several configuration values: name, address, spaces, and pricing. A large constructor would be difficult to read and easy to misuse. `ParkingLocationBuilder` creates the object step by step, validates required values, and avoids partially configured locations.

### Strategy

The system can calculate prices using different rules. `PricingStrategy` defines a common interface, while `HourlyPricingStrategy` and `FlatRatePricingStrategy` implement separate algorithms. This is better than a large `if` or `switch` statement because new pricing rules can be added without changing the session service.

### Observer

Several components may react to the same event. For example, creating a reservation can require a user notification and an availability update. `ParkingEventSubject` publishes the event to `UserNotificationObserver` and `AvailabilityObserver`. This avoids directly coupling the reservation service to every future event consumer.

### Adapter

The application expects a `PaymentGateway`, while the simulated provider exposes a different method and data format. `SimulatedPaymentProviderAdapter` translates between the two interfaces. This keeps provider-specific details isolated and allows the payment provider to be replaced later.

## Exercise 3 — Class diagram explanation

The class diagram shows the static structure of the complete system:

- The domain model contains `ParkingLocation`, `ParkingSpace`, `User`, `Reservation`, `ParkingSession`, and `Payment`.
- Services contain the business logic.
- Controllers expose the REST API.
- Repositories provide in-memory persistence for the proof of concept.
- The four pattern areas show how the patterns connect to the domain and services.

Important relationships include:

- one parking location contains multiple parking spaces;
- a user can have multiple reservations;
- a reservation belongs to one parking space;
- a reservation may create one parking session;
- a parking session may have one payment.

The diagram is intentionally comprehensive because the assignment asks for one integrated class diagram rather than one diagram per pattern.

## Exercise 4 — Sequence diagram explanation

### Reserve a parking space

The driver sends a request to `ReservationController`. The request passes through `ReservationService` and `AvailabilityService`. If the space is available, the reservation is saved and marked as active. `ParkingEventSubject` then publishes a reservation-created event to the notification and availability observers. If the space is unavailable, the system returns a conflict response.

### End a session and pay

The driver requests the end of a parking session. `ParkingSessionService` records the exit time and uses `PricingStrategy` to calculate the cost. `PaymentService` calls `PaymentGateway`, which is implemented by `SimulatedPaymentProviderAdapter`. The adapter communicates with the simulated provider. After successful payment, the session is completed and a session-completed event is published.

The sequence diagrams show dynamic behavior: which component starts an operation, which components are called, how patterns participate, and how alternative error flows are handled.

## Exercise 5 — Spring Boot proof of concept

The implementation is intentionally limited in scope. It demonstrates one core flow:

```text
Create location
→ Reserve space
→ Start session
→ End session
→ Calculate cost
→ Process simulated payment
→ Publish notification event
```

The application contains domain classes, services, REST controllers, in-memory repositories, the four patterns, and unit tests. It does not include authentication, a frontend, a real database, real payment processing, microservices, or a message broker. Those features are outside the proof-of-concept scope or belong to Exercises 7–9.

The implementation can be explained as follows:

> Builder creates the parking configuration, Strategy calculates the cost, Observer distributes parking events, and Adapter isolates the payment provider. Each pattern has one clear responsibility and all four participate in the core parking flow.

## Exercise 6 — Architecture comparison

### Monolithic architecture

A single Spring Boot application contains locations, reservations, sessions, payments, notifications, and persistence. Components communicate through direct method calls and are deployed together.

It is simple to develop, test, and deploy, but it is harder to scale individual features and a failure in one part can affect the whole application.

### Microservices architecture

The system is divided into independent services, such as a Parking Service, Payment Service, and Notification Service. They communicate through REST APIs or messages and can have separate databases and deployments.

It supports independent scaling and clear service responsibilities, but introduces network failures, distributed data, more deployment configuration, and more difficult debugging.

### Event-driven architecture

Services publish events to a broker. Other components consume events such as `ReservationCreated`, `SessionCompleted`, and `PaymentCompleted`. For example, a notification consumer can react to `SessionCompleted` without the session service calling it directly.

It provides loose coupling and asynchronous processing, but introduces eventual consistency, duplicate or out-of-order event handling, retries, and message-tracing complexity.

### Final recommendation

For a small real-world parking application, a monolith would be the simplest choice. For this assignment, microservices are the recommended primary architecture because Exercise 7 explicitly requires independent services, inter-service communication, Docker, and Postman testing. Exercise 8 adds RabbitMQ alongside REST: Parking publishes session-completion events and Notification consumes them asynchronously.

## Presentation Notes — Exercises 7–9

Use these notes to present the implemented microservices and show how the services work together.

### Exercise 7 — Microservices and REST communication

**What to explain:** The system is split into independently runnable Spring Boot services, each with a separate responsibility and database:

- **Parking Service (`8081`)** manages locations, parking spaces, reservations, and sessions.
- **Payment Service (`8082`)** creates and stores simulated payments.
- **Notification Service (`8083`)** stores notifications received from the message queue.

When a parking session ends, Parking calculates the cost and calls Payment synchronously over REST. Payment saves the payment and returns its ID and status to Parking. This is direct request/response communication: Parking needs the payment result before completing the session.

**What to demonstrate:** Start the services from the project root:

```powershell
docker compose -p sdt-project -f microservices/docker-compose.yml up --build -d
```

Import and run `microservices/postman/smart-parking-microservices.postman_collection.json` in order. The main flow is: create a location, inspect available spaces, reserve a space, start a session, end the session, inspect the payment, and inspect notifications. The collection stores IDs for later requests. Check service health at `/actuator/health` on ports `8081`, `8082`, and `8083`.

### Exercise 8 — RabbitMQ asynchronous messaging

**What to explain:** After Parking completes a session and receives the payment result, it publishes a `SESSION_COMPLETED` event to the durable RabbitMQ queue `parking.session.completed`. Notification listens to that queue and saves a user notification. Parking does not wait for Notification to finish, so this part is asynchronous. A short delay before checking notifications is normal.

**What to demonstrate:** End a session in Postman, then run the collection’s notification request against `GET http://localhost:8083/api/notifications`. Point out the matching session ID and completion message. RabbitMQ's local management interface is available at `http://localhost:15672` with the development credentials `guest` / `guest`.

### Exercise 9 — CI/CD pipeline

**What to explain:** `.github/workflows/microservices-ci.yml` defines a GitHub Actions workflow. On relevant pushes and pull requests it checks out the code, sets up Java 21, runs Maven tests for all three services, builds and starts the Docker Compose environment, checks all service health endpoints, and stops the temporary environment even if a step fails.

The workflow passed on commit `a980bce`; the run is available at [GitHub Actions](https://github.com/AndreiSa05/SDT-Project/actions/runs/49100895175). The GitHub-hosted runner provides a temporary local Docker environment for the pipeline; this is a CI deployment check, not a permanent public hosting service.

The seven unit tests are located under each service's `src/test/java/` directory: three parking tests, three payment tests, and one notification test. Run the full suite from `microservices/` with `mvn -B test`.

### Short summary for the presentation

> Parking owns the parking workflow and uses REST to request a payment from Payment. After the session is completed, Parking publishes an event to RabbitMQ; Notification consumes it asynchronously. Docker Compose runs the services and their infrastructure together, while GitHub Actions tests the code, builds the containers, and checks that the services become healthy.
