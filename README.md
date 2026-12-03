# SmartCard

SmartCard brings flashcard study and exam practice together. Create public or private decks, review cards with spaced repetition, and track results from quizzes and timed exams. AI can turn questions from PDF or Word documents into editable multiple-choice exams, and generate flashcards from a topic; scanned PDFs can use optional Tesseract OCR.

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.5.3](https://img.shields.io/badge/Spring%20Boot-3.5.3-6DB33F)
![React 18](https://img.shields.io/badge/React-18-61DAFB)
![Vite 6](https://img.shields.io/badge/Vite-6-646CFF)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-supported-4169E1)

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
- **Recover accounts:** Use email-based OTP and password change flows.

## Architecture and core flow

```mermaid
flowchart LR
    Browser[React and Vite client] -->|HTTP / JSON| API[Spring Boot REST API]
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
| AI integration | OpenRouter chat completions API |
| Frontend | React 18.3.1, Vite 6, React Router 7, Axios, Framer Motion, Lucide React, Sass |
| Development and tests | Maven Wrapper, npm, Vitest 3, Spring Boot Test, Selenium 4.23.0 |

## Project structure

```text
SmartCard/
├── docs/images/                         # README screenshots
├── smartcard-backend/
│   ├── src/main/java/.../controller/    # REST API controllers
│   ├── src/main/java/.../service/       # Business logic and integrations
│   ├── src/main/java/.../entity/        # JPA entities
│   ├── src/main/resources/              # Spring configuration and samples
│   └── src/test/                        # Backend tests
└── smartcard-frontend/
    ├── public/                           # Static assets
    └── src/
        ├── common/                       # API clients, hooks, styles, utilities
        ├── components/                   # Shared UI and layout
        └── pages/                        # Decks, exams, review, auth, profile
```

## Getting started

### Prerequisites

- Java 21
- Node.js and npm
- PostgreSQL
- Tesseract OCR with the required language data, only for scanned PDF imports
- OpenRouter API key for AI-assisted exam question imports
- SMTP account credentials for email-based account flows

### 1. Create the database

Create a PostgreSQL database named `smartcard`. The backend defaults to `jdbc:postgresql://localhost:5432/smartcard`; set `DB_URL` to use another location. Hibernate updates the schema at startup.

### 2. Configure and run the backend

The backend reads settings from `smartcard-backend/src/main/resources/application.properties`. Set database, AI, and mail credentials in the environment. The examples below use PowerShell; supply your own credentials and do not commit them.

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/smartcard"
$env:DB_USERNAME = "your_db_username"
$env:DB_PASSWORD = "your_db_password"
$env:OPENROUTER_API_KEY = "your_openrouter_api_key"
$env:SPRING_MAIL_USERNAME = "your_smtp_username"
$env:SPRING_MAIL_PASSWORD = "your_smtp_password"
cd smartcard-backend
./mvnw.cmd spring-boot:run
```

The API listens on port `8087` by default. Set `SERVER_PORT` to change it. Other settings include `OPENROUTER_MODEL`, `MAIL_HOST`, `MAIL_PORT`, `UPLOAD_BASE_PATH`, `TESSERACT_CMD`, and `TESSERACT_LANGUAGE`.

### 3. Configure and run the frontend

The frontend defaults to `http://localhost:8087` for its API. If the backend uses another URL, create `smartcard-frontend/.env.local`:

```dotenv
VITE_API_URL=http://localhost:8087
```

Then start the Vite development server:

```powershell
cd smartcard-frontend
npm install
npm run dev
```

Open the URL printed by Vite (normally `http://localhost:5173`). Backend CORS currently allows `http://localhost:5173` and `http://localhost:3000`.

### Production frontend build

```powershell
cd smartcard-frontend
npm install
npm run build
npm run preview
```

## API overview

The REST API is served from the backend origin on port `8087` by default.

| Route group | Purpose |
| --- | --- |
| `/api/auth` | Login, registration, current session, logout |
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
| `OPENROUTER_API_KEY`, `OPENROUTER_MODEL` | AI-assisted question import |
| `MAIL_HOST`, `MAIL_PORT`, `SPRING_MAIL_USERNAME`, `SPRING_MAIL_PASSWORD` | SMTP delivery for account flows |
| `UPLOAD_BASE_PATH` | Uploaded file storage directory |
| `TESSERACT_CMD`, `TESSERACT_LANGUAGE` | Optional OCR executable and language configuration |
| `VITE_API_URL` | Backend base URL used by the frontend |
