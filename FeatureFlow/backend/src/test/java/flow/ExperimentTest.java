package flow;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExperimentTest {
    @Test void intervals(){
        assertNull(Experiments.arm("a",0,0).rate());
        var arm=Experiments.arm("a",100,50);
        assertEquals(.5,arm.rate());
        assertEquals(.4038,arm.lower(),.0001);
        assertEquals(.5962,arm.upper(),.0001);
        assertTrue(Experiments.arm("b",10,0).upper()>0);
    }
}
