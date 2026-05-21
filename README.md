# Personal Finance and Investment Advisor System

A Java-based application for managing personal finances, tracking expenses, and getting investment advice.

## Tech Stack
- **Language**: Java 17+
- **Database**: MySQL (default) or SQLite
- **GUI**: Java Swing
- **Build Tool**: Maven

## Setup Instructions

### 1. Database Setup
This application defaults to **MySQL**.
- Ensure MySQL Server is running on `localhost:3306`.
- Update credentials in `src/main/resources/application.properties` (default username is `root`).
- The application will automatically create the database `finance_db` and required tables on the first run.

### 2. Google OAuth Setup (Optional)
- Create an OAuth Desktop App in Google Cloud Console.
- Copy `src/main/resources/client_secret.json.example` to `src/main/resources/client_secret.json`.
- Replace placeholder values with your real Google OAuth credentials.
- Add `http://localhost:8888/Callback` as an authorized redirect URI.

### 3. Build and Run
Prerequisite: Maven and Java installed.

```sh
# Compile the project
mvn clean compile

# Run the application (Spring Boot)
mvn spring-boot:run
```

Use **Sign in with Google** on the login screen after OAuth setup.

## Features
- **User Management**: Register and Login.
- **Transactions**: Add Income and Expenses with categories.
- **Dashboard**: View financial summary and recent stats.
- **Advisor**: Get AI-based (rule-based) investment suggestions based on your savings rate.

## Project Structure
- `model`: POJO classes (User, Income, Expense, etc.)
- `dao`: Data Access Objects for Database interaction.
- `service`: Business logic (Advisor).
- `ui`: Swing Frames for the GUI.
- `util`: DB Connection helper.
