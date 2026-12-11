$ErrorActionPreference = "Stop"

Write-Host "=== 1. Verificando servicio MySQL ===" -ForegroundColor Cyan
$mysqlService = Get-Service -Name "MySQL*" -ErrorAction SilentlyContinue | Select-Object -First 1
if ($mysqlService -and $mysqlService.Status -ne "Running") {
    Write-Host "Iniciando servicio $($mysqlService.Name)..." -ForegroundColor Yellow
    Start-Service $mysqlService.Name
}

Write-Host "=== 2. Localizando cliente mysql.exe ===" -ForegroundColor Cyan
$mysqlExe = Get-Command mysql -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source
if (-not $mysqlExe) {
    $posibles = @(
        "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe",
        "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe",
        "C:\xampp\mysql\bin\mysql.exe"
    )
    $mysqlExe = $posibles | Where-Object { Test-Path $_ } | Select-Object -First 1
}

if (-not $mysqlExe) {
    Write-Host "No se encontro mysql.exe en rutas estandar. Ejecuta los .sql desde Workbench." -ForegroundColor Red
    exit 1
}

Write-Host "=== 3. Creando usuario y esquema ARTEMURO ===" -ForegroundColor Cyan
$rootPass = Read-Host "Ingresa clave de root de MySQL (deja vacio y presiona Enter si no tiene)"
$passArg = if ([string]::IsNullOrEmpty($rootPass)) { "" } else { "-p$rootPass" }

$sqlCombined = @"
SOURCE database/crear_usuario_artemuro.sql;
SOURCE database/schema.sql;
"@

$sqlCombined | & $mysqlExe -u root $passArg

Write-Host "Base de datos ARTEMURO lista. Abre el proyecto en IntelliJ IDEA y ejecuta 'mvn clean javafx:run'." -ForegroundColor Green
