# TTS Project - Local Startup Script for Windows PowerShell
# This script starts both backend and frontend services locally

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  TTS Project - Local Startup Script  " -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check prerequisites
Write-Host "Checking prerequisites..." -ForegroundColor Yellow

# Check Java
try {
    $javaVersion = java -version 2>&1 | Select-String "version"
    Write-Host "✓ Java found: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Java not found. Please install Java 17 or higher." -ForegroundColor Red
    exit 1
}

# Check Maven
try {
    $mavenVersion = mvn -version 2>&1 | Select-String "Apache Maven"
    Write-Host "✓ Maven found: $mavenVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Maven not found. Please install Maven 3.6+." -ForegroundColor Red
    exit 1
}

# Check Node.js
try {
    $nodeVersion = node --version
    Write-Host "✓ Node.js found: $nodeVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Node.js not found. Please install Node.js 18+." -ForegroundColor Red
    exit 1
}

Write-Host ""

# Load environment variables from .env file
$envFile = ".\.env"
if (Test-Path $envFile) {
    Write-Host "Loading environment variables from .env file..." -ForegroundColor Yellow
    Get-Content $envFile | ForEach-Object {
        if ($_ -match '^\s*([^#][^=]+)\s*=\s*(.+)\s*$') {
            $key = $matches[1].Trim()
            $value = $matches[2].Trim()
            [Environment]::SetEnvironmentVariable($key, $value, "Process")
            Write-Host "  Set $key" -ForegroundColor Gray
        }
    }
    Write-Host "✓ Environment variables loaded" -ForegroundColor Green
} else {
    Write-Host "✗ .env file not found. Please create one from .env.example" -ForegroundColor Red
    exit 1
}

# Check if TTS_API_AUTH_TOKEN is set
$token = [Environment]::GetEnvironmentVariable("TTS_API_AUTH_TOKEN", "Process")
if ([string]::IsNullOrWhiteSpace($token) -or $token -eq "your_token_here") {
    Write-Host "✗ TTS_API_AUTH_TOKEN not configured in .env file" -ForegroundColor Red
    Write-Host "  Please edit .env file and set a valid API token" -ForegroundColor Yellow
    exit 1
}

Write-Host "✓ TTS_API_AUTH_TOKEN is configured" -ForegroundColor Green
Write-Host ""

# Start backend
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Starting Backend Service..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

Set-Location "tts-project\backend"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'Backend Service Starting...' -ForegroundColor Green; mvn spring-boot:run"
Set-Location "..\..\"

Start-Sleep -Seconds 3

# Start frontend
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Starting Frontend Service..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

Set-Location "tts-project\frontend"

# Check if node_modules exists
if (-not (Test-Path "node_modules")) {
    Write-Host "Installing frontend dependencies..." -ForegroundColor Yellow
    npm install
}

Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'Frontend Service Starting...' -ForegroundColor Green; npm run dev"
Set-Location "..\..\"

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Services Starting!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Backend will be available at: http://localhost:7790" -ForegroundColor Green
Write-Host "Frontend will be available at: http://localhost:3000" -ForegroundColor Green
Write-Host ""
Write-Host "Check the opened terminal windows for service logs." -ForegroundColor Yellow
Write-Host ""
