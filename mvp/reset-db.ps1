# IT3120 - Reset PostgreSQL Docker volume to clean schema + seed data (V1 + V2)
$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$ComposeFile = Join-Path $PSScriptRoot "docker-compose.yml"

if (-not (Test-Path $ComposeFile)) {
    Write-Host "[LOI] Khong tim thay file: $ComposeFile" -ForegroundColor Red
    exit 1
}

Write-Host "==> Kiem tra trang thai Docker Desktop..." -ForegroundColor Cyan
$prevPref = $ErrorActionPreference
$ErrorActionPreference = "Continue"
docker info *> $null
$dockerExit = $LASTEXITCODE
$ErrorActionPreference = $prevPref

if ($dockerExit -ne 0) {
    Write-Host "[LOI] Docker Desktop chua duoc khoi dong." -ForegroundColor Red
    Write-Host "      Hay mo Docker Desktop, cho bieu tuong ca voi dung yen roi chay lai lenh nay." -ForegroundColor Yellow
    exit 1
}

Write-Host "==> Xoa container & du lieu PostgreSQL cu (docker compose down -v)..." -ForegroundColor Cyan
docker compose -f $ComposeFile down -v
if ($LASTEXITCODE -ne 0) {
    Write-Host "[LOI] Khong the xoa volume Docker PostgreSQL." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host "==> Khoi dong lai PostgreSQL 16 va cho trang thai healthy..." -ForegroundColor Cyan
docker compose -f $ComposeFile up -d --wait postgres
if ($LASTEXITCODE -ne 0) {
    Write-Host "[LOI] Khoi dong PostgreSQL that bai." -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host ""
Write-Host "[THANH CONG] PostgreSQL 16 da san sang tai localhost:5433 (DB: it3120_registration)." -ForegroundColor Green
Write-Host "             Buoc tiep theo: Chay Backend de Flyway tu dong nap V1 (schema) + V2 (seed data):" -ForegroundColor White
Write-Host "               cd mvp/backend" -ForegroundColor Gray
Write-Host "               .\mvnw.cmd spring-boot:run    (hoac .\mvnw.cmd test)" -ForegroundColor Gray
