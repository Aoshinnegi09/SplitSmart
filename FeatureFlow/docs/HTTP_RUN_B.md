# Local HTTP evaluation measurements

|Workload|Requests|Workers|p50 ms|p95 ms|p99 ms|Requests/s|Hits|Misses|Redis errors|CPU ms|Heap end MiB|
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
|Cold|30|1|19.52|32.64|33.44|43.75|0|30|0|968.8|75.0|
|Warm|60|1|14.96|18.77|24.53|64.48|60|0|0|1703.1|83.0|
|Concurrent|80|4|17.35|33.69|61.53|203.37|80|0|0|1375.0|96.0|
|Batch|40|1|15.48|17.55|51.23|60.71|40|0|0|1031.3|66.3|
|Cold 1|40|1|17.59|21.05|24.33|49.78|0|40|0|1343.8|72.3|
|Warm 1|80|1|11.64|15.15|19.17|81.80|80|0|0|1328.1|84.3|
|Concurrent 1|80|4|11.35|15.19|18.41|339.09|80|0|0|765.6|96.3|
|Initial detection 1|1|1|176.62|176.62|176.62|5.63|0|0|1|15.6|96.3|
|Sustained outage 1|60|1|11.42|22.92|83.85|72.87|0|0|0|1546.9|70.5|
|Redis recovered 1|60|1|10.31|13.73|29.83|90.01|60|0|0|921.9|81.5|
|Cold 2|40|1|14.22|16.15|17.53|63.07|0|40|0|750.0|88.5|
|Warm 2|80|1|9.87|11.03|14.15|99.32|80|0|0|1015.6|99.5|
|Concurrent 2|80|4|10.60|13.52|14.99|350.54|80|0|0|781.3|75.4|
|Initial detection 2|1|1|174.36|174.36|174.36|5.71|0|0|1|93.8|75.4|
|Sustained outage 2|60|1|9.47|10.99|11.55|103.97|0|0|0|781.3|84.4|
|Redis recovered 2|60|1|11.29|13.71|15.69|86.42|60|0|0|875.0|95.4|
|Cold 3|40|1|12.50|15.34|26.20|68.69|0|40|0|640.6|64.7|
|Warm 3|80|1|10.83|15.58|19.89|87.65|80|0|0|1375.0|75.7|
|Concurrent 3|80|4|10.97|14.31|18.36|348.53|80|0|0|890.6|87.7|
|Initial detection 3|1|1|167.19|167.19|167.19|5.95|0|0|1|0.0|87.7|
|Sustained outage 3|60|1|9.46|13.11|22.89|99.72|0|0|0|687.5|96.7|
|Redis recovered 3|60|1|8.96|16.46|61.85|93.55|60|0|0|1031.3|70.7|
|Redis unavailable|3|1|16.52|175.48|175.48|14.57|0|0|1|46.9|74.7|

Loopback SDK POST with one synthetic visitor, HTTP JSON parsing, database authentication, snapshot evaluation and evaluation counter update. Cold changes the isolated environment generation before every request. This setup is excluded from each latency but included in throughput and CPU. Warm uses one key. Batch uses two. Cache hit ratio is hits divided by requests. Concurrent latencies exclude executor queue time. Throughput includes pool startup and shutdown.
CPU includes client and server in one instrumented JVM. Heap is a point sample, not peak RSS. PostgreSQL and Redis run in Docker outside these process metrics. Small samples characterize this run only.
