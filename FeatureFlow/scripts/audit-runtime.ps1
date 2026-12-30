$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/.."
try{
 Add-Type -AssemblyName System.IO.Compression.FileSystem
 $archive=[IO.Compression.ZipFile]::OpenRead((Resolve-Path backend/target/featureflow-1.0.0.jar))
 $coordinates=@{}
 $reportFile='backend/target/surefire-reports/TEST-flow.ApiTest.xml'
 if(Test-Path $reportFile){
   $doc=[xml](Get-Content -Raw $reportFile)
   foreach($property in $doc.testsuite.properties.property){
     if($property.name -notin 'surefire.test.class.path','java.class.path'){continue}
     foreach($path in ($property.value -split [IO.Path]::PathSeparator)){
       $parts=(($path.Replace('\','/') -split '/repository/')[-1]).Split('/')
       if($parts.Count -lt 5 -or !$path.EndsWith('.jar') -or $path.Replace('\','/') -notlike '*/repository/*'){continue}
       $group=$parts[0..($parts.Count-4)] -join '.'
       if($group -notmatch '^(org|com|io|net|jakarta|tools|ch|commons|javax|biz|redis|software)[.\-]'){continue}
       $coordinates[$parts[-1]]=@{package=@{ecosystem='Maven';name=($group+':'+$parts[-3])};version=$parts[-2]}
     }
   }
 }
 $queries=@()
 $missing=@()
 try{
  foreach($jar in $archive.Entries){
   if($jar.FullName -notlike 'BOOT-INF/lib/*.jar'){continue}
   if($jar.Name -match '^spring-boot-jarmode-tools-([0-9.]+)\.jar$'){
     $queries+=@{package=@{ecosystem='Maven';name='org.springframework.boot:spring-boot-jarmode-tools'};version=$Matches[1]}
     continue
   }
   if($coordinates.ContainsKey($jar.Name)){$queries+=$coordinates[$jar.Name];continue}
   $inputStream=$jar.Open()
   $memory=New-Object IO.MemoryStream
   try{
    $inputStream.CopyTo($memory)
    $memory.Position=0
    $lib=[IO.Compression.ZipArchive]::new($memory,[IO.Compression.ZipArchiveMode]::Read)
    try{
     $found=$false
     foreach($prop in $lib.Entries){
      if($prop.FullName -notlike 'META-INF/maven/*/*/pom.properties'){continue}
      $reader=[IO.StreamReader]::new($prop.Open())
      try{$lines=$reader.ReadToEnd() -split '\r?\n'}finally{$reader.Dispose()}
      $p=@{}
      foreach($line in $lines){if($line -match '^(groupId|artifactId|version)=([a-zA-Z0-9._+-]+)$'){$p[$Matches[1]]=$Matches[2]}}
      if(!$p.version -or !$p.groupId -or !$p.artifactId){continue}
      if($p.groupId -notmatch '^(org|com|io|net|jakarta|tools|ch|commons|aopalliance|javax|biz|redis|software|classworlds)[.\-]'){continue}
      $queries+=@{package=@{ecosystem='Maven';name=($p.groupId+':'+$p.artifactId)};version=$p.version}
      $found=$true
     }
     if(!$found){$missing+=$jar.Name}
    }finally{$lib.Dispose()}
   }finally{$memory.Dispose();$inputStream.Dispose()}
  }
 }finally{$archive.Dispose()}
 "Public coordinates found: $($queries.Count). Jars without eligible metadata: $($missing.Count)"
 if($missing.Count -gt 0){$missing|Select-Object -First 12}
 if(!$queries.Count){throw 'No dependencies found'}
 $payload=@{queries=$queries}|ConvertTo-Json -Depth 5 -Compress
 $report=Invoke-RestMethod -Method Post -Uri 'https://api.osv.dev/v1/querybatch' -ContentType 'application/json' -Body $payload -TimeoutSec 40
 if($report.results.Count -ne $queries.Count){throw 'Incomplete OSV response'}
 $findings=@()
 for($i=0;$i -lt $queries.Count;$i++){
  foreach($v in $report.results[$i].vulns){
   $findings+=[pscustomobject]@{Dependency=$queries[$i].package.name;Version=$queries[$i].version;Advisory=$v.id}
  }
 }
 "OSV matches: $($findings.Count)"
 $findings|Format-Table
}finally{Pop-Location}
