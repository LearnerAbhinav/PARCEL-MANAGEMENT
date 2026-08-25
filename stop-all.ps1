# PowerShell script to stop all Parcel Management System background services

$baseDir = Split-Path -Parent $MyInvocation.MyCommand.Definition

if (Test-Path "$baseDir\.services.pid") {
    $pids = (Get-Content "$baseDir\.services.pid").Split(',')
    foreach ($p in $pids) {
        if ($p -and (Get-Process -Id $p -ErrorAction SilentlyContinue)) {
            Stop-Process -Id $p -Force -ErrorAction SilentlyContinue
            Write-Host "Stopped PID: $p" -ForegroundColor Cyan
        }
    }
    Remove-Item "$baseDir\.services.pid" -Force -ErrorAction SilentlyContinue
}

# Stop any lingering Java microservices or Node frontend processes on project ports
$ports = 8761, 8080, 8081, 8082, 8083, 8084, 8085, 8086, 4200
foreach ($port in $ports) {
    $proc = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique
    if ($proc) {
        Stop-Process -Id $proc -Force -ErrorAction SilentlyContinue
        Write-Host "Stopped process on port $port (PID $proc)" -ForegroundColor Yellow
    }
}

Write-Host "All Parcel Management System services stopped." -ForegroundColor Green
