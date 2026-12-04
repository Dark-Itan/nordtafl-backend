param(
  [string]$BaseUrl = "http://localhost:8080",
  [switch]$SkipDockerReset,
  [switch]$SkipBuild
)

$ErrorActionPreference = "Continue"
$RepoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..\..\..")).Path
$TestingDir = Join-Path $RepoRoot "docs\testing"
$CasesPath = Join-Path $TestingDir "casos\qa-cases.json"
$CollectionPath = Join-Path $TestingDir "NordTafl_QA_Collection.json"
$ResultsPath = Join-Path $TestingDir "reporte\newman-results.json"
$MatrizPath = Join-Path $TestingDir "Matriz_Pruebas_QA.md"
$EnvPath = Join-Path $TestingDir "reporte\qa-env.json"

# Credenciales de prueba (solo entorno local QA)
$QaPassword = "Password123!"
$BcryptHash = '$2a$12$218ThVAD0cGT8044SocOGuIUDjcEXHcF0l1P5cCYKEY6XjQTqtJGy'  # Password123!
$OtpCode = "123456"
$OtpHash = "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92" # sha256(123456)

$User1Id = "11111111-1111-1111-1111-111111111111"
$User2Id = "22222222-2222-2222-2222-222222222222"
$User3Id = "33333333-3333-3333-3333-333333333333"
$User4Id = "44444444-4444-4444-4444-444444444444"
$User1Email = "qa1@nordtafl.test"
$User2Email = "qa2@nordtafl.test"
$User3Email = "qa3@nordtafl.test"
$User4Email = "qa4@nordtafl.test"

function Write-Step($msg) { Write-Host "`n=== $msg ===" -ForegroundColor Cyan }
function Invoke-Psql($sql) {
  $prev = $ErrorActionPreference; $ErrorActionPreference = "Continue"
  $out = docker exec nordtafl-backend-postgres-1 psql -U postgres -d nordtafl -v ON_ERROR_STOP=1 -c $sql 2>&1
  $code = $LASTEXITCODE
  $ErrorActionPreference = $prev
  if ($code -ne 0) { throw "psql falló: $out" }
  return $out
}
function Wait-Http($url, $tries=60, $sleepSec=2) {
  for ($i=0; $i -lt $tries; $i++) {
    try {
      $r = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5
      if ($r.StatusCode -ge 200 -and $r.StatusCode -lt 500) { return $true }
    } catch {
      if ($_.Exception.Response) { return $true } # cualquier respuesta HTTP = server up
    }
    Start-Sleep -Seconds $sleepSec
  }
  throw "Timeout esperando $url"
}
function Post-Json($url, $body, $token=$null) {
  $headers = @{ "Content-Type" = "application/json" }
  if ($token) { $headers["Authorization"] = "Bearer $token" }
  return Invoke-RestMethod -Method Post -Uri $url -Headers $headers -Body ($body | ConvertTo-Json -Depth 10)
}
function Get-Json($url, $token) {
  $headers = @{ "Authorization" = "Bearer $token" }
  return Invoke-RestMethod -Method Get -Uri $url -Headers $headers
}

Set-Location $RepoRoot

if (-not $SkipDockerReset) {
  Write-Step "Reiniciando stack limpio (docker compose down -v)"
  docker compose down -v 2>&1 | Select-Object -Last 5
  if ($SkipBuild) {
    docker compose up -d 2>&1 | Select-Object -Last 10
  } else {
    docker compose up -d --build 2>&1 | Select-Object -Last 15
  }
  if ($LASTEXITCODE -ne 0) { throw "docker compose up falló" }
} else {
  Write-Step "SkipDockerReset: usando stack actual"
}

Write-Step "Esperando backend"
Wait-Http "$BaseUrl/" 90 2
# esperar a que el backend responda con API (no solo el proxy)
for ($i=0; $i -lt 60; $i++) {
  try { $h = Invoke-WebRequest -Uri "$BaseUrl/" -UseBasicParsing -TimeoutSec 5; if ($h.StatusCode -eq 200) { break } } catch {}
  Start-Sleep -Seconds 2
}
Write-Host "Backend UP"

Write-Step "Sembrando datos QA en PostgreSQL"
# Limpiar tablas (orden por FK)
$cleanup = @"
TRUNCATE TABLE
  game.moves, game.games, game.matchmaking_queue, game.elo_ratings,
  profile.preferences, profile.stats,
  auth.otp_codes, auth.refresh_tokens, auth.password_reset_tokens, auth.webauthn_credentials,
  auth.users
RESTART IDENTITY CASCADE;
"@
Invoke-Psql $cleanup | Out-Null

$seedUsers = @"
INSERT INTO auth.users (id, nombre, correo, password_hash, rol, estado, email_verificado, acepto_terminos, created_at, updated_at)
VALUES
('$User1Id','QA Uno','$User1Email','$BcryptHash','JUGADOR','ACTIVO',true,true,now(),now()),
('$User2Id','QA Dos','$User2Email','$BcryptHash','JUGADOR','ACTIVO',true,true,now(),now()),
('$User3Id','QA Tres','$User3Email','$BcryptHash','JUGADOR','ACTIVO',true,true,now(),now()),
('$User4Id','QA Cuatro','$User4Email','$BcryptHash','JUGADOR','ACTIVO',true,true,now(),now()),
('55555555-5555-5555-5555-555555555551','QA Dup','qadup.qa@gmail.com','$BcryptHash','JUGADOR','ACTIVO',true,true,now(),now());
"@
Invoke-Psql $seedUsers | Out-Null

# OTP para CP-06 (eliminar cuenta de user4). El backend busca por correo+proposito, no usado, no expirado.
$seedOtp = @"
INSERT INTO auth.otp_codes (id, user_id, correo, codigo_hash, proposito, intentos, max_intentos, usado, expira_en, created_at)
VALUES ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', '$User4Id', '$User4Email', '$OtpHash', 'eliminar_cuenta', 0, 5, false, now() + interval '10 minutes', now());
"@
Invoke-Psql $seedOtp | Out-Null
Write-Host "Usuarios y OTP sembrados"

Write-Step "Obteniendo tokens por API"
$login1 = Post-Json "$BaseUrl/api/v1/auth/login" @{ correo = $User1Email; password = $QaPassword }
$login2 = Post-Json "$BaseUrl/api/v1/auth/login" @{ correo = $User2Email; password = $QaPassword }
$login3 = Post-Json "$BaseUrl/api/v1/auth/login" @{ correo = $User3Email; password = $QaPassword }
$login4 = Post-Json "$BaseUrl/api/v1/auth/login" @{ correo = $User4Email; password = $QaPassword }
$token1 = $login1.data.accessToken
$refresh1 = $login1.data.refreshToken
$token2 = $login2.data.accessToken
$token3 = $login3.data.accessToken
$token4 = $login4.data.accessToken
Write-Host "Tokens obtenidos"

Write-Step "Creando fixtures de partida"
# Partida de user1 vs BOT (EN_CURSO). Usada para CP-05, CP-13 contexto, CP-19.
$g1 = Post-Json "$BaseUrl/api/v1/games" @{ tableroTamano = 11 } $token1
$gameId = $g1.data.id
Write-Host "game_id=$gameId"

# Partida ESPERANDO sembrada en DB para CP-14 (unirse a propia partida -> SAME_PLAYER)
# CreateGameService crea vs bot EN_CURSO, así que sembramos ESPERANDO directamente.
$waitingGameId = "55555555-5555-5555-5555-555555555555"
$seedWaiting = @"
INSERT INTO game.games (id, jugador_defensor, jugador_atacante, estado, tablero_tamano, turno_actual, tablero, movimientos_total, created_at, updated_at)
VALUES ('$waitingGameId', '$User1Id', NULL, 'ESPERANDO', 11, 'defensor', '[]', 0, now(), now())
ON CONFLICT (id) DO NOTHING;
"@
Invoke-Psql $seedWaiting | Out-Null
Write-Host "waiting_game_id=$waitingGameId"

# Partida EN_CURSO vs bot para CP-15 (user2 intenta mover -> NOT_YOUR_TURN)
$g2 = Post-Json "$BaseUrl/api/v1/games" @{ tableroTamano = 11 } $token1
$gameStartedId = $g2.data.id
Write-Host "game_started_id=$gameStartedId (vs bot, turno defensor)"

# Confirmation token para CP-06 (user4)
$otpVerify = Post-Json "$BaseUrl/api/v1/auth/otp/verify" @{ correo = $User4Email; codigo = $OtpCode; proposito = "ELIMINAR_CUENTA" }
$confirmationToken = $otpVerify.data.accessToken
Write-Host "confirmation_token obtenido: $([bool]$confirmationToken)"

Write-Step "Generando colección Postman"
node (Join-Path $TestingDir "scripts\build-collection.js")
if ($LASTEXITCODE -ne 0) { throw "build-collection.js falló" }

Write-Step "Preparando entorno Newman"
$envObj = @{
  name = "NordTafl QA Local"
  values = @(
    @{ key="baseUrl"; value=$BaseUrl; enabled=$true },
    @{ key="qa_password"; value=$QaPassword; enabled=$true },
    @{ key="user1_email"; value=$User1Email; enabled=$true },
    @{ key="user2_email"; value=$User2Email; enabled=$true },
    @{ key="user3_email"; value=$User3Email; enabled=$true },
    @{ key="user4_email"; value=$User4Email; enabled=$true },
    @{ key="token_user1"; value=$token1; enabled=$true },
    @{ key="token_user2"; value=$token2; enabled=$true },
    @{ key="token_user3"; value=$token3; enabled=$true },
    @{ key="token_user4"; value=$token4; enabled=$true },
    @{ key="refresh_user1"; value=$refresh1; enabled=$true },
    @{ key="confirmation_token"; value=$confirmationToken; enabled=$true },
    @{ key="game_id"; value=$gameId; enabled=$true },
    @{ key="game_started_id"; value=$gameStartedId; enabled=$true },
    @{ key="waiting_game_id"; value=$waitingGameId; enabled=$true }
  )
}
$envObj | ConvertTo-Json -Depth 10 | Set-Content $EnvPath -Encoding UTF8

Write-Step "Ejecutando Newman"
New-Item -ItemType Directory -Force -Path (Join-Path $TestingDir "reporte") | Out-Null
$newman = Get-Command newman -ErrorAction SilentlyContinue
if (-not $newman) { throw "newman no está instalado. Instala con: npm i -g newman" }
# No --bail: queremos todos los resultados aunque fallen
& newman run $CollectionPath -e $EnvPath --reporters "cli,json" --reporter-json-export $ResultsPath --timeout-request 15000
$newmanExit = $LASTEXITCODE
Write-Host "Newman exit code: $newmanExit"

Write-Step "Generando matriz de pruebas"
node (Join-Path $TestingDir "scripts\generar-matriz.js") $ResultsPath $CasesPath $MatrizPath
if ($LASTEXITCODE -ne 0) { Write-Warning "No se pudo generar matriz automática" }

Write-Step "Resumen"
if (Test-Path $ResultsPath) {
  $r = Get-Content $ResultsPath -Raw | ConvertFrom-Json
  $stats = $r.run.stats
  Write-Host "Assertions: $($stats.assertions.total) total, $($stats.assertions.failed) failed"
  Write-Host "Requests:   $($stats.requests.total) total, $($stats.requests.failed) failed"
}
Write-Host "Resultados: $ResultsPath"
Write-Host "Matriz:     $MatrizPath"
Write-Host "Evidencias: $(Join-Path $TestingDir 'evidencias') (pegar CP-XX.png)"
exit $newmanExit
