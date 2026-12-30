package flow;

import java.math.BigDecimal;
import java.util.*;

public final class Engine {
    public enum Type {BOOLEAN,STRING,NUMBER,JSON}
    public enum Op {EQ,NE,CONTAINS,STARTS,ENDS,IN,NOT_IN,GT,LT,GTE,LTE,VERSION_GT,VERSION_LT,VERSION_GTE,VERSION_LTE,EXISTS}
    public record Condition(String field,Op op,List<String> values) {
        void validate(){
            check(field!=null&&!field.isBlank()&&field.length()<=64&&op!=null&&values!=null&&values.size()<=100);
            check(switch(op){case EXISTS -> values.isEmpty(); case IN,NOT_IN -> !values.isEmpty();default -> values.size()==1;});
            for(String s:values){
                check(s!=null&&s.length()<=256);
                switch(op){
                    case GT,LT,GTE,LTE -> new BigDecimal(s);
                    case VERSION_GT,VERSION_LT,VERSION_GTE,VERSION_LTE -> version(s);
                    default -> {}
                }
            }
        }
        boolean matches(Map<String,String> attributes){
            var value=attributes.get(field);
            if(value==null)return false;
            if(op==Op.EXISTS)return true;
            var target=values.getFirst();
            try{
                return switch(op){
                    case EQ -> value.equals(target);
                    case NE -> !value.equals(target);
                    case IN -> values.contains(value);
                    case NOT_IN -> !values.contains(value);
                    case CONTAINS -> value.contains(target);
                    case STARTS -> value.startsWith(target);
                    case ENDS -> value.endsWith(target);
                    default -> {
                        int cmp=op.name().startsWith("VERSION")?Arrays.compare(version(value),version(target)):
                            new BigDecimal(value).compareTo(new BigDecimal(target));
                        yield switch(op){
                            case GT,VERSION_GT -> cmp>0;
                            case GTE,VERSION_GTE -> cmp>=0;
                            case LTE,VERSION_LTE -> cmp<=0;
                            case LT,VERSION_LT -> cmp<0;
                            default -> false;
                        };
                    }
                };
            }catch(IllegalArgumentException ignored){return false;}
        }
        static int[] version(String value){
            check(value.matches("(0|[1-9][0-9]{0,8})([.](0|[1-9][0-9]{0,8})){2}"));
            return Arrays.stream(value.split("[.]")).mapToInt(Integer::parseInt).toArray();
        }
    }
    public record Rule(String id,boolean any,List<Condition> conditions,String variation){}
    public record Weight(String variation,int points){}
    public record Metadata(String description,List<String> tags,java.time.LocalDate expires,String ticket,boolean archived){}
    public record Config(String name,Type type,boolean enabled,boolean killed,String salt,
        Map<String,Object> variations,String off,String fallback,Map<String,String> requires,
        Map<String,String> individuals,List<Rule> rules,List<Weight> weights,boolean experiment,Metadata metadata){
        boolean archived(){return metadata!=null&&metadata.archived();}
        public Config(String name,Type type,boolean enabled,boolean killed,String salt,Map<String,Object> variations,
            String off,String fallback,Map<String,String> requires,Map<String,String> individuals,
            List<Rule> rules,List<Weight> weights,boolean experiment){
            this(name,type,enabled,killed,salt,variations,off,fallback,requires,individuals,rules,weights,experiment,null);
        }
        void validate(){
            if(metadata!=null){
                check(metadata.description==null||metadata.description.length()<=2000);
                check(metadata.ticket==null||metadata.ticket.length()<=128);
                check(metadata.tags==null||metadata.tags.size()<=20&&metadata.tags.stream().allMatch(t->t!=null&&t.length()<=64));
                check(metadata.expires==null||metadata.expires.getYear()>=1&&metadata.expires.getYear()<=9999);
            }
            check(name!=null&&!name.isBlank()&&name.length()<=100&&type!=null&&salt!=null&&!salt.isBlank()&&salt.length()<=128);
            check(variations!=null&&variations.size()>=2&&variations.size()<=32&&variations.containsKey(off)&&variations.containsKey(fallback));
            variations.forEach((k,v)->{
                check(k!=null&&!k.isBlank()&&k.length()<=64&&v!=null);
                check(switch(type){
                    case BOOLEAN -> v instanceof Boolean;
                    case STRING -> v instanceof String;
                    case NUMBER -> v instanceof Number n&&Double.isFinite(n.doubleValue());
                    case JSON -> v instanceof Map||v instanceof List;
                });
            });
            check(requires!=null&&requires.size()<=16&&individuals!=null&&individuals.size()<=1000&&variations.keySet().containsAll(individuals.values()));
            check(rules!=null&&rules.size()<=32&&weights!=null&&weights.size()<=32);
            var ids=new HashSet<String>();
            for(var r:rules){
                check(r!=null&&r.id!=null&&!r.id.isBlank()&&ids.add(r.id)&&variations.containsKey(r.variation));
                check(r.conditions!=null&&!r.conditions.isEmpty()&&r.conditions.size()<=16);
                for(var c:r.conditions){check(c!=null);c.validate();}
            }
            int total=0;
            ids.clear();
            for(var w:weights){
                check(w!=null&&variations.containsKey(w.variation)&&ids.add(w.variation)&&w.points>=0&&w.points<=10000);
                total+=w.points;
            }
            check(experiment?total==10000&&weights.size()>=2:total<=10000);
        }
    }
    public record Subject(String id,Map<String,String> attributes){}
    public record Snapshot(long version,Config config){}
    public record Decision(String variation,Object value,String reason,String rule,long version,long nanos){}
    public static void check(boolean valid){if(!valid)throw new IllegalArgumentException("Invalid flag configuration or context");}
    private final String project,environment;
    private final Map<String,Snapshot> flags;

    public Engine(String project,String environment,Map<String,Snapshot> flags){
        this.project=project;
        this.environment=environment;
        this.flags=Map.copyOf(flags);
        Map<String,Integer> depths=new HashMap<>();
        for(var key:flags.keySet()){
            flags.get(key).config.validate();
            depth(key,new HashSet<>(),depths);
        }
    }

    private int depth(String key,Set<String> path,Map<String,Integer> depths){
        if(depths.containsKey(key))return depths.get(key);
        check(path.add(key)&&path.size()<=32);
        int height=1;
        for(var dep:flags.get(key).config.requires.entrySet()){
            var parent=flags.get(dep.getKey());
            check(parent!=null&&parent.config.variations.containsKey(dep.getValue()));
            height=Math.max(height,depth(dep.getKey(),path,depths)+1);
        }
        check(height<=32);
        path.remove(key);
        depths.put(key,height);
        return height;
    }

    public Set<String> impact(String key){
        Set<String> seen=new TreeSet<>();
        var queue=new ArrayDeque<String>();
        queue.add(key);
        while(!queue.isEmpty()){
            var dep=queue.remove();
            flags.forEach((name,s)->{if(s.config.requires.containsKey(dep)&&seen.add(name))queue.add(name);});
        }
        return seen;
    }

    public Decision evaluate(String key,Subject user){
        long start=System.nanoTime();
        if(!flags.containsKey(key))return new Decision(null,null,"FLAG_NOT_FOUND",null,0,System.nanoTime()-start);
        if(user==null||user.id==null||user.id.isBlank()||user.id.length()>256||user.attributes==null||user.attributes.size()>64||
           user.attributes.values().stream().anyMatch(v->v==null||v.length()>256))
            return new Decision(null,null,"INVALID_CONTEXT",null,0,System.nanoTime()-start);
        var attrs=new HashMap<>(user.attributes);
        attrs.put("userId",user.id);
        return resolve(key,attrs,new HashMap<>());
    }

    private Decision resolve(String key,Map<String,String> attrs,Map<String,Decision> memo){
        if(memo.containsKey(key))return memo.get(key);
        long start=System.nanoTime();
        var s=flags.get(key);
        var c=s.config;
        String id=attrs.get("userId"),variation=c.off,rule=null,reason;
        if(c.killed)reason="EMERGENCY_OVERRIDE";
        else if(c.archived())reason="ARCHIVED";
        else if(!c.enabled)reason="FLAG_DISABLED";
        else if(c.requires.entrySet().stream().anyMatch(e->!e.getValue().equals(resolve(e.getKey(),attrs,memo).variation)))
            reason="PREREQUISITE_FAILED";
        else if(c.individuals.containsKey(id)){
            variation=c.individuals.get(id);
            reason="TARGET_MATCH";
        }else{
            variation=c.fallback;
            reason="DEFAULT_VARIATION";
            for(var r:c.rules){
                if(r.any?r.conditions.stream().anyMatch(t->t.matches(attrs)):r.conditions.stream().allMatch(t->t.matches(attrs))){
                    variation=r.variation;
                    rule=r.id;
                    reason="RULE_MATCH";
                    break;
                }
            }
            if(rule==null&&!c.weights.isEmpty()){
                int bucket=Allocation.bucket(project,environment,key,c.salt,id);
                for(var w:c.weights){
                    bucket-=w.points;
                    if(bucket<0){
                        variation=w.variation;
                        reason=c.experiment?"EXPERIMENT_ASSIGNMENT":"PERCENTAGE_ROLLOUT";
                        break;
                    }
                }
            }
        }
        var decision=new Decision(variation,c.variations.get(variation),reason,rule,s.version,System.nanoTime()-start);
        memo.put(key,decision);
        return decision;
    }
}

