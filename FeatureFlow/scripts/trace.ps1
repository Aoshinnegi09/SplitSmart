# Regenerate a line index using only local specification text and reviewed evidence.
$ErrorActionPreference='Stop'
Push-Location (Join-Path $PSScriptRoot '..')
try {
$spec=Get-Content PROJECT_SPEC.md -Encoding UTF8
$review=Get-Content docs/REQUIREMENTS_TRACEABILITY.md -Encoding UTF8
$areas=@{}
$evidence=@{}
foreach($row in $review){
 if($row -match '^\| \[(\d+)\. '){$areas[[int]$Matches[1]]=$row.Split('|')[3].Trim()}
 elseif($row -match '^\| \[(\d+) '){$evidence[[int]$Matches[1]]=$row.Split('|')}
}
$refs=@"
README.md|FINAL_VERIFICATION.md
README.md|live.mjs
Engine.java, Releases.java|EngineTest, ApiTest
backend/pom.xml, frontend/package.json|verify.yml
docs/SYSTEM_DESIGN.md|ApiTest
README.md|package.ps1
Tenants.java, Workspace.tsx|ApiTest, Console.test.tsx
Identity.java, FeatureFlow.java|ApiTest
Flags.java, Flags.tsx|ApiTest, live.mjs
Engine.java|EngineTest
Allocation.java, allocate.ts|AllocationTest, allocate.test.ts
Engine.java, Targeting.tsx|EngineTest, Console.test.tsx
Releases.java, Releases.tsx|ApiTest, Releases.test.tsx
Releases.java, Guardrail.java|ApiTest, GuardrailTest
Risk.java|RiskTest
Network.tsx, Engine.java|Console.test.tsx, EngineTest
Flags.java, Flags.tsx|ApiTest, live.mjs
Experiments.java, Developer.tsx|ExperimentTest, statistics.test.ts
Catalog.java, Targeting.tsx|ApiTest
Reviews.java, Releases.java|Governance.test.tsx, ApiTest
Flags.java, Flags.tsx|ApiTest
Reviews.java, Reviews.tsx|ApiTest, Governance.test.tsx
Delivery.java, CacheGate.java|CacheGateTest, HttpBench
Delivery.java|ApiTest, CrashWorker
Updates.java, Updates.tsx|ApiTest, Console.test.tsx
Sdk.java, sdk/java, sdk/javascript|OfflineTest, offline.test.mjs
examples, frontend/store-check.mjs|live.mjs
Dashboard.java, Console.tsx|ApiTest
Audit.tsx, V9__activity.sql|Console.test.tsx
Hooks.java|HookTest, ApiTest
backend/src/main/resources/db/migration|MigrationTest
docs/API.md|ApiTest
console.css, style.css|live.mjs
main.tsx, style.css|smoke.mjs
Console.tsx, Workspace.tsx|live.mjs, Console.test.tsx
Console.tsx, Dashboard.java|Console.test.tsx
Flags.tsx|live.mjs
Console.tsx, Releases.tsx|live.mjs
Flags.tsx, main.tsx|live.mjs
Console.tsx, Workspace.tsx|Console.test.tsx
Dashboard.java, application.properties|ApiTest
docs/BENCHMARKS.md|HttpBench
Delivery.java, Releases.java|ApiTest, CacheGateTest
docs/TESTING.md|FINAL_VERIFICATION.md
docs/SECURITY.md|ApiTest, HookTest
docker-compose.yml, compose.app.yaml|compose-smoke.ps1
scripts|resource-check.ps1
.github/workflows/verify.yml|Hosted run unavailable
frontend/live.mjs|No seed suite
docs/SYSTEM_DESIGN.md|ApiTest, EngineTest
docs, README.md|No automated content review
docs/INTERVIEW_GUIDE.md|No automated content review
docs/RESUME_POINTS.md|HttpBench
PROGRESS.md|FINAL_VERIFICATION.md
FINAL_VERIFICATION.md|verify.ps1
scripts/package.ps1|package.ps1
FINAL_VERIFICATION.md|verify.ps1
AGENTS.md, PROJECT_SPEC.md|No automated policy review
"@ -split '\r?\n'
if($refs.Count -ne 58){throw 'Section map incomplete'}
$index=[System.Collections.Generic.List[string]]::new()
$index.Add('# Specification line index')
$index.Add('')
$index.Add('Stable IDs follow PROJECT_SPEC.md line numbers. The index includes introductory prose, example labels and individual bullets. Code fences are examples and are linked from their parent sections. Explicitly optional items are separated. Context rows include headings introducing lists. Direct rows cite checks for the item. Section rows point to related code and tests only. Their partial rating flags an evidence gap and does not certify implementation. Test names in those rows identify the nearest suite, not an assertion for the line.')
$index.Add('')
$index.Add('| ID | Scope | Original text | Source | Test reference | Evidence | Status | Limits |')
$index.Add('|---|---|---|---|---|---|---|---|')
$section=0
$fence=$false
for($i=1;$i -le $spec.Count;$i++){
 $line=$spec[$i-1].Trim()
 if($line.StartsWith('```')){$fence=!$fence;continue}
 if($fence){continue}
 if($line -match '^## (\d+)\. '){$section=[int]$Matches[1];continue}
 if(!$section -or !$line -or $line.StartsWith('#') -or $line -eq '---'){continue}
 $kind=if($section -eq 49 -or $i -in 140,409,410,1818 -or ($i -ge 924 -and $i -le 932) -or ($i -ge 2070 -and $i -le 2076)){'Optional'}elseif($line.EndsWith(':')){'Context'}else{'Mandatory'}
 $line=$line.Replace('|','&#124;').Replace('<','&lt;').TrimStart('-',' ')
 if($evidence.ContainsKey($i)){
   $row=$evidence[$i]
   $status=$row[2].Trim();$source=$row[3].Trim();$test=$row[4].Trim()
   $basis='Direct';$limit=$row[5].Trim()
 }else{
   $source,$test=$refs[$section-1].Split('|')
   $basis="Section $section"
   $limit=$areas[$section]
   $status='Partially implemented'
   if($section -eq 48){$status='Implemented but unverified'}
   if($section -eq 49){$status='Not implemented'}
 }
 $index.Add("| [L$i](../PROJECT_SPEC.md#L$i) | $kind | $line | $source | $test | $basis | $status | $limit |")
}
$index|Set-Content docs/REQUIREMENT_LINES.md -Encoding UTF8
"Indexed $($index.Count-6) source lines including context, $($evidence.Count) direct items"
}finally{Pop-Location}
