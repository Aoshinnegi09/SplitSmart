# Local evaluation timing

Observed 2026-12-30T07:05:03.270936800Z with Java 21.0.13.1+2-LTS on Windows 11.
One thread, one prevalidated boolean flag, 25% allocation, 10,000 warmups and 50,000 timed synthetic subjects.
Measured Engine.evaluate only. Excludes HTTP, Redis, SQL, graph construction and subject creation.

Selected 12484 subjects. Median 5400 ns, p95 14000 ns, p99 23500 ns (nearest rank).
One local sample includes JVM and machine noise. It cannot predict deployment throughput.

## Windows run with Java 21 and JaCoCo

AMD Ryzen 5 5625U, 12 logical processors and 7.34 GiB usable physical memory. See scripts/demo-verify.ps1 for reproduction. Cache hit rates were 0% cold and 100% warm, concurrent and batch. All three outage lookups failed at Redis and used the database.
# Local HTTP evaluation measurements

|Workload|Requests|Workers|p50 ms|p95 ms|p99 ms|Requests/s|Hits|Misses|Redis errors|CPU ms|Heap end MiB|
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
|Cold|30|1|18.35|29.98|50.20|46.97|0|30|0|750.0|78.1|
|Warm|60|1|13.15|14.56|16.52|75.70|60|0|0|1250.0|87.1|
|Concurrent|80|4|13.33|26.94|29.58|265.61|80|0|0|1234.4|67.3|
|Batch|40|1|13.45|15.12|19.01|72.84|40|0|0|1015.6|74.3|
|Redis unavailable|3|1|781.68|781.81|781.81|1.28|0|0|3|312.5|78.3|

Loopback SDK POST with one synthetic visitor, HTTP JSON parsing, database authentication, snapshot evaluation and evaluation counter update. Cold changes the isolated environment generation before every request. This setup is excluded from each latency but included in throughput and CPU. Warm uses one key. Batch uses two. Cache hit ratio is hits divided by requests. Concurrent latencies exclude executor queue time. Throughput includes pool startup and shutdown.
CPU includes client and server in one instrumented JVM. Heap is a point sample, not peak RSS. PostgreSQL and Redis run in Docker outside these process metrics. Small samples characterize this run only.


## Hardening run on the same Windows host

The 136-file run above used a 750 ms timeout. The updated run sets spring.data.redis.timeout and connect-timeout to 150 ms. Delivery previously attempted a Redis read on every evaluation. The new three-second cooldown avoids most waits in a sustained outage. No extra application retries or pool tuning were added. The synchronous Redis path still incurs a timeout on the first failing probe.

With Redis stopped the median fell from 781.68 to 13.09 ms and p95 from 781.81 to 183.22 ms. Each series has just three requests. One failed Redis attempt and two bypasses account for the new distribution. A paused Redis container was tested separately, followed by unpause and successful cache hits before the final stop. Recovery numbers exclude the time spent waiting for a probe. Warm p95 rose from 14.56 to 15.33 ms. Machine load, JIT and the tiny sample sizes preclude generalizing either result. Every recorded HTTP request returned its expected successful status. Cache errors count Redis operations separately.

The telemetry series below uses 30 unique synthetic failed measurements for an active release. Each loopback HTTP call authenticates the operator and inserts a measurement. The expected failure signal is part of its payload. No request failed. Java process CPU milliseconds and end-of-series heap MiB exclude Docker.

Run node sdk/javascript/benchmark.mjs separately for Node local evaluation. After 1,000 warmups, 10,000 serial evaluations of one visitor against sdk/golden.json gave median 5,800 ns, p95 13,200 ns and p99 31,900 ns. Throughput was 115,955 decisions/s with zero incorrect decisions. Process CPU used 140,000 microseconds and the end heap sample was 10,824,016 bytes. Snapshot fetch and server startup are excluded. The Node measurement does not characterize Java or the online SDK.
# Local HTTP evaluation measurements

|Workload|Requests|Workers|p50 ms|p95 ms|p99 ms|Requests/s|Hits|Misses|Redis errors|CPU ms|Heap end MiB|
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
|Cold|30|1|17.01|20.03|20.73|53.20|0|30|0|1093.8|94.0|
|Warm|60|1|13.14|15.33|25.13|74.18|60|0|0|1515.6|70.5|
|Concurrent|80|4|12.61|14.22|21.31|303.40|80|0|0|1171.9|83.5|
|Batch|40|1|13.33|14.65|16.65|74.23|40|0|0|937.5|89.5|
|Redis paused|3|1|13.12|176.30|176.30|14.76|0|0|1|140.6|89.5|
|Redis recovered|30|1|13.38|14.54|16.24|73.94|30|0|0|625.0|96.5|
|Redis unavailable|3|1|13.09|183.22|183.22|14.29|0|0|1|62.5|66.4|
|Telemetry|30|1|16.34|21.58|36.81|57.28|0|0|0|937.5|62.0|

Loopback SDK POST with one synthetic visitor, HTTP JSON parsing, database authentication, snapshot evaluation and evaluation counter update. Cold changes the isolated environment generation before every request. This setup is excluded from each latency but included in throughput and CPU. Warm uses one key. Batch uses two. Cache hit ratio is hits divided by requests. Concurrent latencies exclude executor queue time. Throughput includes pool startup and shutdown.
CPU includes client and server in one instrumented JVM. Heap is a point sample, not peak RSS. PostgreSQL and Redis run in Docker outside these process metrics. Small samples characterize this run only.
