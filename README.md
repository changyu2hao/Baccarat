# 🎰 Baccarat

A full-stack, web-based Baccarat simulation built with **Spring Boot**, **Spring MVC**, **Thymeleaf**, and **MySQL**.

The application includes session-based user authentication, standard Baccarat drawing rules, virtual-chip balance management, recent game history, bilingual English/Chinese UI, Docker support, and Railway deployment configuration.

> **Educational project only:** This application uses virtual credits. It does not process deposits, withdrawals, purchases, or real-money transactions.

---

## ✨ Features

### 👤 User Authentication

- User registration, login, and logout
- Session-based authentication
- Protected game routes through a Spring MVC interceptor
- Unique username validation
- Password confirmation during registration
- Passwords encrypted with BCrypt

Password requirements:

- At least 8 characters
- At least one lowercase letter
- At least one uppercase letter
- At least one number

### 🃏 Baccarat Game Engine

- Deals two initial cards to both Player and Banker
- Calculates Baccarat points using the last digit of the card total
- Face cards and tens count as zero
- Aces count as one
- Supports natural 8 and natural 9
- Implements Player third-card rules
- Implements Banker third-card rules
- Automatically determines:
    - `PLAYER_WIN`
    - `BANKER_WIN`
    - `TIE`

### 🎯 Three Virtual Bet Choices

| Bet Choice | Simulated Profit |
|------------|------------------|
| Player | 1:1 |
| Banker | 0.95:1 |
| Tie | 8:1 |

A Banker result applies a simulated 5% commission.

When the game result is a tie:

- A Tie selection receives the configured Tie return
- Player and Banker selections are treated as a push
- The original virtual bet is returned

### 💰 Virtual Balance Management

- Each new user starts with `1000.0` virtual credits
- Bet amount must be greater than zero
- Bet amount cannot exceed the current balance
- Balance is updated inside a transactional service method
- The updated balance is saved to MySQL after each round

### 📜 Game History

The application stores the following information for every round:

- User
- Selected side
- Virtual bet amount
- Player cards
- Banker cards
- Player score
- Banker score
- Final result
- Profit or loss
- Creation time

The main page displays the user's **10 most recent rounds**, ordered from newest to oldest.

### 🌐 Internationalization

The interface supports:

- English
- Simplified Chinese

Change the language using:

```text
?lang=en
```

or:

```text
?lang=zh
```

The selected locale is stored in the user's HTTP session.

### 🐳 Deployment Support

- Multi-stage Docker build
- Java 17 JDK used during the build stage
- Java 17 JRE used for the production runtime
- Runs as a non-root container user
- Railway deployment configuration
- `/health` health-check endpoint
- Configurable production database credentials
- Configurable server port

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| Backend Framework | Spring Boot 4.1.0 |
| Web Layer | Spring MVC |
| View Layer | Thymeleaf |
| Persistence | Spring Data JPA |
| ORM | Hibernate |
| Database | MySQL |
| Authentication | HTTP Session + Spring MVC Interceptor |
| Password Security | BCrypt |
| Validation | Custom password validator + request validation |
| Internationalization | Spring MessageSource |
| Locale Storage | SessionLocaleResolver |
| Build Tool | Maven Wrapper |
| Health Monitoring | Spring Boot Actuator + custom `/health` endpoint |
| Containerization | Docker |
| Cloud Deployment | Railway |

---

## 🏗️ Application Architecture

```text
Browser
   │
   ▼
Controller
   │
   ▼
Service
   │
   ▼
Repository
   │
   ▼
MySQL Database
```

The application follows a layered architecture:

- **Controller layer** handles page requests and form submissions
- **Service layer** contains authentication, Baccarat rules, and settlement logic
- **Repository layer** provides database access through Spring Data JPA
- **Entity layer** maps Java objects to MySQL tables
- **Configuration layer** manages login interception and localization

---

## 📁 Project Structure

```text
Baccarat/
├── .mvn/
│   └── wrapper/
├── src/
│   ├── main/
│   │   ├── java/com/example/baccarat/
│   │   │   ├── BaccaratApplication.java
│   │   │   │
│   │   │   ├── config/
│   │   │   │   ├── LocaleConfig.java
│   │   │   │   ├── LoginInterceptor.java
│   │   │   │   └── WebConfig.java
│   │   │   │
│   │   │   ├── controller/
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── GameController.java
│   │   │   │   └── HealthController.java
│   │   │   │
│   │   │   ├── entity/
│   │   │   │   ├── User.java
│   │   │   │   └── Game.java
│   │   │   │
│   │   │   ├── repository/
│   │   │   │   ├── UserRepository.java
│   │   │   │   └── GameRepository.java
│   │   │   │
│   │   │   ├── service/
│   │   │   │   ├── AuthService.java
│   │   │   │   └── BaccaratService.java
│   │   │   │
│   │   │   └── util/
│   │   │       └── PasswordValidator.java
│   │   │
│   │   └── resources/
│   │       ├── templates/
│   │       │   ├── index.html
│   │       │   ├── login.html
│   │       │   └── register.html
│   │       │
│   │       ├── static/
│   │       │   ├── css/
│   │       │   │   └── style.css
│   │       │   └── js/
│   │       │       └── game.js
│   │       │
│   │       ├── application.properties
│   │       ├── application-prod.properties
│   │       ├── messages.properties
│   │       └── messages_zh.properties
│   │
│   └── test/
├── Dockerfile
├── railway.toml
├── deploy.env.example
├── mvnw
├── mvnw.cmd
└── pom.xml
```

---

## 🔀 MVC Endpoints

This project currently exposes **server-rendered MVC routes**, not a public REST/JSON API.

| Endpoint | Method | Authentication | Description |
|----------|--------|----------------|-------------|
| `/` | GET | Required | Displays the main game page, user balance, and recent rounds |
| `/play` | POST | Required | Submits a virtual bet and runs one Baccarat round |
| `/login` | GET | Public | Displays the login page |
| `/login` | POST | Public | Authenticates a username and password |
| `/register` | GET | Public | Displays the registration page |
| `/register` | POST | Public | Creates a new user and starts a session |
| `/logout` | GET | Logged-in user | Invalidates the current session |
| `/health` | GET | Public | Returns `OK` for deployment health checks |

Static resources are publicly available under:

```text
/css/**
/js/**
```

---

## 📥 Request Parameters

### `POST /login`

Form parameters:

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `username` | String | Yes | Registered username |
| `password` | String | Yes | User password |

Example form:

```html
<form action="/login" method="post">
    <input type="text" name="username">
    <input type="password" name="password">
    <button type="submit">Login</button>
</form>
```

### `POST /register`

Form parameters:

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `username` | String | Yes | New unique username |
| `password` | String | Yes | Password matching the required format |
| `confirmPassword` | String | Yes | Must match `password` |

Example form:

```html
<form action="/register" method="post">
    <input type="text" name="username">
    <input type="password" name="password">
    <input type="password" name="confirmPassword">
    <button type="submit">Register</button>
</form>
```

### `POST /play`

Form parameters:

| Parameter | Type | Required | Accepted Values |
|-----------|------|----------|-----------------|
| `betChoice` | String | Yes | `PLAYER`, `BANKER`, `TIE` |
| `betAmount` | Double | Yes | Positive number not exceeding the user's balance |

Example form:

```html
<form action="/play" method="post">
    <select name="betChoice">
        <option value="PLAYER">Player</option>
        <option value="BANKER">Banker</option>
        <option value="TIE">Tie</option>
    </select>

    <input type="number"
           name="betAmount"
           min="1"
           step="0.1">

    <button type="submit">Play Round</button>
</form>
```

---

## 🗃️ Data Model

### `users`

| Field | Type | Description |
|-------|------|-------------|
| `id` | Long | Primary key |
| `username` | String | Unique username, maximum 50 characters |
| `password` | String | BCrypt password hash |
| `balance` | Double | Current virtual-credit balance |
| `createdAt` | LocalDateTime | Account creation time |

A new account receives:

```text
1000.0 virtual credits
```

### `games`

Each game record is associated with one user and stores:

| Field | Description |
|-------|-------------|
| User | Owner of the game record |
| Bet choice | Player, Banker, or Tie |
| Bet amount | Number of virtual credits selected |
| Player cards | Formatted Player card list |
| Banker cards | Formatted Banker card list |
| Result | Player win, Banker win, or Tie |
| Win amount | Profit, loss, or push amount |
| Player points | Final Player score |
| Banker points | Final Banker score |
| Created time | Round creation timestamp |

---

## 🃏 Baccarat Rule Implementation

### Card Values

| Card | Baccarat Value |
|------|----------------|
| Ace | 1 |
| 2–9 | Face value |
| 10 | 0 |
| Jack | 0 |
| Queen | 0 |
| King | 0 |

The final score is:

```text
sum of card values % 10
```

Examples:

```text
7 + 8 = 15 → score 5
K + 9 = 9  → score 9
4 + 3 + 8 = 15 → score 5
```

### Natural Result

When Player or Banker starts with 8 or 9:

- No third card is drawn
- The round is resolved immediately

### Player Drawing Rule

- Player draws with a score from 0 to 5
- Player stands with a score of 6 or 7

### Banker Drawing Rule

When Player stands:

- Banker draws with 0–5
- Banker stands with 6–7

When Player draws a third card:

| Banker Score | Banker Action |
|--------------|---------------|
| 0–2 | Always draw |
| 3 | Draw unless Player's third card is 8 |
| 4 | Draw when Player's third card is 2–7 |
| 5 | Draw when Player's third card is 4–7 |
| 6 | Draw when Player's third card is 6 or 7 |
| 7 | Stand |

---

## 🚀 Local Development

### Prerequisites

Install:

- Java 17
- MySQL 8+
- Git

The Maven Wrapper is already included, so a separate Maven installation is optional.

### 1. Clone the Repository

```bash
git clone https://github.com/changyu2hao/Baccarat.git
cd Baccarat
```

### 2. Create a MySQL Database

```sql
CREATE DATABASE baccarat;
```

### 3. Configure the Database

Update:

```text
src/main/resources/application.properties
```

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/baccarat?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
```

Do not commit real database passwords to GitHub.

### 4. Run the Application

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

The default local address is:

```text
http://localhost:8080
```

---

## 🧪 Build and Test

Run tests:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

Create the production JAR:

```bash
./mvnw clean package
```

Run the packaged application:

```bash
java -jar target/Baccarat-0.0.1-SNAPSHOT.jar
```

---

## 🐳 Docker

### Build the Image

```bash
docker build -t baccarat-app .
```

### Run the Container

```bash
docker run \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DATABASE_URL="jdbc:mysql://host:3306/database" \
  -e DATABASE_USERNAME="username" \
  -e DATABASE_PASSWORD="password" \
  baccarat-app
```

The Dockerfile uses a multi-stage build:

1. Java 17 JDK builds the application
2. Java 17 JRE runs the packaged JAR
3. The application runs under a non-root user

---

## 🚢 Railway Deployment

The included `railway.toml` configures:

- Dockerfile-based builds
- `/health` health checks
- 300-second health-check timeout
- Restart on failure
- Maximum of 3 restart attempts

Set these Railway variables:

```text
SPRING_PROFILES_ACTIVE=prod
PORT=8080
DATABASE_URL=jdbc:mysql://HOST:PORT/DATABASE?useSSL=true&serverTimezone=UTC&allowPublicKeyRetrieval=true
DATABASE_USERNAME=your_username
DATABASE_PASSWORD=your_password
```

Railway MySQL variables may also be used:

```text
MYSQLHOST
MYSQLPORT
MYSQLDATABASE
MYSQLUSER
MYSQLPASSWORD
```

Do not commit a real `.env` file or production credentials.

---

## 🔒 Security Notes

The project currently uses:

- BCrypt password hashing
- Session-based authentication
- Unique usernames
- Password-format validation
- Login interception for `/` and `/play`
- Non-root Docker execution
- Environment variables for production database credentials

Potential future improvements:

- Replace `Double` monetary values with `BigDecimal`
- Add CSRF protection through Spring Security Web
- Add session-expiration configuration
- Add rate limiting for login attempts
- Add account-lockout protection
- Use cryptographically secure card generation where appropriate
- Validate `betChoice` against an enum
- Add database-level locking for concurrent balance updates
- Add integration and service tests
- Add structured error responses if a REST API is introduced

---

## 🧭 Possible Future REST API

The current project does not expose a JSON REST API.

A future REST version could use routes such as:

```text
POST /api/auth/register
POST /api/auth/login
POST /api/auth/logout

GET  /api/users/me
GET  /api/games/recent
POST /api/games
GET  /api/health
```

Example request body:

```json
{
  "betChoice": "PLAYER",
  "betAmount": 50.0
}
```

Example response structure:

```json
{
  "result": "PLAYER_WIN",
  "playerCards": ["A♠", "8♥"],
  "bankerCards": ["4♣", "3♦"],
  "playerPoints": 9,
  "bankerPoints": 7,
  "winAmount": 50.0,
  "balance": 1050.0
}
```

These API routes are proposed enhancements and are **not currently implemented**.

---

## 🐛 Troubleshooting

### Database Connection Failed

Verify:

- MySQL is running
- The database exists
- Host and port are correct
- Username and password are correct
- Production environment variables are set

### Redirected to the Login Page

The `/` and `/play` routes require:

```text
userId
```

to be stored in the HTTP session.

Log in or register before opening the game page.

### Railway Health Check Failed

Confirm:

- `/health` returns `OK`
- Railway's health-check path is `/health`
- The application is using Railway's `PORT`
- The production database is reachable
- `SPRING_PROFILES_ACTIVE=prod` is configured

### Password Rejected

The password must contain:

- At least 8 characters
- One uppercase letter
- One lowercase letter
- One number

---

## 📌 Current Limitations

- The project uses MVC form submissions rather than a REST API
- Authentication is custom session-based authentication rather than full Spring Security Web
- Only the latest 10 rounds are displayed
- Game values use `Double` rather than `BigDecimal`
- Card generation uses Java's `Random`
- There is no role or administrator system
- There is no password-reset feature
- There is no email verification
- There is no pagination for older game records
- There is no public leaderboard
- There are no real-money transactions

---

## 👨‍💻 Author

**GitHub:** [changyu2hao](https://github.com/changyu2hao)

**Repository:** [changyu2hao/Baccarat](https://github.com/changyu2hao/Baccarat)

---

## 📜 Disclaimer

This repository is an educational software-development project using virtual credits.

It does not provide real-money betting, deposits, withdrawals, prizes, or financial services.

---

## 📄 License

No license file is currently included in the repository.

Add a license such as MIT only after creating a corresponding `LICENSE` file.