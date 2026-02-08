
This file contains notes and observations while working on the current project with the AI/LLM tools.

Action item: check the Claude "skills" concept, which is apparently a set of public html files with prompts that serve as additional context and should improve generated results.
More on the topic. Example describing how to get better frontend design using "skills": https://youtu.be/f2FnYRP5kC4?si=CQ3qJkiQP_6NMAdd&t=348

> V0(Vercel) generates pretty good frontend in terms of design and mocked functionality, however, it failed multiple times to generate Vite/React project without adding redundant NextJs setup ignoring specific instructions in the prompt.

## Original prompt in Sonnet 4.5 chat:

I'm building a music AI recommendation.
APP FUNCTIONALITY:
User Flow:
1. User enters a music prompt (e.g., "upbeat songs for morning workout",
   "chill jazz for studying", "90s hip-hop party mix", "moody dark hip-hop 8 mile ost inspired, undeground, add female MCs")
2. App sends prompt to Groq AI API
3. Groq returns list of song recommendations (song title + artist)
4. App displays recommendations to user
5. User clicks "Login with Spotify" (OAuth 2.0)
6. After auth, user can click "Create Playlist"
7. App searches each song on Spotify API
8. App creates new playlist in user's Spotify account
9. App adds all found songs to the playlist
10. User gets confirmation with link to new playlist

Core Features (MVP):
- Text input for music prompt
- AI-powered song recommendations via Groq
- Spotify OAuth login
- Automatic playlist creation (or after users review by clicking "confirm" button)
- Basic error handling (API failures, song not found, etc.)
- Clean, intuitive UI
- Deployed and live (demo-ready)
  Technical Requirements:
- Backend handles all API calls (Groq + Spotify) for security
- OAuth tokens stored securely (backend only, not exposed to frontend)
- RESTful API design
- Error responses with meaningful messages
- CORS configured for frontend-backend communication

STACK:
- Backend: Java 21 + Spring Boot 4 (REST API)
- Frontend: React + TypeScript + Vite
- APIs: Groq (AI recommendations) + Spotify (playlist creation)
- Deploy: Docker + Railway (backend) + Vercel (frontend)

MY BACKGROUND:
- 10 years full-stack experience
- Java/Spring Boot (2015-2019, rusty but fundamentals solid)
- React/TypeScript (2021-2025, current)
- Built enterprise SaaS products at BlazeMeter/Perforce

MY LEARNING APPROACH:
  I want to LEARN while building, not copy-paste.
1. You explain architecture/structure first
2. You propose the code step-by-step or I type code myself first
3. You review my code
4. You explain theory behind decisions
   GOAL: Working MVP that I can demo in interviews, while deeply
   understanding every component.
   TODAY (Day 1): Spring Boot Backend Setup
   Don't give me code yet. First explain:
1. Project structure (folders, layers, packages)
2. What dependencies do I need and why?
3. Request flow architecture (how will requests flow through the app?)
4. What classes/components are essential for this app?
5. How should I structure the backend to handle:
    - Groq API integration
    - Spotify OAuth flow
    - Spotify API calls
    - Error handling across services
      Then I'll set it up and show you for review.

> Note: the original idea was to create and manage Spotify playlists, had to pivot towards YouTube for now.
> In addition, prompt was added to provide information regarding general software development related concepts(not specific to the application's business logic) in Obsidian friendly format.