# Trolley tracking API

The backend of a live tracking app, built with Spring Boot. Trolleys send their GPS position, a map shows them moving, and an alert opens when one leaves its zone.

**Live demo:** https://tracking.207-11-163-143.sslip.io (the login is already filled in, and the account is read-only)

![Three trolleys on the live map](docs/images/tracking.png)

The trolleys in the demo are simulated: a small program inside the app moves them every 3 seconds.

**The front end:** [tracking-front (Angular)](https://github.com/bhiri-achraf/tracking-front)

## What it does

- **Live map:** the trolleys move without refreshing the page
- **Zones:** each trolley can have one or more zones, drawn as circles on the map
- **Alerts:** one opens when a trolley leaves its zones, and closes when it comes back
- **Trip history:** the road a trolley took
- **Accounts:** login with JWT and refresh tokens, with an admin and a read-only role

## How a position travels

```
Trolley  --MQTT-->  API  -->  Kafka  -->  save it      -->  PostgreSQL and Redis
                                |              \-------->  live map (WebSocket)
                                |
                                \------>  check zones  -->  alert (WebSocket)
```

- **MQTT** is a light protocol made for small devices, so the trolleys use it to send their position.
- **Kafka** keeps the messages until they are handled. Two parts of the app read the same messages, each at its own speed: one saves the position, the other checks the zones.
- **WebSocket** sends each new position to the map, so the page doesn't have to keep asking.
- **PostGIS** measures the distance between a trolley and its zones, inside the database.
- **Redis** keeps a copy of the latest positions, so the map opens fast. If Redis stops, the app reads them from PostgreSQL.
- **Prometheus and Grafana** show the health of the app: positions per second, messages waiting, memory and slow requests.

Every night, positions older than 7 days are deleted, except the last one of each trolley.

## Built with

Java 21, Spring Boot 4.2, Spring Security, Spring Data JPA, PostgreSQL 17 with PostGIS, Flyway, Mosquitto (MQTT), Kafka, Redis, WebSocket, Prometheus, Grafana, Testcontainers, Docker

## What I learned

- **Sending messages with Kafka:** the API sends each position to a topic with `KafkaTemplate`, and other classes receive it with `@KafkaListener`. The part that receives does not depend on the part that sends.
- **WebSocket:** the server can speak first. The page listens to a topic, and the server sends it each new position and alert.

## Run it on your computer

You need Java 21, and Docker must be running: the app starts its own database, Kafka and the other services. The first start takes longer, because Docker downloads them.

1. Create a secret key for the login tokens:

   ```bash
   openssl rand -base64 32
   ```

2. Create a file named `.env` in the project folder. Put your key in it, and choose the email and password of your admin:

   ```properties
   JWT_SECRET=paste-your-key-here
   ADMIN_EMAIL=you@example.com
   ADMIN_PASSWORD=choose-a-password
   # moves the trolleys by itself
   SIMULATOR_ENABLED=true
   ```

3. Start the app (on Windows, use `mvnw.cmd`):

   ```bash
   ./mvnw spring-boot:run
   ```

4. The API runs on http://localhost:8086 and has no pages of its own. Start [tracking-front](https://github.com/bhiri-achraf/tracking-front) too, log in as your admin, and create a trolley: it appears on the map and starts to move.

Grafana is on http://localhost:3000, with its dashboard ready.

To run the tests, use `./mvnw verify`. Testcontainers starts a real database, Kafka and Redis for them. GitHub runs the same tests after each push.

## Where things are

| Folder in `src/main/java/com/tracking/tracking` | What is inside |
|---|---|
| `mqtt` | receives the positions |
| `kafka` | saves the positions and checks the zones |
| `websocket` | the live connection with the map |
| `trolley` | trolleys, positions, the copy in Redis, the nightly cleanup |
| `zone`, `alert` | zones and alerts |
| `simulator` | the program that moves the trolleys |
| `auth`, `user` | login and accounts |
| `common` | errors and pages, shared by all the others |

The Prometheus and Grafana settings are in `monitoring`. The database diagram is in `docs/tracking.dbml` (open it on [dbdiagram.io](https://dbdiagram.io)), and its changes are in `src/main/resources/db/migration`.
