package flow;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static flow.Guardrail.Outcome.*;

class GuardrailTest {
    @Test void requireEvidence(){
        var rule=new Guardrail(List.of(500,2500,10000),60,100,.05,500,2,Guardrail.Action.ROLLBACK,true);
        rule.validate();
        assertEquals(INSUFFICIENT,rule.assess(99,1,900,1));
        assertEquals(HEALTHY,rule.assess(100,.05,500,1));
        assertEquals(BREACH,rule.assess(100,.06,500,0));
        assertEquals(ROLLBACK,rule.assess(100,0,501,1));
    }
    @Test void rejectNonIncreasingStages(){
        assertThrows(IllegalArgumentException.class,()->new Guardrail(List.of(500,500),60,100,.05,500,2,Guardrail.Action.PAUSE,true).validate());
    }
}
