# TTS Project - Docker Startup Script for Windows PowerShell
# This script validates configuration and starts Docker containers

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  TTS Project - Docker Startup Script  " -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if Docker is installed
Write-Host "Checking Docker installation..." -ForegroundColor Yellow
try {
    $dockerVersion = docker --version
    Write-Host "✓ Docker found: $dockerVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Docker not found. Please install Docker Desktop." -ForegroundColor Red
    exit 1
}

# Check if Docker Compose is available
try {
    $composeVersion = docker-compose --version
    Write-Host "✓ Docker Compose found: $composeVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Docker Compose not found. Please install Docker Compose." -ForegroundColor Red
    exit 1
}

Write-Host ""

# Check if .env file exists
$envFile = ".\.env"
if (-not (Test-Path $envFile)) {
    Write-Host "✗ .env file not found!" -ForegroundColor Red
    Write-Host "  Creating .env from .env.example..." -ForegroundColor Yellow
    
    if (Test-Path ".\.env.example") {
        Copy-Item ".\.env.example" ".\.env"
        Write-Host "  ✓ .env file created" -ForegroundColor Green
        Write-Host ""
        Write-Host "  ⚠ Please edit .env file and set TTS_API_AUTH_TOKEN before running again!" -ForegroundColor Yellow
        Write-Host ""
        exit 1
    } else {
        Write-Host "✗ .env.example not found!" -ForegroundColor Red
        exit 1
    }
}

# Validate TTS_API_AUTH_TOKEN in .env
Write-Host "Validating .env configuration..." -ForegroundColor Yellow
$envContent = Get-Content $envFile
$tokenLine = $envContent | Select-String "TTS_API_AUTH_TOKEN"

if (-not $tokenLine) {
    Write-Host "✗ TTS_API_AUTH_TOKEN not found in .env file" -ForegroundColor Red
    exit 1
}

$token = $tokenLine -replace '.*=\s*', ''
if ([string]::IsNullOrWhiteSpace($token) -or $token -eq "your_token_here") {
    Write-Host "✗ TTS_API_AUTH_TOKEN is not configured in .env file" -ForegroundColor Red
    Write-Host "  Please edit .env file and set a valid API token" -ForegroundColor Yellow
    exit 1
}

Write-Host "✓ TTS_API_AUTH_TOKEN is configured" -ForegroundColor Green
Write-Host ""

# Ask if user wants to rebuild
Write-Host "Do you want to rebuild Docker images? (y/N): " -ForegroundColor Yellow -NoNewline
$rebuild = Read-Host

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Starting Docker Containers..." -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Start containers
if ($rebuild -eq "y" -or $rebuild -eq "Y") {
    Write-Host "Building and starting containers..." -ForegroundColor Yellow
    docker-compose down
    docker-compose up -d --build
} else {
    Write-Host "Starting containers..." -ForegroundColor Yellow
    docker-compose up -d
}

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "  Containers Started Successfully!" -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Waiting for services to become healthy..." -ForegroundColor Yellow
    Start-Sleep -Seconds 5
    
    Write-Host ""
    Write-Host "Container Status:" -ForegroundColor Cyan
    docker-compose ps
    
    Write-Host ""
    Write-Host "Application URLs:" -ForegroundColor Green
    Write-Host "  Frontend: http://localhost" -ForegroundColor Green
    Write-Host "  Backend API: http://localhost:7790" -ForegroundColor Green
    Write-Host "  Backend Health: http://localhost:7790/api/tts/health" -ForegroundColor Green
    Write-Host ""
    Write-Host "View logs with: docker-compose logs -f" -ForegroundColor Yellow
    Write-Host "Stop containers with: docker-compose down" -ForegroundColor Yellow
    Write-Host ""
} else {
    Write-Host ""
    Write-Host "✗ Failed to start containers" -ForegroundColor Red
    Write-Host "  Check the error messages above" -ForegroundColor Yellow
    Write-Host "  View logs with: docker-compose logs" -ForegroundColor Yellow
    Write-Host ""
    exit 1
}
