# Inicia la API de Reviewly en http://localhost:8081
# Uso: .\ejecutar.ps1
# Antes debe existir la base de datos reviewly y el usuario configurado en application.properties.

$ErrorActionPreference = "Stop"

if (-not $env:JAVA_HOME) {
    $posible = "C:\Program Files\Android\Android Studio\jbr"
    if (Test-Path $posible) {
        $env:JAVA_HOME = $posible
    }
}

$jar = Get-ChildItem "$PSScriptRoot\target\api-reviewly-*.jar" -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -notlike "*.original" } |
    Select-Object -First 1

if (-not $jar) {
    throw "No se encontro el archivo .jar. Ejecute primero .\compilar.ps1"
}

Write-Host "Iniciando API Reviewly con $($jar.Name)..."
Write-Host "Documentacion de los servicios en el README.md del proyecto."
& "$env:JAVA_HOME\bin\java.exe" -jar $jar.FullName
