Set-Location $PSScriptRoot
docker compose up -d --wait

function Start-Replica($Id, $Port, $Service) {
    Start-Process powershell -ArgumentList "-NoExit -ExecutionPolicy Bypass -File `"$PSScriptRoot\replica.ps1`" $Id $Port $Service"
}

Start-Replica f1 8081 fibonacci_service_v1
Start-Replica f2 8082 fibonacci_service_v1
Start-Replica g1 8083 fibonacci_service_v2
Start-Replica g2 8084 fibonacci_service_v2