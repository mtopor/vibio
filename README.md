# MusicAI

AI-powered music recommendations with automatic YouTube playlist creation.

## Setup

### 1. Backend Configuration
```bash
cd backend
cp src/main/resources/application-example.yaml src/main/resources/application.yaml
```

Edit `application.yaml` and add your credentials:
- Google OAuth Client ID & Secret
- Groq API Key

### 2. Run Backend
```bash
mvn spring-boot:run
```

### 3. Run Frontend
```bash
cd frontend
npm install
npm run dev
```