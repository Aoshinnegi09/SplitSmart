param([switch]$Standard)
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
Add-Type -AssemblyName Microsoft.VisualBasic
function Show-SplitMemory {
 Write-Output ("Available MiB "+[int]((New-Object Microsoft.VisualBasic.Devices.ComputerInfo).AvailablePhysicalMemory/1MB))
}
Show-SplitMemory
if([Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners() | Where-Object Port -in 5175,8181){throw 'Ports busy'}
$env:COMPOSE_PROJECT_NAME='sscheck'+[guid]::NewGuid().ToString('N').Substring(0,8)
$env:COMPOSE_FILE=if($Standard){'compose.yaml'}else{'compose.yaml;compose.local.yaml'}
$env:COMPOSE_PARALLEL_LIMIT='1'
$env:DB_PASSWORD=[guid]::NewGuid().ToString('N')
$env:JWT_KEY=[Convert]::ToBase64String([guid]::NewGuid().ToByteArray()+[guid]::NewGuid().ToByteArray())
function Invoke-SplitCompose {
 & docker compose @args
 if($LASTEXITCODE){throw 'Compose command failed'}
}
function Wait-SplitHealth {
 for($i=0;$i -lt 100;$i++){
  try{if((Invoke-RestMethod 'http://127.0.0.1:8181/actuator/health' -TimeoutSec 3).status -eq 'UP'){return}}catch{}
  Start-Sleep 1
 }
 throw 'API unavailable'
}
try{
 Invoke-SplitCompose build backend
 Show-SplitMemory
 Invoke-SplitCompose build frontend
 Invoke-SplitCompose up -d --no-build --wait --wait-timeout 150
 Wait-SplitHealth
 Invoke-SplitCompose ps --format '{{.Service}} {{.Health}} {{.State}}'
 foreach($service in 'backend','frontend'){
  $uid=Invoke-SplitCompose exec -T $service id -u
  if([int]$uid -eq 0){throw 'Root container'}
  Write-Output "$service uid $uid"
 }
 Show-SplitMemory
 node frontend/reliability.mjs
 if($LASTEXITCODE){throw 'API reliability checks failed'}
 Show-SplitMemory
 node frontend/smoke.mjs
 if($LASTEXITCODE){throw 'Browser checks failed'}
}finally{
 Invoke-SplitCompose stop
}