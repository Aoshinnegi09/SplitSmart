param([switch]$Browser)
$ErrorActionPreference='Stop'
function Assert-FlowSuccess {
    if ($LASTEXITCODE -ne 0) { throw "Command failed with exit code $LASTEXITCODE" }
}
Push-Location (Join-Path $PSScriptRoot '..')
$oldOptions=$env:MAVEN_OPTS
try {
    & ./scripts/resource-check.ps1
    $env:MAVEN_OPTS='-Xmx144m -XX:ActiveProcessorCount=2'
    Set-Location frontend
    npm.cmd ci --no-audit --no-fund
    Assert-FlowSuccess
    npm.cmd run build
    Assert-FlowSuccess
    npm.cmd test -- --maxWorkers=1
    Assert-FlowSuccess
    if ($Browser) {node smoke.mjs; Assert-FlowSuccess}
    Set-Location ../backend
    node --test ../sdk/javascript/client.test.mjs ../sdk/javascript/offline.test.mjs
    Assert-FlowSuccess
    .\mvnw.cmd -f ../sdk/java/pom.xml test
    Assert-FlowSuccess
    if ($Browser) { .\mvnw.cmd '-Dflow.browser=true' test }
    else { .\mvnw.cmd test }
    Assert-FlowSuccess
} finally {
    $env:MAVEN_OPTS=$oldOptions
    Pop-Location
}

