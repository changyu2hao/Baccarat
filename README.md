# 🎰 Baccarat

A web-based Baccarat game built with **Spring Boot**, featuring user authentication, full standard Baccarat card rules, balance management, game history, and deployment on Railway.

👉 [Play the game here](https://baccarat-production-e141.up.railway.app)

---

## ✨ Features

- **User System** — Register, log in, and log out; passwords are hashed with BCrypt
- **Full Card Rules** — Strictly implements standard Baccarat third-card rules (Natural, Player draw, Banker draw)
- **Three Bet Types** — Player (1:1), Banker (1:0.95, 5% commission), Tie (1:8)
- **Balance System** — New users receive ¥1,000 starting chips; winnings and losses are settled in real time
- **Game History** — Displays recent rounds with cards, scores, bet choice, and profit/loss
- **Bilingual UI** — English / Chinese switchable at any time via `?lang=en` / `?lang=zh`
- **Docker Support** — Multi-stage build for a lean production image
- **Railway Ready** — Ships with `railway.toml` for zero-config cloud deployment

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|------------|
| Backend Framework | Spring Boot 4.1.0 (Spring MVC) |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL 8+ |
| Template Engine | Thymeleaf |
| Security | Spring Security Crypto (BCrypt) |
| Internationalization | Spring MessageSource + SessionLocaleResolver |
| Build Tool | Maven (Maven Wrapper) |
| Java Version | Java 17 |
| Containerization | Docker (eclipse-temurin:17) |
| Cloud Deployment | Railway |

---

## 📁 Project Structure

```
Baccarat/
├── src/main/java/com/example/baccarat/
│   ├── BaccaratApplication.java        # Application entry point
│   ├── config/
│   │   ├── LocaleConfig.java           # i18n / language-switch config
│   │   ├── LoginInterceptor.java       # Session-based login interceptor
│   │   └── WebConfig.java              # MVC interceptor registration
│   ├── controller/
│   │   ├── AuthController.java         # Register / Login / Logout
│   │   ├── GameController.java         # Game page / bet handling
│   │   └── HealthController.java       # /health endpoint
│   ├── entity/
│   │   ├── User.java                   # User entity (users table)
│   │   └── Game.java                   # Game record entity (games table)
│   ├── repository/
│   │   ├── UserRepository.java
│   │   └── GameRepository.java
│   ├── service/
│   │   ├── AuthService.java            # Registration / login logic
│   │   └── BaccaratService.java        # Deal / draw / settlement logic
│   └── util/
│       └── PasswordValidator.java      # Password format validation
├── src/main/resources/
│   ├── templates/
│   │   ├── index.html                  # Main game page
│   │   ├── login.html                  # Login page
│   │   └── register.html              # Registration page
│   ├── static/
│   │   ├── css/style.css
│   │   └── js/game.js
│   ├── application.properties          # Main configuration
│   ├── application-prod.properties     # Production profile
│   ├── messages.properties             # English i18n strings
│   └── messages_zh.properties          # Chinese i18n strings
├── Dockerfile
├── railway.toml
├── deploy.env.example                  # Environment variable template
└── pom.xml
```
