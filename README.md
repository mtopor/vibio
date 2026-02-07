# MusicAI
> AI-powered music recommendations with automatic YouTube playlist creation.

> **⚠️ Work in Progress - MVP**

Portfolio project demonstrating full-stack development with AI integration and OAuth 2.0.
The goal of the project is not only to build a working MVP but also to analyze the current state of the AI assistance and find out if the value/tech debt ratio improved. Iteratively improve code quality so it can serve as a personal template.

Note: the original idea was to create and manage Spotify playlists, however, as of now Jan-Feb 2026 it is not possible to create a new application in Spotify Developer Dashboard. Moreover, Spotify has similar feature now in beta mode.
That said, the Spotify integration could be still worth exploring later, as most likely Spotify will still give recommendations based on its marketing even with specific prompt.

## 🎯 Project Status

- ✅ **Core Features**: Working end-to-end (recommendations → OAuth → playlist creation)
- ⚠️ **Google OAuth**: Testing mode (requires approved test users)
- 🚧 **Tests**: In progress
- 🚧 **Deployment**: Planned (Railway + Vercel)

## 🚀 Features

- AI song recommendations via Groq API (Llama 3.3 70B)
- Automatic YouTube playlist creation
- Google OAuth 2.0 authentication with YouTube scopes
- Error handling for common issues (missing channel, quota limits)
- Clean React UI with TypeScript

## 🛠️ Tech Stack

**Backend:** Java 21, Spring Boot 4, Spring Security OAuth2, WebClient, YouTube Data API v3  
**Frontend:** React 18, TypeScript, Vite, Tailwind CSS, Radix UI  
**APIs:** Groq AI, YouTube Data API v3

## 📋 Prerequisites

- Java 21
- Node.js 18+
- Google Cloud Console project with YouTube Data API enabled
- Groq API key
- **YouTube channel** (required for playlist creation)

## 🔧 Setup

### 1. Backend Configuration
```bash
cd backend
cp src/main/resources/application-example.yaml src/main/resources/application.yaml
```

Create and edit `application.yaml` using `application-example.yaml` and add your credentials:
- Google OAuth Client ID & Secret (from https://console.cloud.google.com)
- Groq API Key (from https://console.groq.com)

### 2. Run Backend
```bash
mvn spring-boot:run
```

Backend runs on `http://localhost:8080`

### 3. Run Frontend
```bash
cd frontend
npm install
npm run dev
```

Frontend runs on `http://localhost:5173`

## 🔑 Getting API Keys

### Google OAuth Setup (Testing Mode)

1. Go to https://console.cloud.google.com
2. Create/select project
3. Enable **YouTube Data API v3**
4. Create **OAuth 2.0 Client ID** credentials
5. Add redirect URI: `http://localhost:8080/login/oauth2/code/google`
6. Add required scopes:
    - `https://www.googleapis.com/auth/youtube`
    - `https://www.googleapis.com/auth/youtube.force-ssl`
    - `https://www.googleapis.com/auth/userinfo.profile`
    - `https://www.googleapis.com/auth/userinfo.email`
7. Add yourself as **test user** in OAuth consent screen
8. **Important:** Create a YouTube channel before testing playlist creation

### Groq API Key

1. Sign up at https://console.groq.com
2. Generate API key

## 📝 Usage

1. Enter a music prompt (e.g., "upbeat workout songs", "chill jazz for studying")
2. Get AI-generated song recommendations
3. Click "Login with Google" (must be approved test user)
4. Click "Create YouTube Playlist" and name it
5. View your new playlist on YouTube

## ⚠️ Known Limitations

- **OAuth Testing Mode**: Only approved test users can login (not yet verified by Google)
- **YouTube Channel Required**: Error shown if user doesn't have a channel
- **API Quotas**: Limited by YouTube API daily quota (10,000 units)
- **Tests**: Test suite in progress
- **Not Deployed**: Currently local development only

## 🔐 Security

- API keys managed via `.gitignore` (never committed)
- OAuth tokens stored in session only (not persisted)
- Template configuration provided (`application-example.yaml`)

## 🚧 Roadmap

- [ ] Add comprehensive test suite (JUnit, Mockito, React Testing Library)
- [ ] Deploy backend to Railway/Render
- [ ] Deploy frontend to Vercel
- [ ] Submit for Google OAuth verification (public access)
- [ ] Add playlist editing/deletion features
- [ ] Improve song search accuracy with fuzzy matching
- [ ] Add user playlist history

## 👤 Author

Maksym Topor - [LinkedIn](https://linkedin.com/in/maksymtopor)

Portfolio project showcasing:
- Full-stack development (Spring Boot + React + TypeScript)
- Third-party API integration (AI + YouTube)
- OAuth 2.0 authentication flow
- Clean architecture with proper error handling
- Modern frontend with component libraries