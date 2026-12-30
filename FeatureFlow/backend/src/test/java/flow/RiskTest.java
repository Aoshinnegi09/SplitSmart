package flow;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RiskTest {
    @Test void scoreBounds(){
        assertEquals(0,Risk.assess(false,0,0,100).score());
        assertEquals(100,Risk.assess(true,100,1,1).score());
        assertEquals(40,Risk.assess(true,1,2,10).score());
        assertThrows(IllegalArgumentException.class,()->Risk.assess(true,1,1,0));
    }
}
