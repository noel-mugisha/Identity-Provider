# Enterprise Spring Boot Authentication Service

[![tests](https://img.shields.io/github/actions/workflow/status/noel-mugisha/Identity-Provider/ci.yaml?branch=main&label=tests&logo=github&style=flat-square)](https://github.com/noel-mugisha/Identity-Provider/actions)
[![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=java)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.8-6DB33F?style=flat-square&logo=spring-boot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Flyway](https://img.shields.io/badge/Flyway-10.x-A41E11?style=flat-square&logo=flyway&logoColor=white)](https://flywaydb.org/)
[![OpenAPI](https://img.shields.io/badge/OpenAPI-3-6BA539?style=flat-square&logo=openapi-initiative&logoColor=white)](https://swagger.io/specification/)
[![Google OAuth2](https://img.shields.io/badge/Google%20OAuth2-4285F4?style=flat-square&logo=google&logoColor=white)](https://developers.google.com/identity/protocols/oauth2)
[![MFA](https://img.shields.io/badge/MFA-TOTP%20%E2%80%A2%20RFC%206238-EC1C24?style=flat-square&logo=authy&logoColor=white)](https://datatracker.ietf.org/doc/html/rfc6238)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=flat-square&logo=docker&logoColor=white)](https://www.docker.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square)](LICENSE)

A production-ready authentication and user management service built with Spring Boot. It handles registration, login, social sign-in, multi-factor authentication and password recovery, so your web apps get secure, scalable auth without rebuilding it each time.

[Features](#features) · [Getting Started](#getting-started) · [API Overview](#api-overview) · [Security](#security) · [Contributing](#contributing)

## Features

- **JWT authentication:** 15-minute access tokens and rotating refresh tokens stored in HttpOnly cookies
- **Google sign-in:** OAuth2 social login that can link to existing accounts
- **Multi-factor authentication:** TOTP (RFC 6238) with QR enrollment and 10 single-use recovery codes
- **Email workflows:** OTP-verified registration and password reset
- **Role-based access control:** method-level security with `@PreAuthorize`
- **Rate limiting:** 10 requests per minute per IP on auth endpoints
- **Developer friendly:** Flyway migrations, Swagger UI, and a one-command Docker Compose setup

## Tech Stack

| Layer | Tools |
| :-- | :-- |
| **Core** | Java 21 · Spring Boot 3.5 · Spring Security · OAuth2 Client |
| **Data** | PostgreSQL 16 · Flyway |
| **Auth** | JJWT · TOTP (dev.samstevens.totp) · Bucket4j |
| **Tooling** | MapStruct · Lombok · springdoc-openapi |
| **Infrastructure** | Docker · Docker Compose · Testcontainers |

## Getting Started

You only need [Docker](https://docs.docker.com/get-docker/). No local Java or PostgreSQL is required.

```bash
git clone https://github.com/noel-mugisha/Identity-Provider.git
cd Identity-Provider
cp .env.example .env
docker compose up --build
```

Edit `.env` before starting to set your database and mail credentials, a base64-encoded 256-bit `JWT_SECRET_KEY`, your `FRONTEND_URL`, and your Google client ID and secret. Docker Compose provisions PostgreSQL for you and runs the Flyway migrations on startup.

The API runs at `http://localhost:8080`, with interactive docs at [Swagger UI](http://localhost:8080/swagger-ui.html).

To enable Google login, create OAuth 2.0 credentials in the [Google Cloud Console](https://console.cloud.google.com/), set the redirect URI to `{your-frontend-url}/login/oauth2/code/google`, and add the client ID and secret to `.env`.

## API Overview

| Endpoint | Purpose |
| :-- | :-- |
| `POST /api/v1/auth/send-otp`, `verify-otp`, `register` | Email OTP registration |
| `POST /api/v1/auth/login` | Log in, or receive an MFA challenge |
| `POST /api/v1/auth/mfa/verify` | Finish login with a TOTP or recovery code |
| `POST /api/v1/auth/refresh`, `logout` | Rotate or revoke the refresh token |
| `POST /api/v1/auth/forgot-password`, `reset-password` | Password recovery |
| `GET /oauth2/authorization/google` | Start Google login |
| `POST /api/v1/mfa/setup`, `enable`, `disable` | Manage MFA (signed-in users) |
| `GET /api/v1/users/me` | Current user profile |
| `GET /api/v1/users` | List users (admin only) |

The full reference is in Swagger UI and at `/v3/api-docs`.

## Security

- **Short-lived access tokens:** refresh tokens are opaque, stored as SHA-256 hashes, and rotated on every use
- **Safe cookies:** refresh tokens use `HttpOnly` and `Secure` cookies
- **MFA challenge tokens:** a 5-minute token that works only at `/auth/mfa/verify`
- **OAuth2 protection:** state parameter, PKCE and validated redirects
- **CORS:** restricted to your configured `FRONTEND_URL`
- **Admin seeder:** an optional default admin account is created on startup. Change its password or disable seeding in `application.yaml` before deploying

## Development & Testing

Contributors need Java 21, Maven 3.9+ and Docker, since the integration tests run against a real PostgreSQL container with Testcontainers.

```bash
./mvnw test        # Windows: mvnw.cmd test
```

## Contributing

Contributions are welcome. Fork the repo, create a feature branch from `main`, make sure `./mvnw test` passes, and open a focused pull request. Please use [conventional commit](https://www.conventionalcommits.org/) messages (`feat:`, `fix:`, `docs:`) and keep security-related changes small and well described.

## License

Released under the [MIT License](LICENSE).
 