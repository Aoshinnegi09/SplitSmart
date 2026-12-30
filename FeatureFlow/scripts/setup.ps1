$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
try {
    & ./scripts/resource-check.ps1
    Set-Location frontend
    npm.cmd ci --no-audit --no-fund
    if ($LASTEXITCODE) {throw 'Frontend dependency installation failed'}
    Set-Location ../backend
    .\mvnw.cmd -B compile
    if ($LASTEXITCODE) {throw 'Backend compilation failed'}
} finally { Pop-Location }
