$ErrorActionPreference='Stop'
$databases=@{}
foreach($image in 'featureflow-backend:local','featureflow-frontend:local'){
    $opts=@('run','--rm','--network','none','--read-only','--cap-drop','ALL','--memory','48m','--entrypoint','/bin/sh','-i',$image,'-c')
    $version=docker @opts 'cat /etc/alpine-release'
    if($LASTEXITCODE -or $version -notmatch '^(\d+\.\d+)\.\d+'){throw "Missing Alpine release for $image"}
    $branch='v'+$Matches[1]
    if(!$databases[$branch]){
        $index=@{}
        foreach($repo in 'main','community'){
            $data=Invoke-RestMethod "https://secdb.alpinelinux.org/$branch/$repo.json" -TimeoutSec 60
            if(!$data.packages.Count){throw 'Missing security advisories'}
            foreach($entry in $data.packages){$index[$entry.pkg.name]=$entry.pkg.secfixes}
        }
        $databases[$branch]=$index
    }
    $installed=docker @opts 'cat /lib/apk/db/installed'
    if($LASTEXITCODE -or !$installed){throw 'APK inventory unavailable'}
    $checks=[System.Collections.Generic.List[string]]::new()
    $lookup=@{}
    $packages=0
    $matched=0
    foreach($record in (($installed -join "`n") -split "`n`n")){
        $info=@{}
        foreach($line in $record -split "`n"){if($line -cmatch '^([PoV]):(.+)$'){$info[$Matches[1]]=$Matches[2]}}
        if(!$info.P){continue}
        $packages++
        $name=if($info.o){$info.o}else{$info.P}
        $fixes=$databases[$branch][$name]
        if(!$fixes){continue}
        $matched++
        foreach($fix in $fixes.psobject.Properties){
            if($info.V -notmatch '^[a-zA-Z0-9.+_~-]+$' -or $fix.Name -notmatch '^[a-zA-Z0-9.+_~-]+$'){throw "Unexpected version for $name"}
            $id=$checks.Count+1
            $checks.Add("$id $($info.V) $($fix.Name) end")
            $lookup[$id]="$name $($info.V) before $($fix.Name) $($fix.Value -join ',')"
        }
    }
    if(!$checks.Count){throw "No advisory data for $image"}
    $results=@($checks.ToArray() | docker @opts 'while read -r id current fixed ignored; do /sbin/apk version -t $current $fixed </dev/null || exit 1; done')
    if($LASTEXITCODE -or $results.Count -ne $checks.Count){throw "Alpine comparison failed. Exit $LASTEXITCODE, $($results.Count) of $($checks.Count) results."}
    $findings=@()
    for($i=0;$i -lt $results.Count;$i++){if($results[$i] -notin '<','>','='){throw 'Invalid apk result'};if($results[$i] -eq '<'){$findings+=$lookup[($i+1)]}}
    "$image Alpine $version. Packages $packages. Advisory histories $matched. Version comparisons $($checks.Count). Potential matches $($findings.Count)."
    $findings|Sort-Object -Unique|Select-Object -First 15
}
