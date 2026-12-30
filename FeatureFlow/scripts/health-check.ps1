$ErrorActionPreference='Stop'
for ($attempt=1;$attempt -le 30;$attempt++) {
    try {
        $health=Invoke-RestMethod http://127.0.0.1:8080/actuator/health -TimeoutSec 3
        $ui=Invoke-WebRequest http://127.0.0.1:5173 -UseBasicParsing -TimeoutSec 3
        if ($health.status -eq 'UP' -and $ui.StatusCode -eq 200) {
            Write-Output 'FeatureFlow ready at http://127.0.0.1:5173'
            return
        }
    } catch { if ($attempt -eq 30) { throw 'FeatureFlow did not become ready. Inspect docker compose ps.' } }
    Start-Sleep -Seconds 2
}
throw 'FeatureFlow dependency status is down.'
