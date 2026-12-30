$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
try {
    & ./scripts/resource-check.ps1
    if (!$env:FLOW_DB_PASSWORD) {throw 'Supply FLOW_DB_PASSWORD from your secret manager in this process.'}
    $files=@('-f','docker-compose.yml','-f','compose.app.yaml')
    foreach ($service in 'backend','frontend') {
        docker compose @files build $service
        if ($LASTEXITCODE) {throw "Build failed for $service"}
    }
    docker compose @files up -d --no-build
    if ($LASTEXITCODE) {throw 'Compose startup failed'}
    & ./scripts/health-check.ps1
} finally {Pop-Location}
