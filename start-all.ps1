# ============================================================================
#  Parcel Management System - hardened local launcher
#  Starts the Eureka service-registry FIRST, waits until it is actually
#  listening, THEN starts the business services + API gateway, and finally
#  the Angular frontend. Each service's output is captured under .\logs\.
#
#  Why this exists: the previous version launched all 8 services at once with
#  no ordering and no log capture, so if the registry (8761) was not up first,
#  every other service looped on "Connection refused" to Eureka (see the old
#  api-gw.log) and there was no registry log to diagnose from.
#
#  Local mode uses embedded H2 (see each application.yml) - no MySQL required.
#  Run from a normal PowerShell window:
#      powershell -ExecutionPolicy Bypass -File .\start-all.ps1
# ============================================================================

$ErrorActionPreference = 'Stop'
$baseDir = Split-Path -Parent $MyInvocation.MyCommand.Definition
$logDir  = Join-Path $baseDir 'logs'
New-Item -ItemType Directory -Force -Path $logDir | Out-Null

# --- Locate a Java 17+ runtime (Spring Boot 3.3.x requires 17+) --------------
# Prefer javaw.exe: it has no console window (GUI subsystem), so services run
# fully detached and survive closing this window, while stdout/stderr are still
# captured through the redirected handles below.
$javaExe = "C:\Program Files\Java\jdk-23\bin\javaw.exe"
if (-not (Test-Path $javaExe)) {
    $cmd = Get-Command javaw -ErrorAction SilentlyContinue
    if (-not $cmd) { $cmd = Get-Command java -ErrorAction SilentlyContinue }
    if ($cmd) {
        $javaExe = $cmd.Source
    } else {
        Write-Host "ERROR: No Java runtime found. Install JDK 17+ or edit `$javaExe in this script." -ForegroundColor Red
        exit 1
    }
}
Write-Host "Using Java: $javaExe" -ForegroundColor DarkGray

# --- Helpers ----------------------------------------------------------------
function Test-PortOpen {
    param([int]$Port)
    try {
        $client = New-Object System.Net.Sockets.TcpClient
        $iar = $client.BeginConnect('127.0.0.1', $Port, $null, $null)
        $ok  = $iar.AsyncWaitHandle.WaitOne(400)
        if ($ok -and $client.Connected) { $client.EndConnect($iar); $client.Close(); return $true }
        $client.Close(); return $false
    } catch { return $false }
}

function Wait-Port {
    param([int]$Port, [string]$Name, [int]$TimeoutSec = 120)
    Write-Host ("Waiting for {0} (port {1}) " -f $Name, $Port) -NoNewline -ForegroundColor DarkYellow
    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    while ($sw.Elapsed.TotalSeconds -lt $TimeoutSec) {
        if (Test-PortOpen -Port $Port) { Write-Host " UP" -ForegroundColor Green; return $true }
        Start-Sleep -Seconds 1
        Write-Host "." -NoNewline -ForegroundColor DarkYellow
    }
    Write-Host " TIMEOUT after ${TimeoutSec}s" -ForegroundColor Red
    return $false
}

function Start-Backend {
    param([string]$Name, [int]$Port, [string]$Jar)

    if (Test-PortOpen -Port $Port) {
        Write-Host ("{0} already running on port {1}" -f $Name, $Port) -ForegroundColor Green
        return $true
    }
    if (-not (Test-Path $Jar)) {
        Write-Host ("MISSING JAR for {0}:" -f $Name) -ForegroundColor Red
        Write-Host ("    {0}" -f $Jar) -ForegroundColor Red
        Write-Host "    Build first:  cd backend ;  .\mvnw.cmd -q -DskipTests clean package" -ForegroundColor Red
        return $false
    }
    $outLog = Join-Path $logDir ("{0}.log"     -f $Name)
    $errLog = Join-Path $logDir ("{0}.err.log" -f $Name)
    Write-Host ("Starting {0} on port {1}  (log: logs\{0}.log)" -f $Name, $Port) -ForegroundColor Yellow
    Start-Process -FilePath $javaExe `
        -ArgumentList @('-Xms64m', '-Xmx256m', '-jar', $Jar) `
        -RedirectStandardOutput $outLog `
        -RedirectStandardError  $errLog | Out-Null
    return $true
}

# --- 1) Service registry FIRST, then gate on it -----------------------------
$registryJar = "$baseDir\backend\service-registry\target\service-registry-1.0.0-SNAPSHOT.jar"
Start-Backend -Name 'service-registry' -Port 8761 -Jar $registryJar | Out-Null
if (-not (Wait-Port -Port 8761 -Name 'service-registry' -TimeoutSec 120)) {
    Write-Host "Eureka registry never came up. Check logs\service-registry.log / .err.log. Aborting." -ForegroundColor Red
    exit 1
}

# --- 2) Business services + API gateway -------------------------------------
$services = @(
    @{ Name = 'auth-service';         Port = 8081 },
    @{ Name = 'customer-service';     Port = 8082 },
    @{ Name = 'booking-service';      Port = 8083 },
    @{ Name = 'payment-service';      Port = 8084 },
    @{ Name = 'tracking-service';     Port = 8085 },
    @{ Name = 'notification-service'; Port = 8086 },
    @{ Name = 'api-gateway';          Port = 8088 }
)
foreach ($s in $services) {
    $jar = "$baseDir\backend\$($s.Name)\target\$($s.Name)-1.0.0-SNAPSHOT.jar"
    Start-Backend -Name $s.Name -Port $s.Port -Jar $jar | Out-Null
}
Wait-Port -Port 8088 -Name 'api-gateway' -TimeoutSec 120 | Out-Null

# --- 3) Angular frontend ----------------------------------------------------
if (-not (Test-PortOpen -Port 4200)) {
    Write-Host "Starting Angular frontend on port 4200..." -ForegroundColor Yellow
    Start-Process cmd -ArgumentList @('/c', 'start', 'cmd', '/k', 'npm start') -WorkingDirectory "$baseDir\frontend"
} else {
    Write-Host "Angular frontend already running on port 4200" -ForegroundColor Green
}

Write-Host ""
Write-Host "All services launched." -ForegroundColor Cyan
Write-Host "  Eureka dashboard : http://localhost:8761" -ForegroundColor Cyan
Write-Host "  API gateway      : http://localhost:8088" -ForegroundColor Cyan
Write-Host "  Frontend UI      : http://localhost:4200" -ForegroundColor Cyan
Write-Host "  Per-service logs : .\logs\<service>.log" -ForegroundColor Cyan
Write-Host ""
Write-Host "Tip: the frontend needs ~20-40s to compile before http://localhost:4200 responds." -ForegroundColor DarkGray
