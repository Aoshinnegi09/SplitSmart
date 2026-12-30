package flow;

import java.util.*;
import java.util.concurrent.*;
import java.nio.file.*;
import java.lang.management.ManagementFactory;
import io.micrometer.core.instrument.MeterRegistry;

class HttpBench {
    interface Request { void execute() throws Exception; }
    final MeterRegistry registry;
    final List<String> report=new ArrayList<>(List.of("# Local HTTP evaluation measurements","",
        "|Workload|Requests|Workers|p50 ms|p95 ms|p99 ms|Requests/s|Hits|Misses|Redis errors|CPU ms|Heap end MiB|",
        "|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|"));
    HttpBench(MeterRegistry registry){this.registry=registry;}
    long value(String name){return (long)registry.counter("flow.cache."+name).count();}
    void measure(String name,int n,int workers,Request run) throws Exception {measure(name,n,workers,()->{},run);}
    void measure(String name,int n,int workers,Request prepare,Request run) throws Exception {
        var os=(com.sun.management.OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();
        long hit=value("hit"),miss=value("miss"),error=value("read.failure");
        long[] times=new long[n];
        var jobs=new ArrayList<Future<Long>>();
        long cpu=os.getProcessCpuTime(),start=System.nanoTime();
        try(var pool=Executors.newFixedThreadPool(workers)){
            for(int i=0;i<n;i++)jobs.add(pool.submit(()->{
                prepare.execute();long t=System.nanoTime();
                run.execute();
                return System.nanoTime()-t;
            }));
            for(int i=0;i<n;i++)times[i]=jobs.get(i).get();
        }
        long duration=System.nanoTime()-start;
        Arrays.sort(times);
        report.add(String.format(Locale.ROOT,"|%s|%d|%d|%.2f|%.2f|%.2f|%.2f|%d|%d|%d|%.1f|%.1f|",
            name,n,workers,times[(n-1)/2]/1e6,times[(int)Math.ceil(n*.95)-1]/1e6,times[(int)Math.ceil(n*.99)-1]/1e6,
            n*1e9/duration,value("hit")-hit,value("miss")-miss,value("read.failure")-error,
            (os.getProcessCpuTime()-cpu)/1e6,ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed()/1048576.0));
    }
    void saveTo(String file) throws Exception { Files.write(Path.of("target",file),report); }
    void save() throws Exception {
        report.add("");
        report.add("Loopback SDK POST with one synthetic visitor, HTTP JSON parsing, database authentication, snapshot evaluation and evaluation counter update. Cold changes the isolated environment generation before every request. This setup is excluded from each latency but included in throughput and CPU. Warm uses one key. Batch uses two. Cache hit ratio is hits divided by requests. Concurrent latencies exclude executor queue time. Throughput includes pool startup and shutdown.");
        report.add("CPU includes client and server in one instrumented JVM. Heap is a point sample, not peak RSS. PostgreSQL and Redis run in Docker outside these process metrics. Small samples characterize this run only.");
        Files.write(Path.of("target/http-benchmark.md"),report);
    }
}
