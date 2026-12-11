# Compila y empaqueta el modulo web de Reviewly.
# Uso: .\compilar.ps1
# Requiere JDK 21 o superior. Maven se descarga solo con el wrapper (mvnw.cmd).

$ErrorActionPreference = "Stop"

if (-not $env:JAVA_HOME) {
    $posible = "C:\Program Files\Android\Android Studio\jbr"
    if (Test-Path $posible) {
        $env:JAVA_HOME = $posible
        Write-Host "JAVA_HOME no estaba definido; se usa $posible"
    }
}

& "$PSScriptRoot\mvnw.cmd" -B clean package -DskipTests
if ($LASTEXITCODE -ne 0) {
    throw "La compilacion fallo."
}

$jar = Get-ChildItem "$PSScriptRoot\target\modulo-web-servlets*.jar" |
    Where-Object { $_.Name -notlike "*.original" } |
    Select-Object -First 1

Write-Host ""
Write-Host "Compilacion correcta: $($jar.FullName)"
Write-Host "Para iniciar el modulo ejecute: .\ejecutar.ps1"
