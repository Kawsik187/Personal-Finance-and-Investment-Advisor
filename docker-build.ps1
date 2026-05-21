# Build script for creating Docker images

Write-Host "Building Personal Finance Platform Docker Images..." -ForegroundColor Green
Write-Host ""

# Stop and remove existing containers
Write-Host "Stopping existing containers..." -ForegroundColor Yellow
docker-compose down

# Build backend image
Write-Host ""
Write-Host "Building backend image..." -ForegroundColor Cyan
docker build -t fintech-backend:latest .

# Build frontend image
Write-Host ""
Write-Host "Building frontend image..." -ForegroundColor Cyan
docker build -t fintech-frontend:latest ./frontend

# Start all services
Write-Host ""
Write-Host "Starting all services with Docker Compose..." -ForegroundColor Green
docker-compose up -d

# Wait for services to be healthy
Write-Host ""
Write-Host "Waiting for services to be healthy..." -ForegroundColor Yellow
Start-Sleep -Seconds 10

# Show service status
Write-Host ""
Write-Host "Service Status:" -ForegroundColor Green
docker-compose ps

Write-Host ""
Write-Host "==================================" -ForegroundColor Green
Write-Host "Deployment Complete!" -ForegroundColor Green
Write-Host "==================================" -ForegroundColor Green
Write-Host ""
Write-Host "Backend API: http://localhost:8080" -ForegroundColor Cyan
Write-Host "Frontend: http://localhost:3000" -ForegroundColor Cyan
Write-Host "Database: localhost:5432" -ForegroundColor Cyan
Write-Host "Redis: localhost:6379" -ForegroundColor Cyan
Write-Host "Prometheus: http://localhost:9090" -ForegroundColor Cyan
Write-Host "Grafana: http://localhost:3001" -ForegroundColor Cyan
Write-Host ""
Write-Host "To view logs: docker-compose logs -f [service-name]" -ForegroundColor Yellow
Write-Host "To stop: docker-compose down" -ForegroundColor Yellow
Write-Host ""
