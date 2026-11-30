# Cricket Challenge

A web app for club cricket fans. During a stored match, fans predict the result of each ball
(DOT, RUNS, BOUNDARY or WICKET) and score points (1, 1, 3 or 5) on a live leaderboard.
An organiser page releases the balls one by one.

Built with Java 21, Spring Boot, Spring Data JPA, MySQL 8 and plain HTML, CSS and JavaScript.

## How to run it

1. Install Java 21 (Eclipse Temurin) and MySQL 8.
2. In MySQL, run `database/schema.sql` (creates the database and its four tables),
   then `database/match1.sql` (loads the stored match, 64 balls).
3. Copy `secrets.properties.example` to `secrets.properties` in the project folder
   and put your MySQL password after `spring.datasource.password=`.
4. Start the app: in IntelliJ IDEA run `CricketpredictApplication`, or in a terminal run
   `mvnw.cmd spring-boot:run` (Windows) or `./mvnw spring-boot:run` (macOS/Linux).
5. Open:
   - http://localhost:8080 for the fans' page
   - http://localhost:8080/control.html for the organiser page

## Test accounts

Eight test accounts are created when the app starts: `tester1` to `tester8`,
with passwords `cricket1` to `cricket8`.
A second user on the same computer needs another browser or an Incognito window
(tabs in one browser share the same login).

## Using a phone

Connect the phone to the same Wi-Fi as the laptop, find the laptop's IPv4 address
with `ipconfig`, and open `http://<that address>:8080` on the phone.

## Tests

- JUnit: run `mvnw.cmd test`, or in IntelliJ right-click `src/test/java` and choose Run All Tests.
  The concurrency test resets the match afterwards.
- API: import `postman/cricket-predict.postman_collection.json` into Postman,
  set `baseUrl` to `http://localhost:8080` and run the collection.

## Folders

- `src/main/java` - the Java code (controllers, services, repositories, models)
- `src/main/resources/static` - the web pages, style and JavaScript
- `src/test/java` - the JUnit tests
- `database` - the SQL files
- `postman` - the API tests
