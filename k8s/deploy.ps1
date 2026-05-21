# Kubernetes Deployment Script for Windows PowerShell

Write-Host "========================================" -ForegroundColor Green
Write-Host "  Personal Finance Platform - K8s Deploy" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

# Check if kubectl is installed
Write-Host "Checking prerequisites..." -ForegroundColor Yellow
if (-not (Get-Command kubectl -ErrorAction SilentlyContinue)) {
    Write-Host "Error: kubectl is not installed" -ForegroundColor Red
    exit 1
}

# Create namespace
Write-Host ""
Write-Host "Creating namespace..." -ForegroundColor Cyan
kubectl apply -f k8s/namespace.yaml

# Apply ConfigMaps and Secrets
Write-Host ""
Write-Host "Applying ConfigMaps and Secrets..." -ForegroundColor Cyan
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secrets.yaml

# Deploy PostgreSQL
Write-Host ""
Write-Host "Deploying PostgreSQL..." -ForegroundColor Cyan
kubectl apply -f k8s/postgres-deployment.yaml

# Wait for PostgreSQL to be ready
Write-Host ""
Write-Host "Waiting for PostgreSQL to be ready..." -ForegroundColor Yellow
kubectl wait --for=condition=ready pod -l app=postgres -n fintech-platform --timeout=300s

# Deploy Redis
Write-Host ""
Write-Host "Deploying Redis..." -ForegroundColor Cyan
kubectl apply -f k8s/redis-deployment.yaml

# Wait for Redis to be ready
Write-Host ""
Write-Host "Waiting for Redis to be ready..." -ForegroundColor Yellow
kubectl wait --for=condition=ready pod -l app=redis -n fintech-platform --timeout=120s

# Deploy Backend
Write-Host ""
Write-Host "Deploying Backend application..." -ForegroundColor Cyan
kubectl apply -f k8s/backend-deployment.yaml

# Wait for Backend to be ready
Write-Host ""
Write-Host "Waiting for Backend to be ready..." -ForegroundColor Yellow
kubectl wait --for=condition=ready pod -l app=backend -n fintech-platform --timeout=300s

# Deploy Frontend
Write-Host ""
Write-Host "Deploying Frontend application..." -ForegroundColor Cyan
kubectl apply -f k8s/frontend-deployment.yaml

# Deploy Ingress
Write-Host ""
Write-Host "Deploying Ingress..." -ForegroundColor Cyan
kubectl apply -f k8s/ingress.yaml

# Show deployment status
Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  Deployment Status" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

kubectl get all -n fintech-platform

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "  Deployment Complete!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

# Get service URLs
Write-Host "Service URLs:" -ForegroundColor Cyan
Write-Host ""

$FRONTEND_IP = kubectl get svc frontend-service -n fintech-platform -o jsonpath='{.status.loadBalancer.ingress[0].ip}'
if ($FRONTEND_IP) {
    Write-Host "Frontend: http://$FRONTEND_IP" -ForegroundColor Green
} else {
    Write-Host "Frontend: Pending LoadBalancer IP..." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Useful Commands:" -ForegroundColor Cyan
Write-Host "  View pods:       kubectl get pods -n fintech-platform" -ForegroundColor White
Write-Host "  View services:   kubectl get svc -n fintech-platform" -ForegroundColor White
Write-Host "  View logs:       kubectl logs -f <pod-name> -n fintech-platform" -ForegroundColor White
Write-Host "  Describe pod:    kubectl describe pod <pod-name> -n fintech-platform" -ForegroundColor White
Write-Host "  Delete all:      kubectl delete namespace fintech-platform" -ForegroundColor White
Write-Host ""
