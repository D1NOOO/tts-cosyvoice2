#!/bin/bash
# TTS Project - Local Startup Script for Linux/Mac
# This script starts both backend and frontend services locally

echo "========================================"
echo "  TTS Project - Local Startup Script  "
echo "========================================"
echo ""

# Check prerequisites
echo "Checking prerequisites..."

# Check Java
if command -v java &> /dev/null; then
    java_version=$(java -version 2>&1 | head -n 1)
    echo "✓ Java found: $java_version"
else
    echo "✗ Java not found. Please install Java 17 or higher."
    exit 1
fi

# Check Maven
if command -v mvn &> /dev/null; then
    maven_version=$(mvn -version 2>&1 | head -n 1)
    echo "✓ Maven found: $maven_version"
else
    echo "✗ Maven not found. Please install Maven 3.6+."
    exit 1
fi

# Check Node.js
if command -v node &> /dev/null; then
    node_version=$(node --version)
    echo "✓ Node.js found: $node_version"
else
    echo "✗ Node.js not found. Please install Node.js 18+."
    exit 1
fi

echo ""

# Load environment variables from .env file
if [ -f ".env" ]; then
    echo "Loading environment variables from .env file..."
    export $(cat .env | grep -v '^#' | xargs)
    echo "✓ Environment variables loaded"
else
    echo "✗ .env file not found. Please create one from .env.example"
    exit 1
fi

# Check if TTS_API_AUTH_TOKEN is set
if [ -z "$TTS_API_AUTH_TOKEN" ] || [ "$TTS_API_AUTH_TOKEN" = "your_token_here" ]; then
    echo "✗ TTS_API_AUTH_TOKEN not configured in .env file"
    echo "  Please edit .env file and set a valid API token"
    exit 1
fi

echo "✓ TTS_API_AUTH_TOKEN is configured"
echo ""

# Start backend in a new terminal
echo "========================================"
echo "  Starting Backend Service..."
echo "========================================"

cd tts-project/backend

if [ "$(uname)" == "Darwin" ]; then
    # macOS
    osascript -e 'tell application "Terminal" to do script "cd \"'"$(pwd)"'\" && mvn spring-boot:run"'
elif [ -n "$DISPLAY" ]; then
    # Linux with GUI
    if command -v gnome-terminal &> /dev/null; then
        gnome-terminal -- bash -c "mvn spring-boot:run; exec bash"
    elif command -v xterm &> /dev/null; then
        xterm -e "mvn spring-boot:run; exec bash" &
    else
        echo "Warning: Could not find a suitable terminal emulator"
        echo "Starting backend in background..."
        nohup mvn spring-boot:run > backend.log 2>&1 &
    fi
else
    # No GUI, start in background
    echo "Starting backend in background..."
    nohup mvn spring-boot:run > backend.log 2>&1 &
fi

cd ../..
sleep 3

# Start frontend in a new terminal
echo ""
echo "========================================"
echo "  Starting Frontend Service..."
echo "========================================"

cd tts-project/frontend

# Check if node_modules exists
if [ ! -d "node_modules" ]; then
    echo "Installing frontend dependencies..."
    npm install
fi

if [ "$(uname)" == "Darwin" ]; then
    # macOS
    osascript -e 'tell application "Terminal" to do script "cd \"'"$(pwd)"'\" && npm run dev"'
elif [ -n "$DISPLAY" ]; then
    # Linux with GUI
    if command -v gnome-terminal &> /dev/null; then
        gnome-terminal -- bash -c "npm run dev; exec bash"
    elif command -v xterm &> /dev/null; then
        xterm -e "npm run dev; exec bash" &
    else
        echo "Warning: Could not find a suitable terminal emulator"
        echo "Starting frontend in background..."
        nohup npm run dev > frontend.log 2>&1 &
    fi
else
    # No GUI, start in background
    echo "Starting frontend in background..."
    nohup npm run dev > frontend.log 2>&1 &
fi

cd ../..

echo ""
echo "========================================"
echo "  Services Starting!"
echo "========================================"
echo ""
echo "Backend will be available at: http://localhost:7790"
echo "Frontend will be available at: http://localhost:3000"
echo ""
echo "Check the opened terminal windows for service logs."
echo ""
