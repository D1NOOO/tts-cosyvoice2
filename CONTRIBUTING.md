# Contributing

Thanks for your interest in contributing! This document explains how to get set up and what we expect from contributions.

## Development Setup

### Prerequisites

- Java 17+, Maven 3.6+
- Node.js 18+, npm 6+
- A SiliconFlow API token (for end-to-end testing)

### Getting Started

```bash
git clone https://github.com/D1NOOO/tts-cosyvoice2.git
cd tts-cosyvoice2
cp .env.example .env   # then set TTS_API_AUTH_TOKEN

# Backend
cd tts-project/backend
mvn spring-boot:run

# Frontend (separate terminal)
cd tts-project/frontend
npm install
npm run dev
```

## Running Tests

```bash
cd tts-project/backend
mvn test
```

All tests must pass before a pull request can be merged. New features should come with tests — see `src/test/java` for examples.

## Pull Request Process

1. Fork the repository and create a feature branch from `main`:
   `git checkout -b feature/my-feature`
2. Make your changes. Keep commits focused; write commit messages in the imperative mood ("Add X", not "Added X").
3. Ensure `mvn test` passes and the frontend builds (`npm run build`).
4. Open a pull request describing **what** changed and **why**.

## Code Style

- **Java**: standard Spring Boot conventions, 4-space indent. Public classes and non-trivial methods get Javadoc. Prefer constructor injection over field injection.
- **Vue/JS**: 2-space indent, follow the existing component structure.
- **Logs and comments** in new code should be written in English so the project stays accessible to all contributors.

## Reporting Bugs

Open a [GitHub issue](https://github.com/D1NOOO/tts-cosyvoice2/issues) with:

- What you did, what you expected, and what actually happened
- Relevant logs (with any API tokens redacted!)
- Your environment (OS, Java version, deployment mode)

## Security Issues

Please do **not** open public issues for security vulnerabilities — see [SECURITY.md](SECURITY.md).
