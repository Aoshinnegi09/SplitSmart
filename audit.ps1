$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
Add-Type -AssemblyName System.IO.Compression.FileSystem
$archive=[IO.Compression.ZipFile]::OpenRead("$PWD/backend/target/splitsmart-1.0.0.jar")
try{
 $names=@{}
 foreach($file in $archive.Entries){if($file.FullName -like 'BOOT-INF/lib/*.jar'){$names[$file.Name]=$true}}
}finally{$archive.Dispose()}
$root=(Resolve-Path "$HOME/.m2/repository").Path
$queries=@(Get-ChildItem $root -Recurse -Filter '*.jar' -File | Where-Object {$names.ContainsKey($_.Name)} | ForEach-Object {
 $version=$_.Directory.Name
 $artifact=$_.Directory.Parent.Name
 $group=$_.Directory.Parent.Parent.FullName.Substring($root.Length+1).Replace('\','.').Replace('/','.')
 $names.Remove($_.Name)
 @{package=@{ecosystem='Maven';name=$group+':'+$artifact};version=$version}
})
foreach($name in @($names.Keys)){
 if($name -match '^spring-boot-jarmode-tools-(\d+\.\d+\.\d+)\.jar$'){
   $queries+=@{package=@{ecosystem='Maven';name='org.springframework.boot:spring-boot-jarmode-tools'};version=$Matches[1]}
   $names.Remove($name)
 }
}
Write-Output "Mapped $($queries.Count) runtime artifacts. Unmapped $($names.Count)"
$names.Keys
$body=ConvertTo-Json -Depth 6 -Compress -InputObject @{queries=$queries}
$result=Invoke-RestMethod -Method Post -Uri 'https://api.osv.dev/v1/querybatch' -ContentType 'application/json' -Body $body -TimeoutSec 45
if($result.results.Count -ne $queries.Count){throw 'Incomplete advisory response'}
for($i=0;$i -lt $queries.Count;$i++){
 if($result.results[$i].vulns){Write-Output ($queries[$i].package.name+' '+$queries[$i].version+' '+($result.results[$i].vulns.id -join ','))}
}
Write-Output 'OSV query complete'