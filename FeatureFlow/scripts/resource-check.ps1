$ErrorActionPreference = 'Stop'
$os = Get-CimInstance Win32_OperatingSystem
$drive = Get-Item $PSScriptRoot
"Free RAM MiB: $([math]::Floor($os.FreePhysicalMemory / 1024))"
"Free disk GiB: $([math]::Floor($drive.PSDrive.Free / 1GB))"
$listeners = [Net.NetworkInformation.IPGlobalProperties]::GetIPGlobalProperties().GetActiveTcpListeners()
foreach ($port in 5173,8080,55432,56379) {
    "Port $port in use: $($listeners.Port -contains $port)"
}
java -version
node --version
docker --version
docker ps --format '{{.Names}}'
if ($LASTEXITCODE) { Write-Warning 'Docker Engine unavailable' }
Push-Location "$PSScriptRoot/../backend"
try { .\mvnw.cmd --version } finally { Pop-Location }
