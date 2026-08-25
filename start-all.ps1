# PowerShell runner for all backend services & frontend
$baseDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
$javawExe = "C:\Program Files\Java\jdk-23\bin\javaw.exe"

$services = @(
    @{ Name = "service-registry"; Port = 8761; Jar = "$baseDir\backend\service-registry\target\service-registry-1.0.0-SNAPSHOT.jar" },
    @{ Name = "auth-service"; Port = 8081; Jar = "$baseDir\backend\auth-service\target\auth-service-1.0.0-SNAPSHOT.jar" },
    @{ Name = "customer-service"; Port = 8082; Jar = "$baseDir\backend\customer-service\target\customer-service-1.0.0-SNAPSHOT.jar" },
    @{ Name = "booking-service"; Port = 8083; Jar = "$baseDir\backend\booking-service\target\booking-service-1.0.0-SNAPSHOT.jar" },
    @{ Name = "payment-service"; Port = 8084; Jar = "$baseDir\backend\payment-service\target\payment-service-1.0.0-SNAPSHOT.jar" },
    @{ Name = "tracking-service"; Port = 8085; Jar = "$baseDir\backend\tracking-service\target\tracking-service-1.0.0-SNAPSHOT.jar" },
    @{ Name = "notification-service"; Port = 8086; Jar = "$baseDir\backend\notification-service\target\notification-service-1.0.0-SNAPSHOT.jar" },
    @{ Name = "api-gateway"; Port = 8088; Jar = "$baseDir\backend\api-gateway\target\api-gateway-1.0.0-SNAPSHOT.jar" }
)

foreach ($s in $services) {
    $conn = Get-NetTCPConnection -LocalPort $s.Port -State Listen -ErrorAction SilentlyContinue
    if (-not $conn) {
        Write-Host "Starting $($s.Name) on port $($s.Port)..." -ForegroundColor Yellow
        Start-Process -FilePath $javawExe -ArgumentList @("-Xms64m", "-Xmx256m", "-jar", $s.Jar)
        Start-Sleep -Seconds 3
    } else {
        Write-Host "$($s.Name) already running on port $($s.Port) (PID $($conn.OwningProcess))" -ForegroundColor Green
    }
}

# Start Frontend if not listening on 4200
$feConn = Get-NetTCPConnection -LocalPort 4200 -State Listen -ErrorAction SilentlyContinue
if (-not $feConn) {
    Write-Host "Starting Angular Frontend on port 4200..." -ForegroundColor Yellow
    Set-Location -Path "$baseDir\frontend"
    Start-Process cmd -ArgumentList @("/c", "start", "cmd", "/k", "npm start")
} else {
    Write-Host "Angular Frontend already running on port 4200 (PID $($feConn.OwningProcess))" -ForegroundColor Green
}

Write-Host "`nAll services active." -ForegroundColor Cyan
