# Docker notes

## Key words
- Image: A packaged copy of an app or database, like a recipe, that docker can start
- Container: a running copy made from an image
- Volume: a storage box that keeps data after the container stops
- Port mapping: connects a port on my laptop to a port inside the container
- docker-compose.yml: a file that describes which containers to run and how, so one command starts them. Right now it runs the database, and later it will run the backend too.
- Environment variable(DB_Password) : a setting passed from outside, like the database password, so secrets stay out of the code.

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

## Problems I hit and how I fixed them
- "service db is not running": the container had stopped. I started it again with docker compose up -d and checked it with docker compose ps.
- .env was not ignored by Git: I added .env to .gitignore and confirmed it with git check-ignore -v .env.

## What I learned
- A compose file keeps the database setup in the repo.
- Secrets go in environment variables or .env files, never in committed code.
- A container can stop, but the data stays safe in the volume.

