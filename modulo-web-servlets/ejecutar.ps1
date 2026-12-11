# Inicia el modulo web de Reviewly en http://localhost:8080
# Uso: .\ejecutar.ps1
# Opcional: .\ejecutar.ps1 -Puerto 9090
# Antes debe existir la base de datos reviewly y la tabla usuario (sql\usuario.sql).

param(
    [int]$Puerto = 8080
)

$ErrorActionPreference = "Stop"

if (-not $env:JAVA_HOME) {
    $posible = "C:\Program Files\Android\Android Studio\jbr"
    if (Test-Path $posible) {
        $env:JAVA_HOME = $posible
    }
}

$jar = Get-ChildItem "$PSScriptRoot\target\modulo-web-servlets*.jar" -ErrorAction SilentlyContinue |
    Where-Object { $_.Name -notlike "*.original" } |
    Select-Object -First 1

if (-not $jar) {
    throw "No se encontro el archivo .jar. Ejecute primero .\compilar.ps1"
}

Write-Host "Iniciando el modulo web en http://localhost:$Puerto"
Write-Host "Rutas: /usuarios, /usuarios/nuevo, /autenticacion"
Write-Host "Para detener el servidor presione Ctrl+C."
Write-Host ""

# Los mensajes del servidor van a la consola; un aviso no debe cerrar el script.
$ErrorActionPreference = "Continue"

& "$env:JAVA_HOME\bin\java.exe" `
    "-Dpuerto=$Puerto" `
    "-Dwebapp.dir=$PSScriptRoot\src\main\webapp" `
    -jar $jar.FullName
