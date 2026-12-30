$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
$project='flowcheck'+[guid]::NewGuid().ToString('N')
$oldPassword=$env:FLOW_DB_PASSWORD
$started=$false
try {
    $memory=(Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory
    "Available MiB: $([math]::Floor($memory/1024))"
    if($memory -lt 735000){throw 'Insufficient memory for simultaneous isolated services'}
    $listeners=[Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners()
    foreach($port in 5173,8080,55432,56379){
        if($listeners.Port -contains $port){throw "Port $port is occupied"}
    }
    $env:FLOW_DB_PASSWORD=[guid]::NewGuid().ToString('N')+[guid]::NewGuid().ToString('N')
    $files=@('-p',$project,'-f','docker-compose.yml','-f','compose.app.yaml','-f','compose.smoke.yaml')
    docker compose @files config -q
    if($LASTEXITCODE){throw 'Invalid smoke configuration'}
    $started=$true
    foreach($name in 'db','redis','backend','frontend'){
        docker compose @files up -d --no-build --wait --wait-timeout 90 $name
        if($LASTEXITCODE){throw "Startup failed for $name"}
    }
    & ./scripts/health-check.ps1
    $proxied=Invoke-RestMethod http://127.0.0.1:5173/actuator/health -TimeoutSec 10
    if($proxied.status -ne 'UP'){throw 'Proxy failed'}
    Write-Output 'Compose smoke passed'
    docker compose @files exec -T db psql -U featureflow -d featureflow -v ON_ERROR_STOP=1 -c "create table restart_probe as select 42 as marker"
    if($LASTEXITCODE){throw "Probe failed"}
    docker compose @files exec -T redis redis-cli SET flow:restart 42
    if($LASTEXITCODE){throw "Redis probe failed"}
    foreach($service in "db","redis","backend"){
        docker compose @files restart $service
        if($LASTEXITCODE){throw "Restart failed"}
        docker compose @files up --wait --no-build --no-recreate -d $service
        if($LASTEXITCODE){throw "Restart recovery failed"}
    }
    & ./scripts/health-check.ps1
    $pg=docker compose @files exec -T db psql -U featureflow -d featureflow -Atc "select marker from restart_probe"
    $cache=docker compose @files exec -T redis redis-cli GET flow:restart
    if($pg -ne "42" -or $cache -ne "42"){throw "Missing restart marker"}
    Write-Output "Restart markers verified"
} finally {
    if($started){docker compose @files down --timeout 15}
    $env:FLOW_DB_PASSWORD=$oldPassword
    Pop-Location
}


