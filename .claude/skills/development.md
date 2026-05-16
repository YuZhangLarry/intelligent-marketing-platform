---
name: development
description: Development workflow for the intelligent marketing platform. Start dev servers, build, debug, and manage the full-stack project (Spring Boot backend + Vue 3 frontend).
---

# Development Workflow

This project is a full-stack application: **Spring Boot 3.4** (Maven) backend + **Vue 3 / TypeScript / Vite** frontend.

## Project Structure

```
src/
  main/          # Spring Boot backend (Java)
  test/          # Backend tests
  ai-market-front/  # Vue 3 frontend (Vite + TypeScript)
```

## Common Commands

### Backend (Spring Boot + Maven)

```bash
# Build
mvn clean compile -DskipTests

# Run tests
mvn test

# Package
mvn clean package -DskipTests

# Run Spring Boot app
mvn spring-boot:run

# Run with specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Frontend (Vue 3 + Vite)

```bash
cd src/ai-market-front

# Install dependencies
npm install

# Start dev server (with hot reload)
npm run dev

# Production build
npm run build

# Preview production build
npm run preview

# Type check
npx vue-tsc --noEmit
```

### Full-Stack Development

For active development, run both:
1. Backend: `mvn spring-boot:run` (from project root)
2. Frontend: `npm run dev` (from `src/ai-market-front/`)

The Vite dev server proxies API requests to the Spring Boot backend.

## Key Technology Stack

- **Backend**: Spring Boot 3.4.11, Spring AI, Maven
- **Frontend**: Vue 3, TypeScript, Vite 6, Pinia (state), Vue Router 4, Axios, ECharts 6
- **Auth**: Pinia persisted state for auth tokens
- **Permission**: Custom permission directive (`v-permission`)

## Code Conventions

- Frontend uses Composition API (`<script setup lang="ts">`)
- Shared code lives in `src/ai-market-front/src/shared/`
- Admin and User are separate route modules
- API calls centralized in `src/shared/api/index.ts`
