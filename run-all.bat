@echo off
echo ==========================================================
echo   Starting Parcel Management System (Microservices + UI)
echo ==========================================================

set BASE_DIR=%~dp0

if defined JAVA_HOME (
    set JAVA_EXE="%JAVA_HOME%\bin\java.exe"
) else (
    set JAVA_EXE="java"
)

echo [1/9] Starting Service Registry (Eureka Server :8761)...
start "Eureka-Server" /B %JAVA_EXE% -Xms64m -Xmx256m -jar "%BASE_DIR%backend\service-registry\target\service-registry-1.0.0-SNAPSHOT.jar"
ping 127.0.0.1 -n 6 >nul

echo [2/9] Starting Auth Service (:8081)...
start "Auth-Service" /B %JAVA_EXE% -Xms64m -Xmx256m -jar "%BASE_DIR%backend\auth-service\target\auth-service-1.0.0-SNAPSHOT.jar"

echo [3/9] Starting Customer Service (:8082)...
start "Customer-Service" /B %JAVA_EXE% -Xms64m -Xmx256m -jar "%BASE_DIR%backend\customer-service\target\customer-service-1.0.0-SNAPSHOT.jar"

echo [4/9] Starting Booking Service (:8083)...
start "Booking-Service" /B %JAVA_EXE% -Xms64m -Xmx256m -jar "%BASE_DIR%backend\booking-service\target\booking-service-1.0.0-SNAPSHOT.jar"

echo [5/9] Starting Payment Service (:8084)...
start "Payment-Service" /B %JAVA_EXE% -Xms64m -Xmx256m -jar "%BASE_DIR%backend\payment-service\target\payment-service-1.0.0-SNAPSHOT.jar"

echo [6/9] Starting Tracking Service (:8085)...
start "Tracking-Service" /B %JAVA_EXE% -Xms64m -Xmx256m -jar "%BASE_DIR%backend\tracking-service\target\tracking-service-1.0.0-SNAPSHOT.jar"

echo [7/9] Starting Notification Service (:8086)...
start "Notification-Service" /B %JAVA_EXE% -Xms64m -Xmx256m -jar "%BASE_DIR%backend\notification-service\target\notification-service-1.0.0-SNAPSHOT.jar"

echo [8/9] Starting API Gateway (:8080)...
start "API-Gateway" /B %JAVA_EXE% -Xms64m -Xmx256m -jar "%BASE_DIR%backend\api-gateway\target\api-gateway-1.0.0-SNAPSHOT.jar"

echo [9/9] Starting Angular Frontend (:4200)...
cd /d "%BASE_DIR%frontend"
start "Angular-UI" /B cmd /c "npm start"

echo ==========================================================
echo   All Services Launched in Background!
echo   - Frontend:     http://localhost:4200
echo   - API Gateway:  http://localhost:8080
echo   - Eureka:       http://localhost:8761
echo ==========================================================
