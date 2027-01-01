# AI Interview Coach
![CI](https://github.com/kittyscode/ai-interview-coach/actions/workflows/ci.yml/badge.svg)

Practise Java interview questions and get an AI score with feedback.

![AI Interview Coach screenshot](docs/Screenshot.png)

## Features
- Generates interview questions by topic
- Scores your answer and suggests a better one
- Uses similar past attempts when giving feedback (RAG)
- Saves every attempt so you can track progress

## Tech
- Backend: Java, Spring Boot 4, Spring Data JPA, Gemini API
- Database: PostgreSQL with pgvector
- Frontend: React (Vite)
- Tools: Docker Compose, GitHub Actions

## Run locally
1. Create a `.env` file in the project root with your own values:
   ```
   GEMINI_API_KEY=your_key_here
   DB_PASSWORD=your_password_here
   ```
2. Start the database: `docker compose up -d db`
3. Wait a few seconds, then enable pgvector (needed once):
   ```
   docker compose exec db psql -U postgres -d interview_coach -c "CREATE EXTENSION IF NOT EXISTS vector;"
   ```
4. Start the backend: `docker compose up -d --build` (port 8081)
5. Start the frontend: in `/frontend`, run `npm install` and `npm run dev`

## API
- `GET /question?topic=Spring Boot`
- `POST /evaluate`
- `GET /history`

## RAG: feedback that considers past attempts

When you submit an answer, the app:

1. Creates a 768-number embedding of the question and answer (`gemini-embedding-001`)
2. Finds up to 3 similar past attempts with pgvector (cosine distance, `<=>`)
3. Adds them to the Gemini prompt
4. Saves the new attempt with its embedding

```mermaid
flowchart LR
    A[Answer] --> B[Embedding]
    B --> C[pgvector search]
    C --> D[Gemini prompt]
    D --> E[Feedback]
    E --> F[(Save attempt)]
```

If embedding or retrieval fails, the answer is still evaluated and saved.

**Limitation:** there is no similarity threshold yet, so less related attempts can also be included.