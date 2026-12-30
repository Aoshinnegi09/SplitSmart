# Planner measurements · December 28, 2026

Windows 11, Java 21, Maven Surefire with two visible processors, 160 MiB maximum heap and JaCoCo instrumentation. Machine budget approximately 8 GB RAM. Measurements use System.nanoTime, five warmups, 25 timed runs, integer microseconds, median and 24th sorted sample (nearest rank p96). Reproduce with `.\mvnw.cmd "-Dtest=MoneyTest#benchmark" test` under backend. The planner includes baseline netting and heap work. Database and network costs are excluded.

|Participants|Greedy median μs|p96 μs|Fixed chain transfers before → after|Reduction|Volume before → after, paise|
|---:|---:|---:|---:|---:|---:|
|6|6|7|5 → 1|80.00%|505 → 101|
|10|14|20|9 → 1|88.89%|909 → 101|
|50|149|215|49 → 1|97.96%|4,949 → 101|
|100|175|212|99 → 1|98.99%|9,999 → 101|
|500|1,060|1,204|499 → 1|99.80%|50,399 → 101|
|1,000|2,181|2,767|999 → 1|99.90%|100,899 → 101|
|10,000|25,578|34,961|9,999 → 1|99.99%|1,009,899 → 101|

The latency dataset uses consecutive edges of increasing size from 1 to n−1 paise, leaving every balance nonzero. The separate simplification dataset uses 101 paise on every consecutive edge, leaving only two nonzero balances. Do not extrapolate these idealized reductions to typical group expenses. Reduced transfer volume represents offsetting obligations.

A separate five-person counterexample with debts 6, 4, 3 and credits 6, 7 produced four greedy transfers (3 μs median, 4 μs p96) and three exact transfers (10 μs median, 12 μs p96). The exact mode is bounded and can time out. JIT, GC, instrumentation and system load affect timings. These results are unsuitable for production capacity promises.
## Second series • 29 December 2026

Java 21, local instrumented Maven regression. The earlier measurements above remain the baseline. Both series time only the in-memory optimizer. HTTP, authentication, database reads, Redis and serialization add costs outside this timer. No end-to-end API latency was measured.

|People|Greedy median µs|p96 µs|
|---:|---:|---:|
|6|8|10|
|10|16|19|
|50|120|298|
|100|209|307|
|500|1246|1947|
|1000|2876|5644|
|10000|33957|45374|

The same five-person example produced four transfers at 4/5 µs median/p96 with greedy and three at 13/15 µs with exact search. Pairing the two sixes first leaves 4 + 3 to pay 7. The varying sample timings do not establish a performance trend.
