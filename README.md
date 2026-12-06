# SmartCard

SmartCard gives learners one place to build flashcard decks, review with spaced repetition, and prepare for exams. Create public or private decks, track quiz and exam results, or use AI to turn questions from PDF and Word documents into editable multiple-choice exams. Scanned PDFs can be processed with optional Tesseract OCR.

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.5.3](https://img.shields.io/badge/Spring%20Boot-3.5.3-6DB33F)
![React 18](https://img.shields.io/badge/React-18-61DAFB)
![Vite 6](https://img.shields.io/badge/Vite-6-646CFF)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-supported-4169E1)

## Contents

- [Screenshots](#screenshots)
- [Features](#features)
- [Architecture](#architecture-and-core-flow)
- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Getting started](#getting-started)
- [API overview](#api-overview)
- [Configuration reference](#configuration-reference)

## Screenshots

| Flashcard library | Exam practice |
| --- | --- |
| ![Flashcard library](docs/images/flashcard-library.png) | ![Exam practice](docs/images/exam-practice.png) |

## Features

### Study and review

- **Build decks:** Create and manage flashcard decks with public or private visibility.
- **Review actively:** Flip, shuffle, and mark cards as known or needing review.
- **Schedule repetition:** Track due cards and review progress with spaced repetition.
- **Practice quickly:** Generate multiple-choice quizzes from deck flashcards.

### Exams and imports

- **Create exams:** Manage exams, questions, answer options, and visibility.
- **Import documents:** Extract questions from PDF, DOC, and DOCX files, review and edit the parsed content, then save it.
- **Use OCR when needed:** Optionally process scanned PDF pages with Tesseract OCR.
- **Review results:** Take timed exams, submit answers, see results and attempt history, and save incorrect questions as flashcards.

### Accounts

- **Manage access:** Register, sign in, and view or update a profile.
- **Sign in with Google:** Verify Google credentials on the backend and continue with the app's session-based login.
- **Recover accounts:** Use email-based OTP and password change flows.

## Architecture and core flow

```mermaid
flowchart LR
    Browser[React and Vite client] -->|Google Identity Services credential| API[Spring Boot REST API]
    Google[Google Identity Services] --> Browser
    API -->|JPA| DB[(PostgreSQL)]
    Browser -->|Multipart document upload| API
    API -->|PDFBox / Apache POI| Extract[Text extraction]
    Extract -->|Optional scanned PDF OCR| OCR[Tesseract]
    Extract -->|Question import assistance| AI[OpenRouter]
    AI --> API
    API -->|Editable preview and saved exam data| Browser
    API -->|OTP email| Mail[SMTP server]
```

## Tech stack

| Area | Technologies |
| --- | --- |
| Backend | Java 21, Spring Boot 3.5.3, Spring Web, Spring Data JPA, Validation, Actuator, Spring Mail |
| Data | PostgreSQL; Hibernate schema update at startup (`ddl-auto=update`) |
| Document processing | Apache PDFBox 2.0.29, Apache POI 5.2.3; optional Tesseract OCR |
| Identity and AI | Google Identity Services, Google API Client for ID token verification, OpenRouter chat completions API |
| Frontend | React 18.3.1, Vite 6, React Router 7, Axios, Framer Motion, Lucide React, Sass |
| Development and tests | Maven Wrapper, npm, Vitest 3, Spring Boot Test, Selenium 4.23.0 |

## Project structure

```text
SmartCard/
|-- docs/images/                      # README screenshots
|-- smartcard-backend/
|   |-- src/main/java/.../controller/ # REST API controllers
|   |-- src/main/java/.../service/    # Business logic and integrations
|   |-- src/main/java/.../entity/     # JPA entities
|   |-- src/main/resources/           # Configuration and safe properties template
|   `-- src/test/                     # Backend tests
`-- smartcard-frontend/
    |-- public/                       # Static assets
    `-- src/
        |-- common/                   # API clients, hooks, styles, utilities
        |-- components/               # Shared UI and layout
        `-- pages/                    # Decks, exams, review, auth, profile
```

## Getting started

### Prerequisites

- Java 21
- Node.js and npm
- PostgreSQL
- Tesseract OCR with Vietnamese and English language data, only for scanned PDF imports
- OpenRouter API key for AI-assisted exam question imports
- SMTP account credentials if email-based OTP/password flows are needed
- Google OAuth Web Client ID if Google sign-in is needed

### 1. Create the database

Create a PostgreSQL database named `smartcard` (or choose another name and update `DB_URL`). Hibernate updates the schema at startup.

### 2. Configure and run the backend

`application.properties` is intentionally ignored by Git, so a fresh clone will not contain it. From the repository root, copy the safe template and open the local file:

```powershell
Copy-Item smartcard-backend/src/main/resources/application.properties.example smartcard-backend/src/main/resources/application.properties
notepad smartcard-backend/src/main/resources/application.properties
```

Replace the sample values with your own database, AI, Google, and (if needed) SMTP settings. These are **properties file entries**:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/smartcard
spring.datasource.username=your_db_username
spring.datasource.password=your_db_password
openrouter.api-key=your_openrouter_api_key
GOOGLE_CLIENT_ID=your-google-oauth-client-id
spring.mail.username=your_smtp_username
spring.mail.password=your_smtp_password
```

Save the file. It is ignored by Git; do not commit real credentials. Alternatively, set environment variables in the same PowerShell window before starting the backend. These are **PowerShell commands**, not properties file entries:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/smartcard"
$env:DB_USERNAME = "your_db_username"
$env:DB_PASSWORD = "your_db_password"
$env:OPENROUTER_API_KEY = "your_openrouter_api_key"
$env:GOOGLE_CLIENT_ID = "your-google-oauth-client-id"
$env:SPRING_MAIL_USERNAME = "your_smtp_username"
$env:SPRING_MAIL_PASSWORD = "your_smtp_password"
```

In IntelliJ, set the same names under **Run > Edit Configurations > Environment variables**. The API listens on port `8087` by default. Other optional settings include `SERVER_PORT`, `OPENROUTER_MODEL`, `MAIL_HOST`, `MAIL_PORT`, `UPLOAD_BASE_PATH`, `TESSERACT_CMD`, and `TESSERACT_LANGUAGE`.

Run the backend from the repository root:

```powershell
cd smartcard-backend
.\mvnw.cmd spring-boot:run
```

### 3. Configure and run the frontend

From the repository root, copy the frontend environment template. Open the new local file and replace the sample Google Client ID:

```powershell
Copy-Item smartcard-frontend/.env.example smartcard-frontend/.env.local
notepad smartcard-frontend/.env.local
```

The file should contain `VITE_API_URL=http://localhost:8087` and `VITE_GOOGLE_CLIENT_ID=your-google-oauth-client-id`. Set the same Client ID in the backend properties or IntelliJ environment variables. In Google Cloud Console, add `http://localhost:5173` as an authorized JavaScript origin. This integration does not use an OAuth redirect callback or Client Secret.

On first Google sign-in, a verified email matching an existing account is linked to that account; otherwise, SmartCard creates a new `USER` account.

Then start the Vite development server:

```powershell
cd smartcard-frontend
npm install
npm run dev
```

Open the URL printed by Vite (normally `http://localhost:5173`). Backend CORS currently allows `http://localhost:5173` and `http://localhost:3000`.

### Run Selenium UI tests

Requires Java 21, Chrome, and the application services used by the test. Use a local test database; never run UI tests against production data.

Run all Selenium test classes from PowerShell:

```powershell
cd smartcard-backend
.\mvnw.cmd "-Dtest=LoginPageTest,SignupPageTest,DeckCreatePageTest" "-DbaseUrl=http://localhost:5173" "-Dheadless=true" test
```

To run one class or method, change `-Dtest` (for example, `-Dtest=LoginPageTest#testLoginSuccess`). Set `-Dheadless=false` to view Chrome. Selenium Manager resolves ChromeDriver when needed.

> **Compatibility:** The tests still default to the legacy URL `http://localhost:8088` and use legacy UI selectors. For the current app, Selenium's `baseUrl` must point to the Vite frontend (`http://localhost:5173`), not the backend API (`http://localhost:8087`). Update the selectors before relying on these tests against the current UI. Google OAuth is not covered.

**IntelliJ IDEA:** Open `smartcard-backend` as a Maven project, start the required local services, then run a class under `src/test/java/com/selenium` using the gutter icon. In **Run > Edit Configurations > JUnit > VM options**, set:

```text
-DbaseUrl=http://localhost:5173 -Dheadless=true
```

Reports: `smartcard-backend/target/surefire-reports`.

### Production frontend build

```powershell
cd smartcard-frontend
npm install
npm run build
npm run preview
```

## API overview

The REST API is served from the backend origin on port `8087` by default.
When the backend is running, interactive OpenAPI documentation is available at
`http://localhost:8087/swagger-ui.html`; the generated specification is at
`http://localhost:8087/api-docs`.

Request validation errors use the same JSON shape, with a stable `errorCode` and field-specific
messages in `fieldErrors`. Request and response DTOs keep HTTP payloads separate from JPA entities.

| Route group | Purpose |
| --- | --- |
| `/api/auth` | Login, Google login, registration, current session, logout |
| `/api/ai` | AI-generated question drafts from flashcard content |
| `/api/users` | User profile and account email/password flows |
| `/api/decks`, `/api/flashcards` | Deck and flashcard management |
| `/api/spaced-repetitions` | Due review cards and review scheduling |
| `/api/quizzes`, `/api/quiz-questions` | Flashcard quiz data |
| `/api/exams`, `/api/exam-questions`, `/api/exam-options` | Exam and question management, including document import |
| `/api/exam-attempts`, `/api/exam-attempt-answers` | Exam attempts, submissions, results, and history |

## Configuration reference

| Variable | Purpose |
| --- | --- |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL connection |
| `SERVER_PORT` | Backend HTTP port (default `8087`) |
| `GOOGLE_CLIENT_ID` | Google Web Client ID used by the backend to verify ID tokens |
| `OPENROUTER_API_KEY`, `OPENROUTER_MODEL` | AI-assisted question import |
| `MAIL_HOST`, `MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD` | SMTP delivery for account flows |
| `UPLOAD_BASE_PATH` | Uploaded file storage directory |
| `TESSERACT_CMD`, `TESSERACT_LANGUAGE` | Optional OCR executable and language configuration |
| `VITE_API_URL` | Backend base URL used by the frontend |
| `VITE_GOOGLE_CLIENT_ID` | Google Web Client ID used to render the Google sign-in button |
