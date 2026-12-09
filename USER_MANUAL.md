# TTS CosyVoice2 项目使用手册

本文面向部署者、前端使用者和 API 调用方，说明如何配置、启动、使用和排查本项目。

## 1. 项目简介

本项目是一个文本转语音（TTS）Web 应用：

- 前端：Vue 3 + Vite，提供文本转语音和音色管理页面。
- 后端：Spring Boot 3 + Java 17，对接 SiliconFlow TTS API。
- 部署：支持本地开发运行，也支持 Docker Compose 一键启动。
- 监控：集成 Spring Boot Actuator、Prometheus、Grafana。
- API：同时提供项目自有接口和 OpenAI TTS 风格兼容接口。

主要功能：

- 输入文本并生成语音。
- 选择音色、音频格式、采样率、语速和音量增益。
- 上传自定义音色样本。
- 查看、搜索、删除音色。
- 通过 REST API 生成音频文件。
- 可选 Web/API 访问密钥保护。

## 2. 运行环境要求

本地运行需要：

- Java 17 或更高版本。
- Maven 3.6 或更高版本。
- Node.js 18 或更高版本。
- npm。
- 有效的 SiliconFlow API Token。

Docker 运行需要：

- Docker。
- Docker Compose。
- 有效的 SiliconFlow API Token。

## 3. 目录说明

```text
D:\self_project\tts-cosyvoice2
|-- .env.example                 # 环境变量示例
|-- docker-compose.yml           # Docker Compose 编排文件
|-- prometheus.yml               # Prometheus 配置
|-- grafana/                     # Grafana provisioning 配置
|-- start-docker.ps1             # Windows Docker 启动脚本
|-- start-docker.sh              # Linux/macOS Docker 启动脚本
|-- start-local.ps1              # Windows 本地启动脚本
|-- start-local.sh               # Linux/macOS 本地启动脚本
|-- tts-project/
|   |-- backend/                 # Spring Boot 后端
|   |-- frontend/                # Vue 前端
```

## 4. 环境变量配置

先复制示例配置：

```powershell
Copy-Item .env.example .env
```

Linux/macOS：

```bash
cp .env.example .env
```

编辑项目根目录下的 `.env`：

```env
SERVER_PORT=7790
TTS_API_BASE_URL=https://api.siliconflow.cn/v1
TTS_API_AUTH_TOKEN=你的_SiliconFlow_API_Token
TTS_WEB_SECRET=
```

变量说明：

| 变量 | 必填 | 说明 |
| --- | --- | --- |
| `SERVER_PORT` | 否 | 后端端口，默认 `7790`。 |
| `TTS_API_BASE_URL` | 否 | SiliconFlow API 地址，默认 `https://api.siliconflow.cn/v1`。 |
| `TTS_API_AUTH_TOKEN` | 是 | 调用 SiliconFlow 的服务端 Token。没有该值后端无法正常工作。 |
| `TTS_WEB_SECRET` | 否 | 本项目自己的访问密钥。为空时不启用访问保护；非空时调用受保护 API 需要传 Bearer Token 或 `X-API-Key`，网页登录也使用该密钥。 |
| `NPM_REGISTRY` | 否 | Docker 构建前端时使用的 npm registry，默认 `https://registry.npmmirror.com`。 |
| `HTTP_PROXY` / `HTTPS_PROXY` / `NO_PROXY` | 否 | 构建镜像或访问外部服务时的代理配置。 |

后端启动时会自动读取项目根目录的 `.env`（`mvn spring-boot:run`、`java -jar` 均生效），不需要提前导出环境变量；真实系统环境变量的优先级高于 `.env`。

注意：不要把包含真实 Token 的 `.env` 提交到 Git。

## 5. 推荐启动方式：Docker Compose

在项目根目录执行：

```powershell
.\start-docker.ps1
```

或手动启动：

```powershell
docker-compose up -d --build
```

Linux/macOS：

```bash
chmod +x start-docker.sh
./start-docker.sh
```

当前 `docker-compose.yml` 启动的服务和端口如下：

| 服务 | 容器名 | 访问地址 |
| --- | --- | --- |
| 前端 Web | `tts-frontend` | `http://localhost:8080` |
| 后端 API | `tts-backend` | `http://localhost:7790` |
| Prometheus | `tts-prometheus` | `http://localhost:19090` |
| Grafana | `tts-grafana` | `http://localhost:3000` |

Grafana 默认账号密码：

```text
用户名：admin
密码：admin
```

查看运行状态：

```powershell
docker-compose ps
```

查看日志：

```powershell
docker-compose logs -f
docker-compose logs -f backend
docker-compose logs -f frontend
```

停止服务：

```powershell
docker-compose down
```

停止并删除数据卷：

```powershell
docker-compose down -v
```

## 6. 本地开发启动

### 6.1 启动后端

进入后端目录：

```powershell
cd tts-project\backend
```

设置 Token 并启动：

```powershell
$env:TTS_API_AUTH_TOKEN="你的_SiliconFlow_API_Token"
mvn spring-boot:run
```

如果启用本项目访问密钥：

```powershell
$env:TTS_WEB_SECRET="你的访问密钥"
mvn spring-boot:run
```

后端默认运行在：

```text
http://localhost:7790
```

### 6.2 启动前端

打开另一个终端：

```powershell
cd tts-project\frontend
npm install
npm run dev
```

前端开发服务默认运行在：

```text
http://localhost:3000
```

Vite 开发服务会把 `/api` 和 `/v1` 代理到 `http://localhost:7790`。

## 7. Web 页面使用说明

### 7.1 打开页面

Docker 部署：

```text
http://localhost:8080
```

本地开发：

```text
http://localhost:3000
```

### 7.2 文本转语音

1. 在文本框中输入要转换的内容。
2. 从音色下拉框选择一个音色。
3. 选择音频格式：`mp3`、`wav`、`opus`、`pcm`。
4. 选择采样率。
5. 调整语速，范围为 `0.25x` 到 `4x`。
6. 调整音量增益。
7. 点击生成按钮。
8. 生成成功后，可在线播放或下载音频。

不同格式的常用采样率：

| 格式 | 可选采样率 |
| --- | --- |
| `mp3` | `44100`、`32000`、`16000` |
| `wav` | `44100`、`32000`、`24000`、`16000`、`8000` |
| `pcm` | `44100`、`32000`、`24000`、`16000`、`8000` |
| `opus` | `48000` |

### 7.3 音色管理

音色管理页面支持：

- 上传音色样本。
- 查看音色列表。
- 按音色名称、模型、文本搜索。
- 删除音色。
- 刷新音色列表。

上传音色时需要填写：

| 字段 | 说明 |
| --- | --- |
| 音频文件 | 支持 `.wav`、`.mp3`、`.opus`，后端限制最大 `10MB`。 |
| 音色名称 | 自定义名称。 |
| 对应文本 | 音频中实际朗读的文本，建议与录音内容一致。 |

当前前端上传时固定使用模型：

```text
FunAudioLLM/CosyVoice2-0.5B
```

## 8. 鉴权说明

项目中有两类 Token，不要混淆：

1. `TTS_API_AUTH_TOKEN`：后端调用 SiliconFlow API 使用，只配置在服务端。
2. `TTS_WEB_SECRET`：本项目对外 API 的可选访问密钥，供浏览器或调用方访问本项目时使用。

如果 `TTS_WEB_SECRET` 为空：

- 本项目 API 不额外校验调用方身份（本地开发模式）。
- 网页登录不会放行，而是提示“服务端未配置访问密码”，避免任何密码都能进入的假象。

如果 `TTS_WEB_SECRET` 非空：

- 调用受保护接口时必须传：

```http
Authorization: Bearer 你的_TTS_WEB_SECRET
```

或：

```http
X-API-Key: 你的_TTS_WEB_SECRET
```

受保护接口包括：

- `/api/tts/speech`
- `/api/tts/voice/*`
- `/api/tts/v1/*`
- `/v1/*`

健康检查不受保护：

- `/api/tts/health`
- `/api/tts/v1/health`
- `/v1/health`

前端会从浏览器 `localStorage` 的 `tts_proxy_token` 读取访问密钥，并自动放入 `Authorization` 请求头。

## 9. API 使用说明

### 9.1 健康检查

```powershell
curl http://localhost:7790/api/tts/health
```

返回：

```text
OK
```

### 9.2 获取音色列表

```powershell
curl http://localhost:7790/api/tts/voice/list
```

启用 `TTS_WEB_SECRET` 时：

```powershell
curl http://localhost:7790/api/tts/voice/list `
  -H "Authorization: Bearer 你的_TTS_WEB_SECRET"
```

### 9.3 上传音色

```powershell
curl -X POST http://localhost:7790/api/tts/voice/upload `
  -F "file=@voice_sample.wav" `
  -F "model=FunAudioLLM/CosyVoice2-0.5B" `
  -F "customName=MyVoice" `
  -F "text=这是一段音色样本。"
```

启用 `TTS_WEB_SECRET` 时追加：

```powershell
-H "Authorization: Bearer 你的_TTS_WEB_SECRET"
```

### 9.4 删除音色

```powershell
curl -X POST http://localhost:7790/api/tts/voice/delete `
  -H "Content-Type: application/json" `
  -d "{\"uri\":\"voice://custom/your_voice_id\"}"
```

### 9.5 生成语音：项目自有 POST 接口

```powershell
curl -X POST http://localhost:7790/api/tts/speech `
  -H "Content-Type: application/json" `
  -d "{\"input\":\"你好，欢迎使用文本转语音服务。\",\"voice\":\"voice://preset/male_1\",\"responseFormat\":\"mp3\",\"sampleRate\":44100,\"speed\":1.0,\"gain\":0.0}" `
  --output speech.mp3
```

请求字段：

| 字段 | 必填 | 默认值 | 说明 |
| --- | --- | --- | --- |
| `model` | 否 | `FunAudioLLM/CosyVoice2-0.5B` | TTS 模型。 |
| `input` | 是 | 无 | 要转换的文本。 |
| `voice` | 是 | 无 | 音色 URI。 |
| `responseFormat` | 否 | `mp3` | `mp3`、`wav`、`opus`、`pcm`。 |
| `sampleRate` | 否 | `44100` | 采样率。 |
| `stream` | 否 | `true` | 是否流式。 |
| `speed` | 否 | `1.0` | 语速，后端标准范围 `0.25` 到 `4.0`。 |
| `gain` | 否 | `0.0` | 音量增益。 |

流式与非流式说明：

- `stream=true`：后端从上游 TTS API 读取音频分块，并立即转发给客户端；响应头会包含 `X-Accel-Buffering: no`，适合边生成边播放或降低首包等待。
- `stream=false`：后端先读取完整音频，再一次性返回给客户端；适合下载文件、需要完整音频大小或兼容不支持流式读取的客户端。

### 9.6 生成语音：项目自有 GET 接口

注意：该接口使用查询参数 `text` 和 `uri`，不是 `input` 和 `voice`。

```powershell
curl "http://localhost:7790/api/tts/speech?text=Hello%20world&uri=voice://preset/male_1&responseFormat=mp3" --output speech.mp3
```

### 9.7 OpenAI 风格兼容接口

根路径兼容接口：

```text
POST /v1/audio/speech
GET  /v1/audio/speech
GET  /v1/audio/voices
GET  /v1/models
GET  /v1/health
```

也提供 `/api/tts/v1/...` 前缀版本：

```text
POST /api/tts/v1/audio/speech
POST /api/tts/v1/audio/s
GET  /api/tts/v1/audio/voices
GET  /api/tts/v1/models
```

POST 示例：

```powershell
curl -X POST http://localhost:7790/v1/audio/speech `
  -H "Content-Type: application/json" `
  -d "{\"model\":\"FunAudioLLM/CosyVoice2-0.5B\",\"input\":\"This is a test.\",\"voice\":\"voice://preset/male_1\",\"response_format\":\"mp3\",\"sample_rate\":24000,\"speed\":1.0}" `
  --output speech.mp3
```

GET 示例：

```powershell
curl "http://localhost:7790/v1/audio/speech?input=This%20is%20a%20test&voice=voice://preset/male_1&response_format=mp3&sample_rate=24000" --output speech.mp3
```

兼容接口支持的常用字段：

| 字段 | 说明 |
| --- | --- |
| `model` | 模型 ID。 |
| `input` | 待合成文本。 |
| `voice` | 音色 URI。 |
| `response_format` / `responseFormat` | 音频格式。 |
| `sample_rate` / `sampleRate` | 采样率。 |
| `speed` | 语速。 |
| `stream` | 是否流式。 |
| `gain` | 音量增益。 |
| `channels` | 声道数，`1` 到 `2`。 |
| `bit_depth` / `bitDepth` | 位深。 |
| `chunk_mode` / `chunkMode` | 分块模式。 |
| `client` | 客户端标识。 |
| `cache` | 是否使用缓存。 |
| `timeout_ms` / `timeoutMs` | 超时时间。 |
| `preset` | 预设参数。 |

## 10. 监控与运维

Spring Boot Actuator：

```text
http://localhost:7790/api/actuator/health
http://localhost:7790/api/actuator/info
http://localhost:7790/api/actuator/metrics
http://localhost:7790/api/actuator/prometheus
```

Prometheus：

```text
http://localhost:19090
```

Grafana：

```text
http://localhost:3000
```

常用 Docker 运维命令：

```powershell
docker-compose ps
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose restart backend
docker-compose restart frontend
docker-compose up -d --build backend
docker-compose up -d --build frontend
```

## 11. 构建与测试

后端测试：

```powershell
cd tts-project\backend
mvn test
```

后端打包：

```powershell
cd tts-project\backend
mvn clean package -DskipTests
java -jar target\tts-backend-0.0.1-SNAPSHOT.jar
```

前端构建：

```powershell
cd tts-project\frontend
npm install
npm run build
```

前端产物位于：

```text
tts-project\frontend\dist
```

## 12. 常见问题排查

### 12.1 后端启动失败：缺少 Token

现象：

- 后端退出。
- 日志提示未配置 `TTS_API_AUTH_TOKEN`。

处理：

1. 确认项目根目录存在 `.env`。
2. 确认 `.env` 中 `TTS_API_AUTH_TOKEN` 不是空值，也不是 `your_token_here`。
3. 重启后端或 Docker 服务。

```powershell
docker-compose down
docker-compose up -d
docker-compose logs -f backend
```

### 12.2 401 Unauthorized

如果设置了 `TTS_WEB_SECRET`，调用受保护接口时需要传访问密钥：

```powershell
curl http://localhost:7790/v1/models `
  -H "Authorization: Bearer 你的_TTS_WEB_SECRET"
```

如果不需要访问保护，将 `.env` 中的 `TTS_WEB_SECRET` 留空并重启服务。

### 12.3 前端打不开

Docker 模式请访问：

```text
http://localhost:8080
```

本地开发模式请访问：

```text
http://localhost:3000
```

如果端口被占用，检查占用进程：

```powershell
netstat -ano | findstr :8080
netstat -ano | findstr :3000
netstat -ano | findstr :7790
```

### 12.4 前端无法连接后端

检查后端健康状态：

```powershell
curl http://localhost:7790/api/tts/health
```

Docker 模式检查服务：

```powershell
docker-compose ps
docker-compose logs -f backend
docker-compose logs -f frontend
```

### 12.5 音色上传失败

检查：

- 文件是否为 `.wav`、`.mp3` 或 `.opus`。
- 文件大小是否超过 `10MB`。
- `customName` 是否为空。
- `text` 是否与录音内容匹配。
- SiliconFlow Token 是否有效。

### 12.6 语音生成失败

检查：

- `input` 或 `text` 是否为空。
- `voice` 或 `uri` 是否使用了有效音色 URI。
- `responseFormat` 是否为 `mp3`、`wav`、`opus`、`pcm`。
- 采样率是否与格式匹配。
- 后端是否能访问 `https://api.siliconflow.cn/v1`。
- 是否触发频率限制。

### 12.7 端口冲突

当前 Docker 端口：

- 前端：`8080`
- 后端：`7790`
- Grafana：`3000`
- Prometheus：`19090`

如需修改，编辑 `docker-compose.yml` 中对应服务的 `ports`。

例如把前端改成 `8081`：

```yaml
frontend:
  ports:
    - "8081:80"
```

## 13. 安全建议

- 不要提交 `.env` 或任何真实 Token。
- 生产环境建议设置 `TTS_WEB_SECRET`。
- 生产环境建议放在 HTTPS 反向代理后面。
- Grafana 默认密码 `admin/admin` 应在首次部署后立即修改。
- 根据实际业务增加调用频率限制、日志留存和告警。

## 14. 快速验证清单

完成部署后按顺序验证：

1. `docker-compose ps` 中 `tts-backend` 和 `tts-frontend` 正常运行。
2. `curl http://localhost:7790/api/tts/health` 返回 `OK`。
3. 打开 `http://localhost:8080` 能看到前端页面。
4. 音色列表能正常加载。
5. 输入文本后能生成并播放音频。
6. `http://localhost:19090` 能打开 Prometheus。
7. `http://localhost:3000` 能打开 Grafana。
