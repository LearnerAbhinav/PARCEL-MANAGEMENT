@echo off
echo ==========================================================
echo   Starting Parcel Management System (Docker)
echo ==========================================================

echo Stopping any running native instances...
taskkill /F /IM java.exe >nul 2>&1

echo Starting Docker containers (this will download dependencies and build images on first run)...
docker-compose up -d --build

echo ==========================================================
echo   All Services Launched in Docker!
echo   Please wait 1-2 minutes for databases and Eureka to initialize.
echo   - Frontend:     http://localhost:4200
echo   - API Gateway:  http://localhost:8088
echo   - Eureka:       http://localhost:8761
echo ==========================================================
