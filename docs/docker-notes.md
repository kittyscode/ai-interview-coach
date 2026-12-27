**# Docker notes

## Key words
- Image: a packaged copy of an app or database, like a recipe, that Docker can start
- Container: a running copy made from an image
- Volume: a storage box that keeps data after the container stops
- Port mapping: connects a port on my laptop to a port inside the container
- docker-compose.yml: a file that describes which containers to run and how, so one command starts them. In my project it runs the database and the backend.
- Environment variable (DB_PASSWORD): a setting passed from outside, like the database password, so secrets stay out of the code.

## DOCKER-1: Setup
- What I ran: docker --version, docker run hello-world
- What happened: the Docker client contacted the daemon, the daemon pulled the hello-world image from Docker Hub, created a container from it, and the container printed a message to my terminal.

## DOCKER-2: PostgreSQL with pgvector
- Why pgvector: it is an extension for PostgreSQL that stores embeddings (lists of numbers) and searches by similarity. My RAG feature needs it.
- Why a compose file instead of one long docker run command: the setup is saved in a file in the repo, so anyone can start it with one command and it is easy to reuse and extend.
- Why port 5433 on my laptop and 5432 inside: my local PostgreSQL already uses 5432, so I mapped the container's 5432 to 5433.
- Where the password comes from and why .env is not committed: it comes from the .env file. The file is ignored by Git because the repo is public and secrets must not be pushed.
- Commands I ran:
  - docker compose up -d
  - docker compose ps
  - docker compose exec db psql -U postgres -d interview_coach -c "CREATE EXTENSION vector;"
  - docker compose down (stops it, data stays in the volume)

## DOCKER-3: Backend Dockerfile
- What a Dockerfile is: a recipe file that tells Docker how to package my backend into an image.
- Why two stages: the first stage has the JDK and Maven and builds the jar. The second stage has only the JRE and runs the jar. So the final image is small and does not carry Maven or source code.
- Why I copy pom.xml before src: Docker saves each step. If only my code changes, it reuses the downloaded dependencies and builds faster.
- Command I ran: docker build -t interview-coach-backend .

## DOCKER-4: Run backend and database together
- Why the backend uses db:5432 and not localhost:5433: inside a container, localhost means the container itself. db is the service name of the database, and 5432 is its port inside the Docker network. Port 5433 is only for my laptop.
- Why I added a healthcheck and depends_on: the backend crashes if it starts before the database is ready. The healthcheck tells Docker when the database is ready, and the backend waits for it.
- Why DB_PASSWORD and GEMINI_API_KEY come from .env: secrets must not be written in code, because the repo is public. Compose reads them from my local .env file.
- Why .env.example is committed but .env is not: .env.example has only fake values and shows which settings are needed. .env has my real secrets, so Git ignores it.
- Command I ran: docker compose up -d --build

## DOCKER-6: CI with pgvector
- What I changed and why: I changed the CI database image from postgres:17 to pgvector/pgvector:pg17, so CI uses the same database as my compose file. The RAG feature needs pgvector.

## Problems I hit and how I fixed them
- "service db is not running": the container had stopped. I started it again with docker compose up -d and checked it with docker compose ps.
- .env was not ignored by Git: I added .env to .gitignore and confirmed it with git check-ignore -v .env.
- docker build said "requires 1 argument": I forgot the dot at the end. The dot means use the current folder. I also had to run it from the backend folder, where the Dockerfile is.
- "no such service: backend": I had not saved my changes to docker-compose.yml, and git status showed a clean tree. I added the backend service, saved, and ran it again.
- My Gemini key was empty in IntelliJ: I moved the project out of OneDrive, and IntelliJ's .idea folder did not move with it, so the run settings were lost. I made a new key and put it in .env.

## What I learned
- A compose file keeps the database setup in the repo.
- Secrets go in environment variables or .env files, never in committed code.
- A container can stop, but the data stays safe in the volume.
- Inside a container, localhost means the container itself. Services talk to each other by service name.
- Only .env.example with fake values is committed. The real .env stays on my laptop.