package flow;
import java.util.concurrent.atomic.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CacheGateTest {
    @Test void onlyOneRecoveryProbe() throws Exception {
        var now=new AtomicLong();
        var gate=new CacheGate(now::get);
        assertTrue(gate.enter());
        gate.failed();
        now.set(2_999_999_999L);
        assertFalse(gate.enter());
        now.incrementAndGet();
        var probes=new AtomicInteger();
        ApiTest.race(()->{if(gate.enter())probes.incrementAndGet();return null;});
        assertEquals(1,probes.get());
        gate.failed();
        assertFalse(gate.enter());
        now.addAndGet(3_000_000_000L);
        assertTrue(gate.enter());
        gate.success();
        assertTrue(gate.enter());
        assertTrue(gate.enter());
    }
}
