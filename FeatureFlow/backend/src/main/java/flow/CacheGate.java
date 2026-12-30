package flow;

import java.time.Duration;
import java.util.function.LongSupplier;

// One half-open probe per JVM. Never hold this monitor during network I/O.
final class CacheGate {
    private final LongSupplier nanos;
    private long failedAt;
    private boolean open, probing;

    CacheGate(LongSupplier nanos){this.nanos=nanos;}

    synchronized boolean enter(){
        if(!open)return true;
        if(probing || nanos.getAsLong()-failedAt<Duration.ofSeconds(3).toNanos())return false;
        probing=true;
        return true;
    }
    synchronized void failed(){
        failedAt=nanos.getAsLong();
        open=true;
        probing=false;
    }
    synchronized void success(){
        if(probing){open=false;probing=false;}
    }
}
