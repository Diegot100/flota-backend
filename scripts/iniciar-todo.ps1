$raiz = Split-Path -Parent $PSScriptRoot
$servicios = @("usuarios-service", "auth-service", "clientes-service", "conductores-service", "vehiculos-service", "catalogo-service", "mantenciones-service", "viajes-service", "facturacion-service", "reportes-service", "gateway")

foreach ($s in $servicios) {
    $carpeta = Join-Path $raiz "$s\target"
    $jar = $null
    if (Test-Path $carpeta) {
        $jar = Get-ChildItem -Path $carpeta -Filter "$s-*.jar" | Select-Object -First 1
    }
    if (-not $jar) {
        Write-Host "No se encontro el jar de $s. Ejecuta primero: mvn clean package -DskipTests" -ForegroundColor Red
        continue
    }
    $comando = "`$Host.UI.RawUI.WindowTitle = '$s'; java -jar '$($jar.FullName)'"
    Start-Process powershell -ArgumentList "-NoExit", "-Command", $comando
    Write-Host "Iniciando $s"
    Start-Sleep -Seconds 6
}
