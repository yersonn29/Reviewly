# Ejecuta el modulo Reviewly
$ErrorActionPreference = "Stop"
$raiz = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $raiz

$jdk = "C:\Program Files\Android\Android Studio\jbr\bin"
$java = Join-Path $jdk "java.exe"

$clasepath = (Join-Path $raiz "bin") + ";" + (Join-Path $raiz "lib\mysql-connector-j-9.1.0.jar")
chcp 65001 > $null

& $java "-Dfile.encoding=UTF-8" -cp $clasepath com.reviewly.principal.Aplicacion
