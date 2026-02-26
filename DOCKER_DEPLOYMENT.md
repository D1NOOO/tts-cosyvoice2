# TTS Project Docker Deployment Guide

## Prerequisites

- Docker installed on your system
- Docker Compose installed (usually comes with Docker)
- Valid TTS API Auth Token from SiliconFlow

## Quick Start

### 1. Configure Environment Variables

Copy the example environment file and update it with your actual values:

```bash
cp .env.example .env
```

**IMPORTANT**: You MUST update the `TTS_API_AUTH_TOKEN` in `.env` file with your actual API token. The application will NOT start without a valid token.

Edit `.env` file:
```bash
TTS_API_AUTH_TOKEN=your_actual_token_here
```

### 2. Build and Start Services

```bash
docker-compose up -d --build
```

This command will:
- Build the backend Docker image
- Build the frontend Docker image
- Start both services in detached mode

**Note**: If the backend service fails to start, check the logs to see if the TTS_API_AUTH_TOKEN is missing or invalid.

### 3. Check Service Status

```bash
docker-compose ps
```

You should see both services running:
- `tts-backend` - Backend service on port 7790
- `tts-frontend` - Frontend service on port 80

### 4. View Logs

```bash
# View all logs
docker-compose logs -f

# View specific service logs
docker-compose logs -f backend
docker-compose logs -f frontend
```

### 5. Access the Application

- **Frontend**: http://localhost or http://192.168.0.110
- **Backend API**: http://localhost:7790 or http://192.168.0.110:7790

## Management Commands

### Stop Services

```bash
docker-compose down
```

### Stop and Remove Volumes

```bash
docker-compose down -v
```

### Rebuild Services

```bash
docker-compose up -d --build
```

### Restart Services

```bash
docker-compose restart
```

### Update and Rebuild Specific Service

```bash
docker-compose up -d --build backend
docker-compose up -d --build frontend
```

## Troubleshooting

### Backend Fails to Start - Missing Auth Token

If the backend service exits immediately with an error about missing TTS API Auth Token:

```bash
docker-compose logs backend
```

You will see an error message like:
```
错误: 未配置 TTS API Auth Token
```

**Solution**:
1. Ensure `.env` file exists in the project root
2. Verify `TTS_API_AUTH_TOKEN` is set with a valid token:
   ```bash
   cat .env
   ```
3. The token should NOT be `your_token_here` or empty
4. Restart the service:
   ```bash
   docker-compose down
   docker-compose up -d
   ```

### Port Already in Use

If you see an error about port 80 or 7790 being in use, you can change the ports in `docker-compose.yml`:

```yaml
ports:
  - "8080:80"  # Change frontend port to 8080
```

### Backend Health Check Failing

If the backend health check is failing, check the backend logs:

```bash
docker-compose logs backend
```

Common issues:
- API token is invalid or expired
- Network connectivity issues with the TTS API
- Missing TTS_API_AUTH_TOKEN in .env file
- Insufficient resources

### Frontend Cannot Connect to Backend

The frontend uses Docker internal networking to connect to the backend. If you're having issues:

1. Check if both services are on the same network:
   ```bash
   docker network ls
   ```

2. Verify the backend is healthy:
   ```bash
   docker-compose ps
   ```

3. Check nginx configuration in `frontend/nginx.conf`

## Production Deployment

For production deployment, consider:

1. **Use a reverse proxy** (nginx, traefik) with SSL/TLS
2. **Set resource limits** in docker-compose.yml
3. **Use environment-specific configurations**
4. **Enable logging drivers** for centralized logging
5. **Set up monitoring** (Prometheus, Grafana)
6. **Use secrets management** for sensitive data

### Example Resource Limits

```yaml
services:
  backend:
    deploy:
      resources:
        limits:
          cpus: '2'
          memory: 2G
        reservations:
          cpus: '1'
          memory: 1G
```

## Architecture

```
┌─────────────────┐
│   Browser       │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   Frontend      │  (nginx:80)
│   (Vue.js)      │
└────────┬────────┘
         │ /api/*
         ▼
┌─────────────────┐
│   Backend       │  (Spring Boot:7790)
│   (Java 17)     │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  TTS API        │  (SiliconFlow)
└─────────────────┘
```

## File Structure

```
.
├── docker-compose.yml          # Main compose file
├── .env.example               # Environment variables template
├── tts-project/
│   ├── frontend/
│   │   ├── Dockerfile         # Frontend Docker image
│   │   ├── nginx.conf         # Nginx configuration
│   │   └── .dockerignore      # Docker ignore file
│   └── backend/
│       ├── Dockerfile         # Backend Docker image
│       └── .dockerignore      # Docker ignore file
```

## Security Notes

- **Never commit** the `.env` file to version control
- **Always use** strong API tokens
- **Consider using** Docker secrets for sensitive data in production
- **Keep images updated** with security patches
- **Use specific version tags** instead of `latest` for base images

## Support

For issues or questions, please check the logs first:

```bash
docker-compose logs -f
```

If the issue persists, check the individual service logs for more details.
