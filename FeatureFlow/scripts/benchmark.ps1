$ErrorActionPreference='Stop'
Push-Location "$PSScriptRoot/../backend"
try {
    $out='target/benchmark'
    New-Item -ItemType Directory -Path $out -Force | Out-Null
    javac -J-Xmx96m --release 21 -d $out src/main/java/flow/Allocation.java src/main/java/flow/Engine.java src/benchmark/java/flow/Benchmark.java
    if ($LASTEXITCODE) {throw 'Benchmark compilation failed'}
    $result=java -Xmx96m -XX:ActiveProcessorCount=2 -cp $out flow.Benchmark
    if ($LASTEXITCODE) {throw 'Benchmark execution failed'}
    $result | Set-Content ../docs/BENCHMARKS.md -Encoding UTF8
    $result
} finally {Pop-Location}
