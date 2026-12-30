package flow;

import java.util.*;

public record Risk(int score,Map<String,Integer> factors) {
    static Risk assess(boolean production,int downstream,int changes,int sample){
        Engine.check(sample>0&&changes>=0&&changes<=sample&&downstream>=0);
        Map<String,Integer> factors=Map.of("production",production?25:0,
            "sampleExposure",(int)Math.ceil(50.0*changes/sample),
            "dependentFlags",Math.min(5,downstream)*5);
        return new Risk(factors.values().stream().mapToInt(Integer::intValue).sum(),factors);
    }
}
