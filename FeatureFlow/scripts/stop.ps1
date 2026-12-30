$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
try {
    docker compose -f docker-compose.yml -f compose.app.yaml stop
    if ($LASTEXITCODE) {throw 'Check Docker availability and FLOW_DB_PASSWORD in this process.'}
} finally {Pop-Location}
