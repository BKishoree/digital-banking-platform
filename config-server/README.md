# Config Server

## Overview

The Config Server provides centralized configuration management for all microservices using Spring Cloud Config.

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    CONFIG SERVER                            │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Configuration Sources                  │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │   Git    │  │  Files   │  │Database  │         │   │
│  │  │ Backend  │  │          │  │          │         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              Config Endpoints                        │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────┐         │   │
│  │  │  /{app}  │  │  /{app}/ │  │  /{app}/ │         │   │
│  │  │  /{env}  │  │ {label}  │  │ {profile}│         │   │
│  │  └──────────┘  └──────────┘  └──────────┘         │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

## Features

- **Centralized Configuration**: Single source of truth
- **Version Control**: Git-backed configuration
- **Environment Support**: Dev, Staging, Production
- **Encryption**: Encrypt sensitive values
- **Refresh**: Hot reload without restart

## Tech Stack

- Spring Boot 3.2
- Spring Cloud Config
- Git Backend

## Configuration Structure

```
config-repo/
├── application.yml
├── application-dev.yml
├── application-staging.yml
├── application-production.yml
├── account-service.yml
├── payment-service.yml
├── notification-service.yml
├── fraud-detection-service.yml
└── audit-service.yml
```

## API Endpoints

| Endpoint | Description |
|----------|-------------|
| `/{application}/{profile}` | Get configuration |
| `/{application}/{profile}/{label}` | Get specific version |
| `/encrypt` | Encrypt value |
| `/decrypt` | Decrypt value |

## Running Locally

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run

# Or with Docker
docker-compose up -d config-server
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8888 |
| `SPRING_CLOUD_CONFIG_SERVER_GIT_URI` | Git repository URI | - |
| `SPRING_CLOUD_CONFIG_SERVER_GIT_DEFAULT_LABEL` | Default branch | main |

## Health Check

```bash
curl http://localhost:8888/actuator/health
```
