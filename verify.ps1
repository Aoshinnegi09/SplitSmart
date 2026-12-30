param([switch]$Demo,[switch]$Dashboard)
if($Dashboard -and $Demo){throw 'Choose either -Dashboard or -Demo.'}
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
if(!(Test-Path backend/target/splitsmart-1.0.0.jar)){throw 'Build the backend first.'}
if(($Demo -or $Dashboard) -and !(Test-Path frontend/dist/index.html)){throw 'Run npm.cmd run build in frontend first.'}
$listeners=[Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners()
if($listeners | Where-Object Port -in 5544,8181,5175){throw 'Demo ports are in use'}
$bin='C:\Program Files\PostgreSQL\16\bin'
$dir=Join-Path $PWD ('.cache\pg'+[guid]::NewGuid().ToString('N'))
$logs=$dir+'-logs'
New-Item -ItemType Directory -Force $logs | Out-Null
$env:DB_PASSWORD=[guid]::NewGuid().ToString('N')
$env:JWT_KEY=[Convert]::ToBase64String([guid]::NewGuid().ToByteArray()+[guid]::NewGuid().ToByteArray())
$env:DB_URL='jdbc:postgresql://127.0.0.1:5544/postgres'
$env:APP_MODE='local'
$pipeName=[guid]::NewGuid().ToString('N')
$pipe=[IO.Pipes.NamedPipeServerStream]::new($pipeName,[IO.Pipes.PipeDirection]::Out,1,[IO.Pipes.PipeTransmissionMode]::Byte,[IO.Pipes.PipeOptions]::Asynchronous)
try{
 $ready=$pipe.WaitForConnectionAsync()
 $proc=Start-Process "$bin\initdb.exe" -ArgumentList "-D `"$dir`" -U smart --pwfile=\\.\pipe\$pipeName -A scram-sha-256 -E UTF8 --locale=C" -PassThru -WindowStyle Hidden -RedirectStandardError "$logs\init.err"
 if(!$ready.Wait(10000)){throw 'Password pipe failed'}
 $writer=[IO.StreamWriter]::new($pipe)
 $writer.WriteLine($env:DB_PASSWORD)
 $writer.Dispose()
 $proc.WaitForExit()
 $LASTEXITCODE=$proc.ExitCode
}finally{$pipe.Dispose()}
if($LASTEXITCODE){throw 'initdb failed'}
& "$bin\pg_ctl.exe" -D $dir -l "$logs\server.log" -o '-p 5544 -h 127.0.0.1' -w start
if($LASTEXITCODE){throw 'pg starting failed'}
try{
 $api=Start-Process java -ArgumentList '-Xmx256m -jar backend/target/splitsmart-1.0.0.jar --smart.redis=false --management.health.redis.enabled=false --server.address=127.0.0.1' -WindowStyle Hidden -PassThru -RedirectStandardOutput "$logs\api.log" -RedirectStandardError "$logs\err.log"
 $vite=if($Demo -or $Dashboard){'node_modules/vite/bin/vite.js preview --host 127.0.0.1 --port 5175 --strictPort'}else{'node_modules/vite/bin/vite.js --host 127.0.0.1'}
 $ui=Start-Process node -ArgumentList $vite -WorkingDirectory frontend -WindowStyle Hidden -PassThru -RedirectStandardOutput "$logs\ui.log"
 $healthy=$false
 for($i=0;$i -lt 90;$i++){
  if($api.HasExited -or $ui.HasExited){throw 'Application exited'}
  try{
   $health=Invoke-RestMethod http://127.0.0.1:8181/actuator/health -TimeoutSec 3
   if($health.status -eq 'UP'){
    $page=Invoke-WebRequest http://127.0.0.1:5175/ -UseBasicParsing -TimeoutSec 3
    $recovery=Invoke-RestMethod http://127.0.0.1:5175/api/auth/recovery -TimeoutSec 3
    if($page.Content.Contains('id="root"') -and $recovery -is [bool]){$healthy=$true;break}
   }
  }catch{}
  Start-Sleep 1
 }
 if(!$healthy){throw "API, UI or proxy failed readiness. See $logs"}
 Write-Output 'PostgreSQL, API, frontend and API proxy ready.'
 if($Dashboard){node frontend/smoke.mjs --dashboard}elseif($Demo){node frontend/smoke.mjs --demo}else{node frontend/smoke.mjs}
 if($LASTEXITCODE){throw 'Smoke failed'}
}finally{
 if($ui -and !$ui.HasExited){Stop-Process -Id $ui.Id}
 if($api -and !$api.HasExited){Stop-Process -Id $api.Id}
 & "$bin\pg_ctl.exe" -D $dir -m fast -w stop
}
