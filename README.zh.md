# TTS 项目

[![GitHub 星标](https://img.shields.io/github/stars/your-username/tts-project.svg?style=social&label=Stars)](https://github.com/your-username/tts-project/stargazers)
[![GitHub 分支](https://img.shields.io/github/forks/your-username/tts-project.svg?style=social&label=Forks)](https://github.com/your-username/tts-project/network/members)
[![GitHub 问题](https://img.shields.io/github/issues/your-username/tts-project.svg)](https://github.com/your-username/tts-project/issues)
[![GitHub 许可证](https://img.shields.io/badge/license-MIT-blue.svg)](https://github.com/your-username/tts-project/blob/main/LICENSE)
[![构建状态](https://img.shields.io/travis/your-username/tts-project.svg?branch=main)](https://travis-ci.com/your-username/tts-project)
[![Docker 拉取](https://img.shields.io/docker/pulls/your-username/tts-project.svg)](https://hub.docker.com/r/your-username/tts-project)

一个生产级别的开源文本转语音（TTS）应用，使用 Vue.js 前端和 Spring Boot 后端，集成了 SiliconFlow 的先进 TTS API。

**英文版本：** [README.md](README.md)

## 🚀 功能特点

- **🎙️ 高质量语音合成**：使用先进的 TTS 模型将文本转换为自然语音
- **🎵 多种音频格式**：支持 MP3、WAV、OPUS 和 PCM 音频格式
- **🔊 可定制声音参数**：调整语速、音量、采样率等声音特性
- **📤 声音上传与管理**：上传自定义声音样本用于个性化 TTS 体验
- **🎨 现代用户界面**：使用 Vue.js 3 和 Vite 构建的简洁直观的 Web 界面
- **🐳 Docker 支持**：使用 Docker 和 Docker Compose 轻松部署
- **📊 全面监控**：Prometheus + Grafana 集成用于实时指标和分析
- **🚀 生产就绪**：健康检查、日志记录、错误处理和安全功能
- **🔒 OpenAI 兼容 API**：与 OpenAI TTS 格式兼容的标准 API 端点
- **⚡ 实时性能**：优化速度和低延迟

## 📋 路线图

查看我们的 [详细路线图](ROADMAP.zh.md) 了解未来的开发计划。
**英文版本：** [ROADMAP.md](ROADMAP.md)

**当前状态**：第 1 阶段（基础功能与稳定性）- 已完成

**关键里程碑**：
- [x] 核心 TTS 功能
- [x] 声音管理（上传/删除/列表）
- [x] Docker 部署
- [x] Prometheus + Grafana 集成
- [ ] 高级功能（第 2 阶段 - 2024 年第 1 季度）

## ✨ 特性

- 🎙️ **语音合成** - 将文本转换为自然语音
- 🎵 **多种音频格式** - 支持 MP3、WAV、OPUS 和 PCM
- 🔊 **可定制声音参数** - 调整语速、音量和采样率
- 📤 **声音上传与管理** - 上传自定义声音样本用于个性化 TTS
- 🎨 **现代用户界面** - 使用 Vue.js 3 构建的简洁直观的 Web 界面
- 🐳 **Docker 支持** - 使用 Docker 和 Docker Compose 轻松部署
- 🚀 **生产就绪** - 健康检查、日志记录、错误处理和监控

## 🏗️ 架构

```
┌─────────────────┐
│   浏览器        │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│   前端应用      │  (Vue.js 3 + Vite)
│   nginx:80      │
└────────┬────────┘
         │ /api/*
         ▼
┌─────────────────┐
│   后端服务      │  (Spring Boot + Java 17)
│   :7790         │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  TTS API        │  (SiliconFlow)
└─────────────────┘
```

## 📋 前提条件

### 本地开发
- Java 17 或更高版本
- Maven 3.6+
- Node.js 18+
- npm 6+

### Docker 部署
- Docker 20.10+
- Docker Compose 1.29+

### API 令牌
- 有效的 TTS API 认证令牌，从 [SiliconFlow](https://siliconflow.cn/) 获取

## 🚀 快速开始

### 方法 1：使用启动脚本（推荐）

#### 本地开发（Windows）
```powershell
.\start-local.ps1
```

#### 本地开发（Linux/Mac）
```bash
chmod +x start-local.sh
./start-local.sh
```

#### Docker 部署（Windows）
```powershell
.\start-docker.ps1
```

#### Docker 部署（Linux/Mac）
```bash
chmod +x start-docker.sh
./start-docker.sh
```

### 方法 2：手动设置

#### 设置环境变量
```bash
cp .env.example .env
# 编辑 .env 并设置 TTS_API_AUTH_TOKEN
```

#### Docker 部署
```bash
docker-compose up -d --build
```

#### 本地开发
```bash
# 终端 1 - 后端
cd tts-project/backend
export TTS_API_AUTH_TOKEN='your_token_here'
mvn spring-boot:run

# 终端 2 - 前端
cd tts-project/frontend
npm install
npm run dev
```

## 🌐 访问应用

- **前端（Docker）：** http://localhost
- **前端（本地）：** http://localhost:3000
- **后端 API：** http://localhost:7790
- **健康检查：** http://localhost:7790/api/tts/health
- **指标：** http://localhost:7790/api/actuator/health

## 📖 文档

- [本地运行指南](LOCAL_RUN.md) - 本地开发的详细说明
- [Docker 部署指南](DOCKER_DEPLOYMENT.md) - Docker 部署说明和最佳实践
- [API 文档](API_DOCUMENTATION.md) - API 端点和使用示例

## 🛠️ 技术栈

### 后端
- **框架：** Spring Boot 3.3.0
- **语言：** Java 17
- **HTTP 客户端：** OkHttp 4.12.0
- **构建工具：** Maven
- **监控：** Spring Boot Actuator

### 前端
- **框架：** Vue.js 3.4.21
- **构建工具：** Vite 5.2.0
- **HTTP 客户端：** Axios 1.13.2
- **服务器：** Nginx（在 Docker 中）

### 基础设施
- **容器化：** Docker & Docker Compose
- **反向代理：** Nginx
- **健康检查：** 两个服务都有内置的健康检查

## 📁 项目结构

```
tts-java-gemini/
├── tts-project/
│   ├── backend/              # Spring Boot 后端
│   │   ├── src/
│   │   │   └── main/
│   │   │       ├── java/
│   │   │       │   └── com/example/tts/
│   │   │       │       ├── config/      # HTTP 客户端配置
│   │   │       │       ├── controller/  # REST 控制器
│   │   │       │       ├── dto/         # 数据传输对象
│   │   │       │       ├── exception/   # 异常处理
│   │   │       │       └── service/     # 业务逻辑
│   │   │       └── resources/
│   │   │           └── application.yml  # 配置文件
│   │   ├── Dockerfile
│   │   └── pom.xml
│   └── frontend/             # Vue.js 前端
│       ├── src/
│       │   ├── components/   # Vue 组件
│       │   ├── App.vue
│       │   └── main.js
│       ├── Dockerfile
│       ├── nginx.conf
│       ├── package.json
│       └── vite.config.js
├── docker-compose.yml
├── .env.example
├── start-local.ps1          # Windows 本地启动
├── start-local.sh           # Linux/Mac 本地启动
├── start-docker.ps1         # Windows Docker 启动
├── start-docker.sh          # Linux/Mac Docker 启动
└── README.md
```

## 🔧 配置

.env 文件中的环境变量：

```bash
# 服务器配置
SERVER_PORT=7790

# TTS API 配置
TTS_API_BASE_URL=https://api.siliconflow.cn/v1
TTS_API_AUTH_TOKEN=your_actual_token_here
```

## 🧪 测试

### 后端
```bash
cd tts-project/backend
mvn test
```

### 前端
```bash
cd tts-project/frontend
npm run test
```

### 健康检查
```bash
curl http://localhost:7790/api/tts/health
```

## 📊 API 端点

### 声音管理
- `POST /api/tts/voice/upload` - 上传声音样本
- `GET /api/tts/voice/list` - 获取声音列表
- `POST /api/tts/voice/delete` - 删除声音

### 语音合成
- `POST /api/tts/speech` - 生成语音（JSON）
- `GET /api/tts/speech` - 生成语音（查询参数）

### 健康与监控
- `GET /api/tts/health` - 服务健康检查
- `GET /api/actuator/health` - 详细健康指标
- `GET /api/actuator/info` - 应用程序信息

有关详细的 API 参考，请参见 [API_DOCUMENTATION.md](API_DOCUMENTATION.md)。

## 🐛 故障排除

### 后端无法启动
```bash
# 检查 TTS_API_AUTH_TOKEN 是否设置
echo $TTS_API_AUTH_TOKEN

# 查看后端日志
docker-compose logs backend
```

### 端口已被占用
```powershell
# Windows
netstat -ano | findstr :7790
taskkill /PID <进程ID> /F

# Linux/Mac
lsof -ti:7790 | xargs kill -9
```

### 前端无法连接到后端
```bash
# 检查两个服务是否正在运行
docker-compose ps

# 测试后端连接性
curl http://localhost:7790/api/tts/health
```

## 🤝 贡献

1. Fork 仓库
2. 创建你的特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交你的变更 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开 Pull Request

## 📝 许可证

此项目根据 MIT 许可证获得许可。

## 🙏 致谢

- [SiliconFlow](https://siliconflow.cn/) 提供 TTS API
- [Spring Boot](https://spring.io/projects/spring-boot)
- [Vue.js](https://vuejs.org/)
- [Vite](https://vitejs.dev/)

## 📧 支持

有关问题和疑问，请创建 GitHub 问题或联系维护人员。

---

由 TTS 项目团队用心制作 ❤️
