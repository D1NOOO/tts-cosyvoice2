# 本地运行指南

本文档介绍如何在本地直接运行 TTS 项目（不使用 Docker）。

## 前置要求

- Java 17 或更高版本
- Maven 3.6+
- Node.js 18+ (用于前端开发)
- 有效的 TTS API Auth Token

## 配置 TTS API Auth Token

### 方法 1: 使用环境变量（推荐）

#### Windows PowerShell
```powershell
$env:TTS_API_AUTH_TOKEN='your_actual_token_here'
mvn spring-boot:run
```

#### Windows CMD
```cmd
set TTS_API_AUTH_TOKEN=your_actual_token_here && mvn spring-boot:run
```

#### Linux/Mac
```bash
export TTS_API_AUTH_TOKEN=your_actual_token_here
mvn spring-boot:run
```

### 方法 2: 使用 Maven 命令行参数

```bash
mvn spring-boot:run -DTTS_API_AUTH_TOKEN=your_actual_token_here
```

### 方法 3: 修改 application.yml（不推荐，不要提交到版本控制）

编辑 `backend/src/main/resources/application.yml`:

```yaml
tts:
  api:
    base-url: https://api.siliconflow.cn/v1
    auth-token: your_actual_token_here
```

⚠️ **警告**: 不要将包含真实 token 的 application.yml 提交到版本控制系统！

### 方法 4: 创建 .env 文件（仅用于本地开发）

在 `backend` 目录下创建 `.env` 文件：

```bash
cd backend
echo "TTS_API_AUTH_TOKEN=your_actual_token_here" > .env
```

然后在启动时加载环境变量：

#### Windows PowerShell
```powershell
Get-Content .env | ForEach-Object { $var = $_.Split('='); [Environment]::SetEnvironmentVariable($var[0], $var[1]) }
mvn spring-boot:run
```

#### Linux/Mac
```bash
export $(cat .env | xargs)
mvn spring-boot:run
```

## 启动后端服务

### 1. 进入后端目录
```bash
cd tts-project/backend
```

### 2. 配置 Auth Token（选择上述任一方法）

### 3. 启动服务
```bash
mvn spring-boot:run
```

后端将在 `http://localhost:7790` 启动。

## 启动前端服务

### 1. 进入前端目录
```bash
cd tts-project/frontend
```

### 2. 安装依赖（首次运行）
```bash
npm install
```

### 3. 启动开发服务器
```bash
npm run dev
```

前端将在 `http://localhost:3000` 启动。

## 验证服务

### 检查后端
```bash
curl http://localhost:7790/api/tts/voice/list
```

### 检查前端
在浏览器中打开 `http://localhost:3000`

## 常见错误

### 错误: 未配置 TTS API Auth Token

如果看到以下错误：

```
================================================================================
错误: 未配置 TTS API Auth Token
================================================================================

请通过以下方式之一配置 TTS_API_AUTH_TOKEN:

1. Docker 部署:
   docker-compose.yml 中设置环境变量:
   environment:
     - TTS_API_AUTH_TOKEN=your_token_here

2. 命令行运行:
   mvn spring-boot:run -DTTS_API_AUTH_TOKEN=your_token_here

3. 环境变量:
   Windows PowerShell:
   $env:TTS_API_AUTH_TOKEN='your_token_here'; mvn spring-boot:run
   Windows CMD:
   set TTS_API_AUTH_TOKEN=your_token_here && mvn spring-boot:run
   Linux/Mac:
   export TTS_API_AUTH_TOKEN=your_token_here && mvn spring-boot:run

4. application.yml (不推荐，不要提交到版本控制):
   tts:
     api:
       auth-token: your_token_here

================================================================================
应用将退出。请配置后重新启动。
================================================================================
```

**解决方法**: 按照上述"配置 TTS API Auth Token"部分的任一方法配置 token。

### 端口已被占用

如果看到端口被占用的错误：

**后端端口 7790**:
```bash
# Windows
netstat -ano | findstr :7790
taskkill /PID <进程ID> /F

# Linux/Mac
lsof -ti:7790 | xargs kill -9
```

**前端端口 3000**:
```bash
# Windows
netstat -ano | findstr :3000
taskkill /PID <进程ID> /F

# Linux/Mac
lsof -ti:3000 | xargs kill -9
```

或者修改配置文件使用其他端口。

### Maven 依赖下载失败

如果 Maven 下载依赖失败：

```bash
# 清理并重新下载
mvn clean install -U

# 或使用国内镜像
# 在 settings.xml 中配置阿里云镜像
```

## 开发模式

### 前端热重载

前端使用 Vite，支持热重载。修改代码后会自动刷新浏览器。

### 后端热重载

可以使用 Spring Boot DevTools 实现后端热重载：

在 `pom.xml` 中添加：
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
    <optional>true</optional>
</dependency>
```

## 生产构建

### 后端打包
```bash
cd tts-project/backend
mvn clean package -DskipTests
java -jar target/tts-backend-0.0.1-SNAPSHOT.jar
```

### 前端打包
```bash
cd tts-project/frontend
npm run build
```

构建产物在 `dist` 目录中，可以使用任何静态文件服务器托管。

## IDE 配置

### IntelliJ IDEA

1. 打开项目
2. 配置运行配置:
   - Main class: `io.github.d1nooo.tts.TtsApplication`
   - VM options: `-DTTS_API_AUTH_TOKEN=your_token_here`
   - 或者配置环境变量

### VS Code

1. 安装 Java Extension Pack
2. 创建 `.vscode/launch.json`:
```json
{
  "version": "0.2.0",
  "configurations": [
    {
      "type": "java",
      "name": "Spring Boot-TtsApplication",
      "request": "launch",
      "mainClass": "io.github.d1nooo.tts.TtsApplication",
      "env": {
        "TTS_API_AUTH_TOKEN": "your_actual_token_here"
      }
    }
  ]
}
```

## 下一步

- 查看 [DOCKER_DEPLOYMENT.md](DOCKER_DEPLOYMENT.md) 了解 Docker 部署
- 查看 API 文档了解接口详情
- 查看前端代码了解如何使用功能
