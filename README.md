# SmartCard

> SmartCard is a flashcard and exam practice application for creating study decks, reviewing cards, and preparing quizzes from documents.

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.5.3](https://img.shields.io/badge/Spring%20Boot-3.5.3-6DB33F)
![React 18](https://img.shields.io/badge/React-18-61DAFB)
![Vite 6](https://img.shields.io/badge/Vite-6-646CFF)

## Screenshots

| Study library                                           | Exam practice                                   |
| ------------------------------------------------------- | ----------------------------------------------- |
| ![Flashcard library](docs/images/flashcard-library.png) | ![Exam practice](docs/images/exam-practice.png) |

Add screenshots at the paths shown above when they are available.

## Key Features

- Create and browse flashcard decks, with public/private visibility.
- Study cards in a 3D flip view, mark cards as known or needing review, shuffle a study session, and track local study activity.
- Practice a quick multiple-choice quiz generated from a deck's flashcards.
- Create exams and manage questions and answer options.
- Import questions from PDF, DOC, and DOCX files with an editable preview before saving. Scanned PDFs can use optional Tesseract OCR.
- Take timed exams, submit answers, and review attempt history and results.
- Save incorrect exam questions as flashcards.
- Register, sign in, manage a profile, and use email-based account flows.

## Tech Stack

### Backend

- Java 21 and Spring Boot 3.5.3
- Spring Web, Spring Data JPA, Validation, Actuator, and Mail
- PostgreSQL for application data
- Apache PDFBox and Apache POI for PDF and Word document processing
- OpenRouter for AI-assisted exam question import
- Optional Tesseract OCR for scanned PDF pages

### Frontend

- React 18.3.1 and Vite 6
- React Router 7, Axios, Framer Motion, Lucide React, and Sass

### Development and testing

- Maven wrapper for the backend
- npm scripts and Vitest for the frontend
- Spring Boot Test and Selenium dependencies in the backend project

## Project Structure

```text
SmartCard/
├── .github/
│   └── skills/                  # Repository-specific Codex skills
├── smartcard-backend/
│   ├── src/main/java/           # Spring Boot controllers, services, entities, and repositories
│   ├── src/main/resources/      # Application configuration and import samples
│   └── src/test/                # Backend tests
├── smartcard-frontend/
│   ├── public/                  # Static frontend assets
│   └── src/
│       ├── common/              # API clients, hooks, constants, and utilities
│       ├── components/          # Shared UI and layout components
│       └── pages/               # Home, decks, exams, authentication, and profile screens
└── docs/images/                 # README screenshots
```

## Getting Started

### Prerequisites

- Java 21
- Node.js and npm
- PostgreSQL
- Tesseract OCR with Vietnamese and English language data, only if scanned-PDF import is needed
- An OpenRouter API key, for AI-assisted exam import

### 1. Create the database

Create a PostgreSQL database named `smartcard`, or choose another name and set `DB_URL` accordingly. The backend uses Hibernate `ddl-auto=update` to update the schema at startup.

### 2. Configure and run the backend

The backend reads configuration from `smartcard-backend/src/main/resources/application.properties`. Set credentials through environment variables; do not commit secrets.

PowerShell example:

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

The API listens on port `8087` by default. Set `SERVER_PORT` to change it. Other supported configuration includes `OPENROUTER_MODEL`, `MAIL_HOST`, `MAIL_PORT`, `UPLOAD_BASE_PATH`, `TESSERACT_CMD`, and `TESSERACT_LANGUAGE`.

### 3. Configure and run the frontend

In a separate terminal, create `smartcard-frontend/.env.local` if the API is not at its default URL:

```dotenv
VITE_API_URL=http://localhost:8087
```

Then start the Vite development server:

```powershell
cd smartcard-frontend
npm install
npm run dev
```

Open the URL printed by Vite (normally `http://localhost:5173`). The backend CORS configuration currently allows `http://localhost:5173` and `http://localhost:3000`.

### Production frontend build

```powershell
cd smartcard-frontend
npm install
npm run build
npm run preview
```
