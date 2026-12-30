package flow;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static flow.Engine.*;

class EngineTest {
    @Test void stringAndSetOperatorsPreserveCaseAndRequireAttributes(){
        for(var op:List.of(Op.NE,Op.NOT_IN,Op.STARTS,Op.ENDS,Op.CONTAINS,Op.EXISTS)){
            var operands=switch(op){
                case NE,NOT_IN -> List.of("visitor");
                case STARTS -> List.of("pre");
                case ENDS -> List.of("end");
                case CONTAINS -> List.of("mid");
                default -> List.<String>of();
            };
            var condition=new Condition("tag",op,operands);
            condition.validate();
            assertTrue(condition.matches(Map.of("tag","pre-mid-end")),op.name());
            assertFalse(condition.matches(Map.of()),op.name());
            if(op!=Op.EXISTS)assertFalse(condition.matches(Map.of("tag","visitor")),op.name());
        }
        assertThrows(IllegalArgumentException.class,()->new Condition("tag",Op.IN,List.of()).validate());
        assertThrows(IllegalArgumentException.class,()->new Condition("tag",Op.EXISTS,List.of("extra")).validate());
    }
    @Test void strictAndInclusiveBoundariesForVersionsAndNumbers(){
        for(var op:List.of(Op.GT,Op.GTE,Op.LT,Op.LTE,Op.VERSION_GT,Op.VERSION_GTE,Op.VERSION_LT,Op.VERSION_LTE)){
            boolean version=op.name().startsWith("VERSION");
            var c=new Condition("x",op,List.of(version?"1.10.0":"1.00"));
            c.validate();
            assertEquals(op.name().endsWith("E"),c.matches(Map.of("x",version?"1.10.0":"1")));
            assertEquals(op.name().contains("LT"),c.matches(Map.of("x",version?"1.9.9":"-0.1")));
            assertEquals(op.name().contains("GT"),c.matches(Map.of("x",version?"2.0.0":"1.001")));
            assertFalse(c.matches(Map.of("x","bad")));
        }
        assertThrows(IllegalArgumentException.class,()->new Condition("x",Op.VERSION_GT,List.of("1.01.0")).validate());
        assertThrows(IllegalArgumentException.class,()->new Condition("x",Op.GT,List.of("NaN")).validate());
    }
    Snapshot flag(Map<String,String> deps,int points){
        var rule=new Rule("eligible",false,List.of(
            new Condition("version",Op.VERSION_GTE,List.of("1.10.0")),
            new Condition("country",Op.IN,List.of("IN","UK"))),"on");
        return new Snapshot(2,new Config("test",Type.BOOLEAN,true,false,"salt",Map.of("off",false,"on",true),
            "off","off",deps,Map.of("excluded","off"),List.of(rule),List.of(new Weight("on",points)),false));
    }
    @Test void rejectCyclesMissingParentsAndBadWeights(){
        assertThrows(IllegalArgumentException.class,()->new Engine("p","e",Map.of("a",flag(Map.of("b","on"),0),"b",flag(Map.of("a","on"),0))));
        assertThrows(IllegalArgumentException.class,()->new Engine("p","e",Map.of("a",flag(Map.of("missing","on"),0))));
        assertThrows(IllegalArgumentException.class,()->new Engine("p","e",Map.of("a",flag(Map.of(),10001))));
    }
    @Test void rulesAndImpact(){
        var engine=new Engine("p","e",Map.of("a",flag(Map.of(),0),"b",flag(Map.of("a","on"),10000),"c",flag(Map.of("b","on"),0)));
        var attrs=Map.of("version","1.10.1","country","IN");
        assertEquals(Set.of("b","c"),engine.impact("a"));
        assertEquals("RULE_MATCH",engine.evaluate("a",new Subject("x",attrs)).reason());
        assertEquals("TARGET_MATCH",engine.evaluate("a",new Subject("excluded",attrs)).reason());
        assertEquals("PREREQUISITE_FAILED",engine.evaluate("b",new Subject("x",Map.of())).reason());
        assertEquals(false,engine.evaluate("a",new Subject("x",Map.of("country","IN","version","1.9.9"))).value());
    }
    @Test void missingAndIncompatibleAttributesNeverMatch(){
        for(var op:Op.values()){
            var condition=new Condition("plan",op,List.of("pro"));
            assertFalse(condition.matches(Map.of()));
        }
        assertFalse(new Condition("age",Op.GTE,List.of("18")).matches(Map.of("age","unknown")));
        assertFalse(new Condition("v",Op.VERSION_LT,List.of("1.0.0")).matches(Map.of("v","release")));
        assertThrows(IllegalArgumentException.class,()->new Condition("v",Op.VERSION_GT,List.of("bad")).validate());
        assertThrows(IllegalArgumentException.class,()->new Condition("v",Op.EQ,List.of()).validate());
    }
    @Test void weightedDecisionsAndOverridePrecedence(){
        for(boolean kill:List.of(true,false)){
            var cfg=new Config("A",Type.STRING,true,kill,"s",Map.of("a","left","b","right"),"a","a",
                Map.of(),Map.of("forced","b"),List.of(),List.of(new Weight("a",3000),new Weight("b",7000)),true);
            var e=new Engine("p","dev",Map.of("flag",new Snapshot(1,cfg)));
            assertEquals(kill?"a":"b",e.evaluate("flag",new Subject("forced",Map.of())).variation());
            for(int i=0;i<50;i++){
                String id="visitor-"+i;
                var result=e.evaluate("flag",new Subject(id,Map.of()));
                assertEquals(kill||Allocation.bucket("p","dev","flag","s",id)<3000?"a":"b",result.variation());
                assertEquals(kill?"EMERGENCY_OVERRIDE":"EXPERIMENT_ASSIGNMENT",result.reason());
            }
        }
    }
    @Test void growingCohort(){
        var small=new Engine("p","e",Map.of("a",flag(Map.of(),1000)));
        var large=new Engine("p","e",Map.of("a",flag(Map.of(),2000)));
        int count=0;
        for(int i=0;i<10000;i++){
            var subject=new Subject("id"+i,Map.of());
            if(Boolean.TRUE.equals(small.evaluate("a",subject).value())){
                count++;
                assertEquals(true,large.evaluate("a",subject).value());
            }
        }
        assertTrue(count>0&&count<10000);
    }
}
