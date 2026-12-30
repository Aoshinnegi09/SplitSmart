# Local HTTP evaluation measurements

|Workload|Requests|Workers|p50 ms|p95 ms|p99 ms|Requests/s|Hits|Misses|Redis errors|CPU ms|Heap end MiB|
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
|Cold|30|1|18.35|22.64|24.30|49.02|0|30|0|1015.6|94.0|
|Warm|60|1|13.60|23.79|59.99|65.53|60|0|0|1750.0|69.1|
|Concurrent|80|4|12.91|17.06|45.40|279.55|80|0|0|1234.4|82.1|
|Batch|40|1|13.42|14.74|17.16|73.62|40|0|0|859.4|88.1|
|Cold 1|40|1|16.09|19.04|19.64|56.35|0|40|0|890.6|94.1|
|Warm 1|80|1|11.00|13.63|23.98|87.94|80|0|0|1265.6|72.4|
|Concurrent 1|80|4|11.49|17.53|20.13|310.72|80|0|0|1125.0|84.4|
|Initial detection 1|1|1|176.13|176.13|176.13|5.65|0|0|1|0.0|84.4|
|Sustained outage 1|60|1|10.27|12.59|28.25|91.84|0|0|0|890.6|93.4|
|Redis recovered 1|60|1|10.82|15.43|29.49|84.48|60|0|0|953.1|68.0|
|Cold 2|40|1|13.76|15.37|17.69|66.17|0|40|0|828.1|74.0|
|Warm 2|80|1|9.76|11.34|14.56|100.51|80|0|0|1015.6|86.0|
|Concurrent 2|80|4|10.33|13.96|18.72|372.43|80|0|0|625.0|98.0|
|Initial detection 2|1|1|171.11|171.11|171.11|5.81|0|0|1|15.6|98.0|
|Sustained outage 2|60|1|9.40|11.78|56.35|93.79|0|0|0|1156.3|69.2|
|Redis recovered 2|60|1|10.14|16.17|34.12|88.39|60|0|0|1031.3|80.2|
|Cold 3|40|1|13.50|14.79|18.73|66.67|0|40|0|843.8|86.2|
|Warm 3|80|1|9.78|13.13|28.56|96.81|80|0|0|1109.4|97.2|
|Concurrent 3|80|4|9.61|21.74|28.03|344.60|80|0|0|765.6|73.2|
|Initial detection 3|1|1|172.96|172.96|172.96|5.75|0|0|1|15.6|73.2|
|Sustained outage 3|60|1|9.27|12.01|13.48|105.15|0|0|0|843.8|82.2|
|Redis recovered 3|60|1|9.93|11.40|11.93|100.19|60|0|0|781.3|92.2|
|Redis unavailable|3|1|13.08|171.68|171.68|15.10|0|0|1|125.0|96.2|

Loopback SDK POST with one synthetic visitor, HTTP JSON parsing, database authentication, snapshot evaluation and evaluation counter update. Cold changes the isolated environment generation before every request. This setup is excluded from each latency but included in throughput and CPU. Warm uses one key. Batch uses two. Cache hit ratio is hits divided by requests. Concurrent latencies exclude executor queue time. Throughput includes pool startup and shutdown.
CPU includes client and server in one instrumented JVM. Heap is a point sample, not peak RSS. PostgreSQL and Redis run in Docker outside these process metrics. Small samples characterize this run only.
