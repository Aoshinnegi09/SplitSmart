package flow;

import java.util.List;
import static flow.Engine.check;

public record Guardrail(List<Integer> stages,int seconds,int minimum,double errorLimit,int latencyLimit,
                        int consecutive,Action action,boolean automatic){
    public enum Action {ALERT,PAUSE,ROLLBACK}
    public enum Outcome {INSUFFICIENT,HEALTHY,BREACH,ALERT,PAUSE,ROLLBACK}
    void validate(){
        check(stages!=null&&!stages.isEmpty()&&stages.size()<=32&&seconds>=30&&seconds<=86400);
        check(minimum>=10&&minimum<=1000000&&errorLimit>=0&&errorLimit<=1&&latencyLimit>0);
        check(consecutive>=1&&consecutive<=20&&action!=null);
        int last=-1;
        for(Integer stage:stages){
            check(stage!=null&&stage>last&&stage<=10000);
            last=stage;
        }
    }
    Outcome assess(long count,double errors,double p95,int previous){
        if(count<minimum||!Double.isFinite(errors)||!Double.isFinite(p95))return Outcome.INSUFFICIENT;
        if(errors<=errorLimit&&p95<=latencyLimit)return Outcome.HEALTHY;
        return previous+1<consecutive?Outcome.BREACH:Outcome.valueOf(action.name());
    }
}
