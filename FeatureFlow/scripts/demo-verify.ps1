$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
$previous=$env:FLOW_STORE_TEST
$opts=$env:MAVEN_OPTS
try {
    & ./scripts/resource-check.ps1
    function Assert-FlowDemoCapacity {
        if ((Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory -lt 1480000) {throw 'Insufficient free RAM for the integrated store test'}
    }
    Assert-FlowDemoCapacity
    $env:MAVEN_OPTS='-Xmx144m -XX:ActiveProcessorCount=2'
    Set-Location backend
    .\mvnw.cmd -f ../sdk/java/pom.xml install
    if ($LASTEXITCODE) {throw 'Java SDK failed'}
    .\mvnw.cmd -f ../examples/spring-boot-demo/pom.xml package
    if ($LASTEXITCODE) {throw 'Store package failed'}
    Set-Location ../examples/react-demo
    ..\..\frontend\node_modules\.bin\vite.cmd build
    if ($LASTEXITCODE) {throw 'Store bundle failed'}
    Set-Location ../../frontend
    npm.cmd run build
    if ($LASTEXITCODE) {throw 'Console build failed'}
    Assert-FlowDemoCapacity
    Set-Location ../backend
    $env:FLOW_STORE_TEST='1'
    .\mvnw.cmd '-Dflow.browser=true' '-Dflow.crash=true' '-Dflow.bench=true' verify
    if ($LASTEXITCODE) {throw 'Integration verification failed'}
} finally {
    $env:FLOW_STORE_TEST=$previous
    $env:MAVEN_OPTS=$opts
    Pop-Location
}
