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

Write-Host "Compilando el proyecto..."

# Se invoca cmd.exe para que los avisos que Maven escribe en la salida de error
# no se interpreten como fallos del script: lo que importa es el codigo de salida.
$proceso = Start-Process -FilePath "cmd.exe" `
    -ArgumentList "/c", "mvnw.cmd", "-B", "clean", "package", "-DskipTests" `
    -WorkingDirectory $PSScriptRoot -NoNewWindow -Wait -PassThru

if ($proceso.ExitCode -ne 0) {
    throw "La compilacion fallo con el codigo $($proceso.ExitCode)."
}

$jar = Get-ChildItem "$PSScriptRoot\target\modulo-web-servlets*.jar" |
    Where-Object { $_.Name -notlike "*.original" } |
    Select-Object -First 1

Write-Host ""
Write-Host "Compilacion correcta: $($jar.FullName)"
Write-Host "Para iniciar el modulo ejecute: .\ejecutar.ps1"
