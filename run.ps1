$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

# 1. Verificar que existe el .env
$envFile = Join-Path $PSScriptRoot ".env"
if (-not (Test-Path $envFile)) {
    Write-Host "ERROR: No se encontro el archivo .env en $envFile" -ForegroundColor Red
    exit 1
}

# 2. Cargar variables del .env en el proceso actual
Write-Host "Cargando variables del .env..." -ForegroundColor Cyan
Get-Content $envFile -Encoding UTF8 | ForEach-Object {
    $line = $_.Trim()
    if ($line -eq "" -or $line.StartsWith("#")) { return }

    if ($line -match "^([^=]+)=(.*)$") {
        $key = $matches[1].Trim()
        $value = $matches[2].Trim()
        # Quitar comillas si las tiene
        $value = $value -replace '^"(.*)"$', '$1' -replace "^'(.*)'$", '$1'

        [System.Environment]::SetEnvironmentVariable($key, $value, "Process")
        Write-Host "  $key cargada" -ForegroundColor DarkGray
    }
}

Write-Host "Variables cargadas correctamente." -ForegroundColor Green
Write-Host ""

# 3. Arrancar el backend (Gradle heredará las variables automáticamente)
Write-Host "Arrancando NordTafl Backend..." -ForegroundColor Cyan
& "$PSScriptRoot\gradlew.bat" bootRun