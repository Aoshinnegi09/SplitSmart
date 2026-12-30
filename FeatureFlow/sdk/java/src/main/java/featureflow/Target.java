package featureflow;

import java.util.*;
import java.math.BigDecimal;

record Target(Map<String,Object> variations,String off,String fallback,Map<String,String> requires,
              Map<String,String> individuals,List<Rule> rules,List<Weight> weights){
    record Weight(String variation,int points){}
    record Rule(String id,boolean any,List<Condition> conditions,String variation){}
    record Condition(String field,String op,List<String> values){
        static int[] version(String value){
            if(!value.matches("(0|[1-9][0-9]{0,8})([.](0|[1-9][0-9]{0,8})){2}"))throw new NumberFormatException();
            return Arrays.stream(value.split("[.]")).mapToInt(Integer::parseInt).toArray();
        }
        boolean matches(Map<String,String> attrs){
            String a=attrs.get(field);
            if(a==null)return false;
            if(op.equals("EXISTS"))return true;
            String b=values.getFirst();
            try{
                return switch(op){
                    case "EQ" -> a.equals(b);
                    case "NE" -> !a.equals(b);
                    case "IN" -> values.contains(a);
                    case "NOT_IN" -> !values.contains(a);
                    case "STARTS" -> a.startsWith(b);
                    case "ENDS" -> a.endsWith(b);
                    case "CONTAINS" -> a.contains(b);
                    default -> {
                        int cmp=op.startsWith("VERSION_")?Arrays.compare(version(a),version(b)):
                            new BigDecimal(a).compareTo(new BigDecimal(b));
                        yield switch(op){
                            case "GT","VERSION_GT" -> cmp>0;
                            case "LT","VERSION_LT" -> cmp<0;
                            case "GTE","VERSION_GTE" -> cmp>=0;
                            case "LTE","VERSION_LTE" -> cmp<=0;
                            default -> throw new IllegalArgumentException();
                        };
                    }
                };
            }catch(NumberFormatException invalid){return false;}
        }
    }

    static String resolve(Offline.Snapshot s,String key,Map<String,String> attrs,Map<String,String> memo){
        if(memo.containsKey(key))return Objects.requireNonNull(memo.get(key));
        memo.put(key,null);
        var f=s.flags().get(key);
        var t=f.target();
        String id=attrs.get("userId");
        String name=t.off;
        if(t.requires.entrySet().stream().allMatch(e->resolve(s,e.getKey(),attrs,memo).equals(e.getValue()))){
            name=t.individuals.get(id);
            if(name==null){
                for(var r:t.rules){
                    if(r.any?r.conditions.stream().anyMatch(c->c.matches(attrs)):
                        r.conditions.stream().allMatch(c->c.matches(attrs))){
                        name=r.variation;break;
                    }
                }
                if(name==null){
                    name=t.fallback;
                    int n=Offline.bucket(s.project(),s.environment(),key,f.salt(),id);
                    for(var w:t.weights)if((n-=w.points)<0){name=w.variation;break;}
                }
            }
        }
        Objects.requireNonNull(t.variations.get(name));
        memo.put(key,name);
        return name;
    }
}
