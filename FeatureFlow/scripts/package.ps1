$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem
$root=(Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$zip=Join-Path $root 'FeatureFlow.zip'
if(Test-Path -LiteralPath $zip){throw 'FeatureFlow.zip exists. Preserve it under another name before packaging.'}
$files=[System.Collections.Generic.List[System.IO.FileInfo]]::new()
function Add-FlowFiles([string]$folder) {
    foreach($item in Get-ChildItem -LiteralPath $folder -Force){
        if($item.Attributes -band [IO.FileAttributes]::ReparsePoint){continue}
        if($item.Name -in @('node_modules','target','dist','.git','.idea','.vscode','.cache','coverage','test-results','playwright-report','.vite')){continue}
        if($item.PSIsContainer){
            if($folder -eq $root -and $item.Name -notin @('backend','frontend','scripts','sdk','examples','docs','.github')){continue}
            Add-FlowFiles $item.FullName
        } elseif($item.Name -notlike '.env*' -and ($item.Name -in @('mvnw','Dockerfile','.gitignore','.dockerignore','.gitattributes') -or
             $item.Extension -in @('.md','.ps1','.java','.cmd','.xml','.properties','.sql','.json','.ts','.tsx','.jsx','.mjs','.css','.html','.conf','.png','.yaml','.yml'))){
            $files.Add($item)
        }
    }
}
Add-FlowFiles $root
$patterns=@(
 '-----BEGIN (RSA |EC |OPENSSH |DSA |ENCRYPTED )?PRIVATE KEY-----',
 '(?:AKIA|ASIA)[A-Z0-9]{16}',
 '(?:ghp_|gho_|ghs_|ghu_|ghr_)[a-zA-Z0-9]{36}',
 'github_pat_[A-Za-z0-9_]{65,}',
 'xox[baprs]-[A-Za-z0-9-]{22,}',
 '(SERVER|PUBLIC)_[A-Za-z0-9_-]{43}\b',
 'eyJ[a-zA-Z0-9_-]{12,}\.eyJ[a-zA-Z0-9_-]{16,}\.[a-zA-Z0-9_-]{20,}',
 '://[^/\s:@]+:[^/\s@]+@[a-zA-Z0-9.-]+'
)
$checked=0
foreach($file in $files){
    if($file.Extension -eq '.png'){continue}
    $content=[IO.File]::ReadAllText($file.FullName)
    foreach($pattern in $patterns){
        if($content -cmatch $pattern){throw "Review possible credential in $($file.Name)"}
    }
    $checked++
}
"Checked $checked text files against $($patterns.Count) credential patterns"
$archive=[IO.Compression.ZipFile]::Open($zip,[IO.Compression.ZipArchiveMode]::Create)
try{
    foreach($file in $files){
        $name='FeatureFlow/'+$file.FullName.Substring($root.Length+1).Replace('\','/')
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($archive,$file.FullName,$name) | Out-Null
    }
} finally {$archive.Dispose()}
$archive=[IO.Compression.ZipFile]::OpenRead($zip)
try{
    if($archive.Entries.Count -ne $files.Count){throw 'Archive count mismatch'}
    foreach($entry in $archive.Entries){
        $relative=$entry.FullName.Substring('FeatureFlow/'.Length)
        if($relative -match '(^|/)(\.env|target/|dist/|node_modules/|\.git/)|\.log$'){throw 'Unexpected archive path'}
        $stream=$entry.Open()
        try {$actual=(Get-FileHash -InputStream $stream -Algorithm SHA256).Hash} finally {$stream.Dispose()}
        if($actual -ne (Get-FileHash -LiteralPath (Join-Path $root $relative) -Algorithm SHA256).Hash){throw "Mismatch for $relative"}
    }
    foreach($required in 'PROJECT_SPEC.md','backend/pom.xml','frontend/package-lock.json','sdk/javascript/client.mjs','docs/INTERVIEW_GUIDE.md','.github/workflows/verify.yml'){
        if(!$archive.GetEntry("FeatureFlow/$required")){throw "Missing $required"}
    }
    "Verified $($files.Count) source files"
} finally {$archive.Dispose()}
$hash=(Get-FileHash -LiteralPath $zip -Algorithm SHA256).Hash
"$hash  FeatureFlow.zip" | Set-Content "$zip.sha256" -Encoding Ascii
$hash


