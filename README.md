# Authorization Server

A production-ready OAuth2.1 and OpenID Connect Authorization Server built with:

* Spring Boot 4.x
* Spring Security 7.x
* Spring Authorization Server
* PostgreSQL
* Opaque Tokens
* OAuth2 Login
* OpenID Connect (OIDC)

This project provides:

* OAuth2 Authorization Server
* OpenID Connect Provider
* OAuth2 Login support for external applications
* Opaque Access Tokens
* Opaque Refresh Tokens
* Token Introspection
* Token Revocation
* Dynamic OAuth2 Client Management
* PKCE Support
* Role & Permission-based authorization
* Database-backed configuration
* Resource Server integration

---

# Table of Contents

1. Overview
2. Features
3. Supported Grant Types
4. OAuth2 Login Flow
5. Architecture
6. Technology Stack
7. Project Structure
8. OAuth2 Flows
9. API Endpoints
10. Database Schema
11. JWT Token Structure
12. Security Features
13. Installation
14. Configuration
15. Running Locally
16. Docker Deployment
17. Kubernetes Deployment
18. Resource Server Integration
19. OAuth2 Client Configuration
20. OpenID Connect
21. Token Introspection
22. Token Revocation
23. PKCE Flow
24. Best Practices
25. Troubleshooting
26. Future Improvements
27. References
28. License

---

# Overview

This Authorization Server allows:

* User authentication
* OAuth2 Authorization
* OpenID Connect authentication
* Third-party application authentication
* API authorization
* Opaque token issuance
* Secure access to protected resources

Applications can authenticate users using OAuth2 Login and OpenID Connect.

---

# Features

## Core Features

* OAuth2 Authorization Server
* OpenID Connect Provider
* OAuth2 Login
* Opaque Access Tokens
* Refresh Tokens
* Token Revocation
* Token Introspection
* PKCE Support
* RBAC (Role-Based Access Control)
* User Authentication
* Client Authentication
* Database-backed OAuth2 Clients
* Multi-client support
* External Application Login
* Secure Token Validation

---

# Supported Grant Types

| Grant Type                 | Supported |
|----------------------------|-----------|
| Authorization Code         | ✅         |
| Authorization Code + PKCE  | ✅         |
| Client Credentials         | ✅         |
| Refresh Token              | ✅         |
| Device Authorization Grant | ✅         |
| Token Exchange             | ✅         |
| OAuth2 Login               | ✅         |
| OpenID Connect             | ✅         |

---

# OAuth2 Login Flow

This server allows external applications to authenticate users.

Supported applications:

* Web Applications
* Single Page Applications (SPA)
* Mobile Applications
* Desktop Applications
* Backend Services
* Microservices

Authentication flow:

1. User accesses external application
2. Application redirects user to Authorization Server
3. User authenticates
4. User grants consent
5. Authorization Server issues authorization code
6. Application exchanges code for tokens
7. Application receives:

    * Access Token
    * Refresh Token
    * ID Token (OIDC)

---

# Architecture

```text
+--------------------+
| Client Application |
+---------+----------+
          |
          | OAuth2 / OIDC
          |
+---------v----------+
| Authorization      |
| Server             |
+---------+----------+
          |
          |
+---------v----------+
| Resource Server(s) |
+--------------------+
```

---

# Technology Stack

| Technology                  | Version   |
|-----------------------------|-----------|
| Java                        | 25        |
| Spring Boot                 | 4.0.6     |
| Spring Security             | 7.x       |
| Spring Authorization Server | Latest    |
| PostgreSQL                  | 18        |
| Docker                      | Supported |
| Kubernetes                  | Supported |

---

# Project Structure

```text
src/main/java
 ├── config
 │    ├── AuthorizationServerConfig
 │    ├── SecurityConfig
 │    ├── JwtConfig
 │    └── OpenApiConfig
 │
 ├── controller
 │    ├── AuthController
 │    ├── UserController
 │    └── ClientController
 │
 ├── service
 │    ├── UserService
 │    ├── OAuth2ClientService
 │    └── TokenService
 │
 ├── repository
 │    ├── UserRepository
 │    ├── RoleRepository
 │    └── PermissionRepository
 │
 ├── entity
 │    ├── User
 │    ├── Role
 │    ├── Permission
 │    └── OAuth2Client
 │
 └── security
      ├── JwtCustomizer
      ├── OAuth2LoginHandler
      └── AuthenticationProvider
```

---

# OAuth2 Flows

# Authorization Code Flow

## Step 1 — Authorization Request

```http
GET /oauth2/authorize?
response_type=code&
client_id=client-app&
scope=openid profile read&
redirect_uri=http://localhost:3000/callback
```

## Step 2 — User Authentication

The user logs in using:

* Username/Password
* OAuth2 Login
* OpenID Connect

## Step 3 — Authorization Code

The Authorization Server redirects:

```text
http://localhost:8080/callback?code=AUTHORIZATION_CODE
```

## Step 4 — Exchange Code for Token

```bash
curl --location 'http://localhost:8080/oauth2/token' \
--header 'Authorization: Basic Y2xpZW50LWFwcDpzZWNyZXQ=' \
--header 'Content-Type: application/x-www-form-urlencoded' \
--data-urlencode 'grant_type=authorization_code' \
--data-urlencode 'code=AUTHORIZATION_CODE' \
--data-urlencode 'redirect_uri=http://localhost:3000/callback'
```

---

# Client Credentials Flow

Used for:

* Machine-to-machine communication
* Backend services
* Microservices

```bash
curl -X POST "<url>/oauth2/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=client_credentials&scope=read write" \
  -d "client_id=demo-client" \
  -d "client_secret=demo-secret"
```

---

# Refresh Token Flow

```bash
curl --location '<url>/oauth2/token' \
--header 'Authorization: Basic Y2xpZW50LWFwcDpzZWNyZXQ=' \
--header 'Content-Type: application/x-www-form-urlencoded' \
--data-urlencode 'grant_type=refresh_token' \
--data-urlencode 'refresh_token=REFRESH_TOKEN'
```

---

# PKCE Flow

Recommended for:

* Mobile applications
* SPA applications
* Public clients

## Generate Code Challenge

```text
code_verifier -> SHA256 -> code_challenge
```

## Authorization Request

```http
GET /oauth2/authorize?
response_type=code&
client_id=spa-client&
code_challenge=CODE_CHALLENGE&
code_challenge_method=S256
```

---

# OpenID Connect (OIDC)

Supported OIDC features:

* ID Tokens
* UserInfo Endpoint
* Discovery Endpoint
* JWK Set Endpoint
* Standard Claims

## Discovery Endpoint

```text
GET /.well-known/openid-configuration
```

---

# Supported Endpoints

| Endpoint                  | Description              |
|---------------------------|--------------------------|
| `/oauth2/authorize`       | Authorization Endpoint   |
| `/oauth2/token`           | Token Endpoint           |
| `/auth/oauth2/introspect` | Token Introspection      |
| `/oauth2/revoke`          | Token Revocation         |
| `/auth/user-info`         | User Info Endpoint       |
| `/auth/login`             | Login Endpoint           |
| `/auth/logout`            | Logout Endpoint          |
| `/auth/reset-password`    | Reset Password Endpoint  |
| `/auth/forgot-password`   | Forgot Password Endpoint |

---

```bash
#1.0 Login

###
POST http://localhost:${PORT:8080}/auth/login
Content-Type: application/json

{
  "username": "",
  "password": ""
}

#2.0 Logout
###
POST http://localhost:${PORT:8080}/auth/logout?
    accessToken=<accessToken>
Content-Type: application/json
    
#3.0 Token Introspection
###
POST http://localhost:${PORT:8080}/auth/oauth2/introspect?
    token=<accessToken>
Content-Type: application/json
Authorization: Bearer <accessToken [same as above, or Client-accessToken]>

#4.0 Forgot Password
###
POST http://localhost:${PORT:8080}/auth/forgot-password
Content-Type: application/json

{
  "email": ""
}

#5.0 Reset Password
###
POST http://localhost:${PORT:8080}/auth/reset-password
Content-Type: application/json

{
  "token": "",
  "newPassword": ""
}

#6.0 Get user-info
###
GET http://localhost:${PORT:8080}/auth/user-info
Content-Type: application/json
Authorization: Bearer <accessToken>

```

# Database Configuration & Schema

## Uuid7 function

```sql
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE OR REPLACE FUNCTION public.uuid7(
)
    RETURNS uuid
    LANGUAGE 'plpgsql'
    COST 100
    VOLATILE PARALLEL UNSAFE
AS $BODY$
DECLARE
ts_millis BIGINT;
    ts_bytes BYTEA;
    rand_bytes BYTEA;
    result BYTEA;
BEGIN

    ts_millis := floor(extract(epoch FROM clock_timestamp()) * 1000);


    ts_bytes := decode(lpad(to_hex(ts_millis), 12, '0'), 'hex');

    rand_bytes := gen_random_bytes(10);


    result := ts_bytes || rand_bytes;


    result := set_byte(result, 6, (get_byte(result, 6) & 15) | 112);


    result := set_byte(result, 8, (get_byte(result, 8) & 63) | 128);

RETURN encode(result, 'hex')::uuid;
END;
$BODY$;

-- Test uuid7 Generation
SELECT uuid7();

```

---

# Security Features

* BCrypt Password Encoding
* HTTPS Support
* PKCE Support
* OAuth2 Token Revocation
* OAuth2 Token Introspection
* RBAC Authorization
* Role & Permission Management
* Access Token Validation

---

# Installation

## Requirements

* Java 21+
* Maven 4.0+
* PostgreSQL 18+

---

# Clone Repository

```bash
git clone http://102.223.8.140:9000/boiler-plate-starters/spring-boot-4/starter-application.git
```

---

# Configuration

## application.yml

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/authdb
    username: postgres
    password: password

  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

  security:
    oauth2:
      authorizationserver:
        issuer: http://localhost:8080
```

---

# Running Locally

```bash
./mvnw spring-boot:run
```

Application URL:

```text
http://localhost:8080
```

---

# Docker Deployment

## Build Docker Image

```bash
docker build -t auth-server .
```

## Run Docker Container

```bash
docker run -p 8080:8080 auth-server
```

---

# Docker Compose

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:18
    environment:
      POSTGRES_DB: authdb
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: password

  auth-server:
    build: .
    ports:
      - "8080:8080"
    depends_on:
      - postgres
```

---

# Kubernetes Deployment

## Deployment Example

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: auth-server
spec:
  replicas: 2
  selector:
    matchLabels:
      app: auth-server
  template:
    metadata:
      labels:
        app: auth-server
    spec:
      containers:
        - name: auth-server
          image: auth-server:latest
          ports:
            - containerPort: 8080
```

---

# OAuth2 Client Configuration

## Spring Boot Client Example

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          auth-server:
            client-id: client-app
            client-secret: secret
            scope:
              - openid
              - profile
            authorization-grant-type: authorization_code
            redirect-uri: "{baseUrl}/login/oauth2/code/{registrationId}"

        provider:
          auth-server:
            issuer-uri: http://localhost:8080
```

---

# Resource Server Integration

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8080
```

---

# Token Introspection

```bash
curl --location 'http://localhost:8080/auth/oauth2/introspect' \
--header 'Authorization: Bearer Y2xpZW50LWFwcDpzZWNyZXQ=' \
--header 'Content-Type: application/x-www-form-urlencoded' \
--data-urlencode 'token=ACCESS_TOKEN'
```

---

# Token Revocation

```bash
curl --location 'http://localhost:8080/oauth2/revoke' \
--header 'Authorization: Bearer Y2xpZW50LWFwcDpzZWNyZXQ=' \
--header 'Content-Type: application/x-www-form-urlencoded' \
--data-urlencode 'token=ACCESS_TOKEN'
```

---

# Best Practices

## Recommended Production Setup

* PostgreSQL
* Redis Token Cache
* HTTPS Only
* Reverse Proxy (NGINX)
* Horizontal Scaling
* Audit Logging
* Centralized Logging
* Rate Limiting
* Monitoring & Metrics

---

# Troubleshooting

## LazyInitializationException

Wrap startup initializers inside transactions:

```java
@Transactional
public void run(String... args) {

}
```

---

## Invalid Redirect URI

Ensure:

* Redirect URI matches registered client
* URI is exact
* HTTPS is used in production

---

## Invalid Client

Verify:

* client_id
* client_secret
* authorization grant types
* scopes

---

# Future Improvements

* Multi-tenancy
* MFA / 2FA
* WebAuthn / Passkeys
* Social Login Providers
* AMQ-Notifications (mGov and e-GA Mail server)
* Caching (Caffeine or Redis)
* Admin Dashboard
* Distributed Session Management

---

# References

* [https://spring.io/projects/spring-boot](https://spring.io/projects/spring-boot)
* [https://spring.io/projects/spring-security](https://spring.io/projects/spring-security)
* [https://spring.io/projects/spring-authorization-server](https://spring.io/projects/spring-authorization-server)
* [https://oauth.net/2.1/](https://oauth.net/2.1/)
* [https://openid.net/specs/openid-connect-core-1_0.html](https://openid.net/specs/openid-connect-core-1_0.html)

---

# License

OrbitPay License
