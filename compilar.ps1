# Compila el modulo Reviewly
$ErrorActionPreference = "Stop"
$raiz = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $raiz

$jdk = "C:\Program Files\Android\Android Studio\jbr\bin"
$javac = Join-Path $jdk "javac.exe"

$salida = Join-Path $raiz "bin"
New-Item -ItemType Directory -Force -Path $salida | Out-Null

$fuentes = Get-ChildItem -Path (Join-Path $raiz "src") -Recurse -Filter *.java | ForEach-Object { $_.FullName }
$clasepath = Join-Path $raiz "lib\mysql-connector-j-9.1.0.jar"

& $javac -encoding UTF-8 -cp $clasepath -d $salida $fuentes
if ($LASTEXITCODE -ne 0) { throw "La compilacion fallo." }

Copy-Item (Join-Path $raiz "recursos\config.properties") (Join-Path $salida "config.properties") -Force
Write-Host "Compilacion correcta. Clases en $salida"
