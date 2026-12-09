# Java Online Examination System

[![Java CI](https://github.com/Syedhanifpasha/Java-Online-Examination-System/actions/workflows/maven.yml/badge.svg)](https://github.com/Syedhanifpasha/Java-Online-Examination-System/actions/workflows/maven.yml)

A command-line examination application built with **Java 17**, **JDBC** and **SQLite**. It demonstrates object-oriented programming, role-based authorization, relational database operations, password hashing and automatic scoring.

## Features
- First-launch administrator account setup (no hard-coded default password)
- Student registration and login
- Admin-only exam creation and MCQ management
- Student exam listing, answering and submission
- Automatic score calculation and attempt history
- SQLite persistence using prepared statements and foreign keys
- PBKDF2-HMAC-SHA256 password hashing with a unique random salt
- Input validation and role checks inside service methods

## Technology
| Technology | Purpose |
|---|---|
| Java 17 | Application logic and OOP |
| JDBC | Database connectivity |
| SQLite | Local persistent database |
| Maven | Dependency and build management |
| JUnit 5 | Unit testing |

## Requirements
- JDK 17 or later
- Maven 3.8 or later
- Internet access on the first Maven build to download dependencies

## Run
```bash
git clone https://github.com/Syedhanifpasha/Java-Online-Examination-System.git
cd Java-Online-Examination-System
mvn clean verify
mvn exec:java
```
On first launch, create an administrator username and password. Students can then register from the main menu. The database file `examination.db` is created locally and is excluded from Git.

## Tests and continuous integration
Run the automated test suite with:

```bash
mvn clean verify
```

GitHub Actions runs the same Java 17 Maven verification on pushes and pull requests to `main`. The current unit tests cover password hashing, unique salts, password verification, short-password rejection and malformed stored hashes. The workflow badge above shows the latest CI status.

## Project structure
```text
src/
  main/java/com/hanif/exam/
    Main.java          # Console menus and application entry point
    Database.java      # SQLite connection and schema setup
    ExamService.java   # Registration, authorization, exams and results
    PasswordUtil.java  # PBKDF2 password hashing and verification
  test/java/com/hanif/exam/
    PasswordUtilTest.java
```

## Security and scope
Passwords are not stored as plain text. SQL queries use prepared statements. This is an educational console application, not a production examination platform; it does not include a web interface, remote hosting, proctoring or distributed deployment.

## Author
**Syed Hanif Pasha** — B.Tech Information Technology (2027)

> Before presenting this project, run it, understand each class, and make personal improvements. Describe accurately which parts you implemented and which parts you adapted.
