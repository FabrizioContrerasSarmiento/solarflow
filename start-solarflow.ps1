# ==========================================
# SolarFlow - Start Development Environment
# ==========================================

$ROOT = $PSScriptRoot

Write-Host ""
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host "        SOLARFLOW - STARTING" -ForegroundColor Cyan
Write-Host "==========================================" -ForegroundColor Cyan
Write-Host ""

# 1. PostgreSQL
Write-Host "[1/3] Starting PostgreSQL..." -ForegroundColor Yellow

Set-Location $ROOT
docker compose up -d

if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Could not start Docker/PostgreSQL." -ForegroundColor Red
    exit 1
}

Write-Host "PostgreSQL started." -ForegroundColor Green

# 2. Spring Boot
Write-Host ""
Write-Host "[2/3] Starting Spring Boot..." -ForegroundColor Yellow

Start-Process powershell -ArgumentList @(
    "-NoExit",
    "-Command",
    "Set-Location '$ROOT\backend'; .\mvnw.cmd spring-boot:run '-Dspring-boot.run.jvmArguments=-Duser.timezone=UTC'"
)

Write-Host "Spring Boot terminal opened." -ForegroundColor Green

# 3. Next.js
Write-Host ""
Write-Host "[3/3] Starting Next.js..." -ForegroundColor Yellow

Start-Process powershell -ArgumentList @(
    "-NoExit",
    "-Command",
    "Set-Location '$ROOT\frontend'; npm run dev"
)

Write-Host "Next.js terminal opened." -ForegroundColor Green

# 4. Open browser
Write-Host ""
Write-Host "Waiting a few seconds before opening SolarFlow..." -ForegroundColor Yellow

Start-Sleep -Seconds 5

Start-Process "http://localhost:3000"

Write-Host ""
Write-Host "==========================================" -ForegroundColor Green
Write-Host "       SOLARFLOW STARTED" -ForegroundColor Green
Write-Host "==========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Frontend: http://localhost:3000"
Write-Host "Backend:  http://localhost:8080"
Write-Host "Database: localhost:5432"
Write-Host ""

# .\start-solarflow.ps1