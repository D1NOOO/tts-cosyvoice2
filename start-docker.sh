#!/bin/bash
# TTS Project - Docker Startup Script for Linux/Mac
# This script validates configuration and starts Docker containers

echo "========================================"
echo "  TTS Project - Docker Startup Script  "
echo "========================================"
echo ""

# Check if Docker is installed
echo "Checking Docker installation..."
if command -v docker &> /dev/null; then
    docker_version=$(docker --version)
    echo "✓ Docker found: $docker_version"
else
    echo "✗ Docker not found. Please install Docker."
    exit 1
fi

# Check if Docker Compose is available
if command -v docker-compose &> /dev/null; then
    compose_version=$(docker-compose --version)
    echo "✓ Docker Compose found: $compose_version"
else
    echo "✗ Docker Compose not found. Please install Docker Compose."
    exit 1
fi

echo ""

# Check if .env file exists
if [ ! -f ".env" ]; then
    echo "✗ .env file not found!"
    echo "  Creating .env from .env.example..."
    
    if [ -f ".env.example" ]; then
        cp .env.example .env
        echo "  ✓ .env file created"
        echo ""
        echo "  ⚠ Please edit .env file and set TTS_API_AUTH_TOKEN before running again!"
        echo ""
        exit 1
    else
        echo "✗ .env.example not found!"
        exit 1
    fi
fi

# Validate TTS_API_AUTH_TOKEN in .env
echo "Validating .env configuration..."
if ! grep -q "TTS_API_AUTH_TOKEN" .env; then
    echo "✗ TTS_API_AUTH_TOKEN not found in .env file"
    exit 1
fi

token=$(grep "TTS_API_AUTH_TOKEN" .env | cut -d'=' -f2 | tr -d ' ')
if [ -z "$token" ] || [ "$token" = "your_token_here" ]; then
    echo "✗ TTS_API_AUTH_TOKEN is not configured in .env file"
    echo "  Please edit .env file and set a valid API token"
    exit 1
fi

echo "✓ TTS_API_AUTH_TOKEN is configured"
echo ""

# Ask if user wants to rebuild
read -p "Do you want to rebuild Docker images? (y/N): " rebuild

echo ""
echo "========================================"
echo "  Starting Docker Containers..."
echo "========================================"
echo ""

# Start containers
if [ "$rebuild" = "y" ] || [ "$rebuild" = "Y" ]; then
    echo "Building and starting containers..."
    docker-compose down
    docker-compose up -d --build
else
    echo "Starting containers..."
    docker-compose up -d
fi

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================"
    echo "  Containers Started Successfully!"
    echo "========================================"
    echo ""
    echo "Waiting for services to become healthy..."
    sleep 5
    
    echo ""
    echo "Container Status:"
    docker-compose ps
    
    echo ""
    echo "Application URLs:"
    echo "  Frontend: http://localhost"
    echo "  Backend API: http://localhost:7790"
    echo "  Backend Health: http://localhost:7790/api/tts/health"
    echo ""
    echo "View logs with: docker-compose logs -f"
    echo "Stop containers with: docker-compose down"
    echo ""
else
    echo ""
    echo "✗ Failed to start containers"
    echo "  Check the error messages above"
    echo "  View logs with: docker-compose logs"
    echo ""
    exit 1
fi
