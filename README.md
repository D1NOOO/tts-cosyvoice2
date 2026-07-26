# TTS Project

[![GitHub stars](https://img.shields.io/github/stars/D1NOOO/tts-cosyvoice2.svg?style=social&label=Stars)](https://github.com/D1NOOO/tts-cosyvoice2/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/D1NOOO/tts-cosyvoice2.svg?style=social&label=Forks)](https://github.com/D1NOOO/tts-cosyvoice2/network/members)
[![GitHub issues](https://img.shields.io/github/issues/D1NOOO/tts-cosyvoice2.svg)](https://github.com/D1NOOO/tts-cosyvoice2/issues)
[![GitHub license](https://img.shields.io/badge/license-MIT-blue.svg)](https://github.com/D1NOOO/tts-cosyvoice2/blob/main/LICENSE)

A production-ready, open-source Text-to-Speech (TTS) application with Vue.js frontend and Spring Boot backend, integrating with SiliconFlow's state-of-the-art TTS API.

**中文版本：** [README.zh.md](README.zh.md)

## 🚀 Features

- **🎙️ High-Quality Speech Synthesis**: Convert text to natural-sounding speech using advanced TTS models
- **🎵 Multiple Audio Formats**: Support for MP3, WAV, OPUS, and PCM audio formats
- **🔊 Customizable Voice Parameters**: Adjust speed, gain, sample rate, and other voice characteristics
- **📤 Voice Upload & Management**: Upload custom voice samples for personalized TTS experiences
- **🎨 Modern UI**: Clean and intuitive web interface built with Vue.js 3 and Vite
- **🐳 Docker Support**: Easy deployment with Docker and Docker Compose
- **📊 Comprehensive Monitoring**: Prometheus + Grafana integration for real-time metrics and analytics
- **🚀 Production Ready**: Health checks, logging, error handling, and security features
- **🔒 OpenAI Compatible API**: Standard API endpoint compatible with OpenAI TTS format
- **☁️ Azure Speech Compatible API**: Drop-in replacement for the Azure Speech REST API (SSML synthesis, voices list, token issuance)
- **⚡ Real-time Performance**: Optimized for speed and low latency

## 📋 Roadmap

Check out our [detailed roadmap](ROADMAP.md) for future development plans.
**中文版本：** [ROADMAP.zh.md](ROADMAP.zh.md)

**Current Status**: Phase 1 (Basic Features & Stability) - Completed

**Key Milestones**:
- [x] Core TTS functionality
- [x] Voice management (upload/delete/list)
- [x] Docker deployment
- [x] Prometheus + Grafana integration
- [ ] Advanced features (Phase 2 - Q1 2024)

## 🏗️ Architecture

```
┌─────────────────┐
│   Browser       │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   Frontend      │  (Vue.js 3 + Vite)
│   nginx:80      │
└────────┬────────┘
         │ /api/*
         ▼
┌─────────────────┐
│   Backend       │  (Spring Boot + Java 17)
│   :7790         │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  TTS API        │  (SiliconFlow)
└─────────────────┘
```

## 📋 Prerequisites

### For Local Development
- Java 17 or higher
- Maven 3.6+
- Node.js 18+
- npm 6+

### For Docker Deployment
- Docker 20.10+
- Docker Compose 1.29+

### API Token
- Valid TTS API Auth Token from [SiliconFlow](https://siliconflow.cn/)

## 🚀 Quick Start

### Option 1: Using Startup Scripts (Recommended)

#### Local Development (Windows)
```powershell
.\start-local.ps1
```

#### Local Development (Linux/Mac)
```bash
chmod +x start-local.sh
./start-local.sh
```

#### Docker Deployment (Windows)
```powershell
.\start-docker.ps1
```

#### Docker Deployment (Linux/Mac)
```bash
chmod +x start-docker.sh
./start-docker.sh
```

### Option 2: Manual Setup

#### Set up environment variables
```bash
cp .env.example .env
# Edit .env and set your TTS_API_AUTH_TOKEN
```

#### Docker Deployment
```bash
docker-compose up -d --build
```

#### Local Development
```bash
# Terminal 1 - Backend
cd tts-project/backend
export TTS_API_AUTH_TOKEN='your_token_here'
mvn spring-boot:run

# Terminal 2 - Frontend
cd tts-project/frontend
npm install
npm run dev
```

## 🌐 Access the Application

- **Frontend (Docker):** http://localhost
- **Frontend (Local):** http://localhost:3000
- **Backend API:** http://localhost:7790
- **Health Check:** http://localhost:7790/api/tts/health
- **Metrics:** http://localhost:7790/api/actuator/health

## 📖 Documentation

- [Local Run Guide](LOCAL_RUN.md) - Detailed instructions for local development
- [Docker Deployment Guide](DOCKER_DEPLOYMENT.md) - Docker deployment instructions and best practices
- [API Documentation](API_DOCUMENTATION.md) - API endpoints and usage examples

## 🛠️ Technology Stack

### Backend
- **Framework:** Spring Boot 3.3.0
- **Language:** Java 17
- **HTTP Client:** OkHttp 4.12.0
- **Build Tool:** Maven
- **Monitoring:** Spring Boot Actuator

### Frontend
- **Framework:** Vue.js 3.4.21
- **Build Tool:** Vite 5.2.0
- **HTTP Client:** Axios 1.13.2
- **Server:** Nginx (in Docker)

### Infrastructure
- **Containerization:** Docker & Docker Compose
- **Reverse Proxy:** Nginx
- **Health Checks:** Built-in for both services

## 📁 Project Structure

```
tts-cosyvoice2/
├── tts-project/
│   ├── backend/              # Spring Boot backend
│   │   ├── src/
│   │   │   └── main/
│   │   │       ├── java/
│   │   │       │   └── io/github/d1nooo/tts/
│   │   │       │       ├── config/      # HTTP client config
│   │   │       │       ├── controller/  # REST controllers
│   │   │       │       ├── dto/         # Data transfer objects
│   │   │       │       ├── exception/   # Exception handling
│   │   │       │       └── service/     # Business logic
│   │   │       └── resources/
│   │   │           └── application.yml  # Configuration
│   │   ├── Dockerfile
│   │   └── pom.xml
│   └── frontend/             # Vue.js frontend
│       ├── src/
│       │   ├── components/   # Vue components
│       │   ├── App.vue
│       │   └── main.js
│       ├── Dockerfile
│       ├── nginx.conf
│       ├── package.json
│       └── vite.config.js
├── docker-compose.yml
├── .env.example
├── start-local.ps1          # Windows local startup
├── start-local.sh           # Linux/Mac local startup
├── start-docker.ps1         # Windows Docker startup
├── start-docker.sh          # Linux/Mac Docker startup
└── README.md
```

## 🔧 Configuration

Environment variables in `.env`:

```bash
# Server Configuration
SERVER_PORT=7790

# TTS API Configuration
TTS_API_BASE_URL=https://api.siliconflow.cn/v1
TTS_API_AUTH_TOKEN=your_actual_token_here
```

## 🧪 Testing

### Backend
```bash
cd tts-project/backend
mvn test
```

### Frontend
```bash
cd tts-project/frontend
npm run test
```

### Health Check
```bash
curl http://localhost:7790/api/tts/health
```

## 📊 API Endpoints

### Voice Management
- `POST /api/tts/voice/upload` - Upload voice sample
- `GET /api/tts/voice/list` - Get voice list
- `POST /api/tts/voice/delete` - Delete voice

### Speech Generation
- `POST /api/tts/speech` - Generate speech (JSON)
- `GET /api/tts/speech` - Generate speech (Query params)

### OpenAI Compatible API
- `POST /v1/audio/speech` - Generate speech (OpenAI TTS request format)
- `GET /v1/audio/voices` - List voices
- `GET /v1/models` - List models

### Azure Speech Compatible API
- `POST /cognitiveservices/v1` - Synthesize speech from SSML (honors `X-Microsoft-OutputFormat`)
- `GET /cognitiveservices/voices/list` - List voices in Azure format
- `POST /sts/v1.0/issueToken` - Exchange a subscription key for a short-lived bearer token

Authentication matches Azure: send your gateway secret (`TTS_WEB_SECRET`) as the
`Ocp-Apim-Subscription-Key` header, or exchange it for a token and send
`Authorization: Bearer <token>`.

```bash
# Synthesize speech, Azure style
curl -X POST "http://localhost:7790/cognitiveservices/v1" \
  -H "Ocp-Apim-Subscription-Key: $TTS_WEB_SECRET" \
  -H "Content-Type: application/ssml+xml" \
  -H "X-Microsoft-OutputFormat: audio-24khz-96kbitrate-mono-mp3" \
  -d "<speak version='1.0' xml:lang='zh-CN'><voice name='alex'>你好，世界</voice></speak>" \
  --output speech.mp3
```

SSML `<voice name>` values are resolved in this order: built-in CosyVoice2 voices
(`alex`, `anna`, `bella`, `benjamin`, `charles`, `claire`, `david`, `diana`), full
upstream references (`speech:...` URIs or `model:voice`), uploaded custom voices by
name, and finally the configured default voice (`TTS_AZURE_DEFAULT_VOICE`).
`<prosody rate>` is mapped to synthesis speed.

### Health & Monitoring
- `GET /api/tts/health` - Service health check
- `GET /api/actuator/health` - Detailed health metrics
- `GET /api/actuator/info` - Application information

See [API_DOCUMENTATION.md](API_DOCUMENTATION.md) for detailed API reference.

## 🐛 Troubleshooting

### Backend Fails to Start
```bash
# Check if TTS_API_AUTH_TOKEN is set
echo $TTS_API_AUTH_TOKEN

# View backend logs
docker-compose logs backend
```

### Port Already in Use
```powershell
# Windows
netstat -ano | findstr :7790
taskkill /PID <process_id> /F

# Linux/Mac
lsof -ti:7790 | xargs kill -9
```

### Frontend Cannot Connect to Backend
```bash
# Check if both services are running
docker-compose ps

# Test backend connectivity
curl http://localhost:7790/api/tts/health
```

## 🤝 Contributing

Contributions are welcome! Please read the [Contributing Guide](CONTRIBUTING.md) and our
[Code of Conduct](CODE_OF_CONDUCT.md) first.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

Found a security issue? Please follow our [Security Policy](SECURITY.md) instead of opening a public issue.

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [SiliconFlow](https://siliconflow.cn/) for the TTS API
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [Vite](https://vitejs.dev/)

## 📧 Support

For issues and questions, please create a GitHub issue or contact the maintainers.

---

Made with ❤️ by the TTS Project Team
