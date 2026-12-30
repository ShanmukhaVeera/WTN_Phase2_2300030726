# Starts the EstateHub React + Vite frontend on http://localhost:5173
$ErrorActionPreference = "Stop"

$frontend = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $frontend

if (-not (Test-Path (Join-Path $frontend "node_modules"))) {
    Write-Host "Installing frontend dependencies..." -ForegroundColor Cyan
    npm install
}

Write-Host "Starting Vite dev server at http://localhost:5173 ..." -ForegroundColor Green
npm run dev
