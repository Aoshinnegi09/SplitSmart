package flow;

import java.util.*;
import static flow.Engine.*;

public class Benchmark {
    public static void main(String[] args){
        var config=new Config("Checkout",Type.BOOLEAN,true,false,"stable",Map.of("on",true,"off",false),
            "off","off",Map.of(),Map.of(),List.of(),List.of(new Weight("on",2500)),false);
        var engine=new Engine("shop","dev",Map.of("checkout",new Snapshot(1,config)));
        long[] elapsed=new long[50000];
        int matches=0;
        for(int i=-10000;i<elapsed.length;i++){
            var user=new Subject("sample-"+i,Map.of());
            long start=System.nanoTime();
            var result=engine.evaluate("checkout",user);
            long nanos=System.nanoTime()-start;
            if(i>=0){
                elapsed[i]=nanos;
                if(Boolean.TRUE.equals(result.value()))matches++;
            }
        }
        Arrays.sort(elapsed);
        System.out.println("# Local evaluation timing");
        System.out.println();
        System.out.println("Observed "+java.time.Instant.now()+" with Java "+Runtime.version()+" on "+System.getProperty("os.name")+".");
        System.out.println("One thread, one prevalidated boolean flag, 25% allocation, 10,000 warmups and 50,000 timed synthetic subjects.");
        System.out.println("Measured Engine.evaluate only. Excludes HTTP, Redis, SQL, graph construction and subject creation.");
        System.out.println();
        System.out.printf("Selected %d subjects. Median %d ns, p95 %d ns, p99 %d ns (nearest rank).%n",matches,elapsed[24999],elapsed[47499],elapsed[49499]);
        System.out.println("One local sample includes JVM and machine noise. It cannot predict deployment throughput.");
    }
}
