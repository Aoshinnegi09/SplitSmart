function decimal(value){
  const m=/^([+-]?)(?:(\d+)(?:\.(\d*))?|\.(\d+))(?:[eE]([+-]?\d+))?$/.exec(value);
  if(!m||Math.abs(Number(m[5]||0))>2147483647)throw Error();
  const digits=((m[2]||"")+(m[3]||m[4]||"")).replace(/^0+/,"");
  return [digits?(m[1]==="-"?-1:1):0,digits.length-(m[3]||m[4]||"").length+Number(m[5]||0),digits.replace(/0+$/,"")];
}
function compare(a,b,version){
  if(version){
    const parse=x=>{
      if(!/^(0|[1-9]\d{0,8})(\.(0|[1-9]\d{0,8})){2}$/.test(x))throw Error();
      return x.split(".").map(Number);
    };
    const x=parse(a),y=parse(b);
    return x[0]-y[0]||x[1]-y[1]||x[2]-y[2];
  }
  const [s,e,d]=decimal(a),[t,f,g]=decimal(b);
  return s-t||s*(e-f||(d===g?0:d>g?1:-1));
}
function match({op,field,values},attrs){
  if(!Object.hasOwn(attrs,field))return false;
  const a=attrs[field],b=values[0];
  switch(op){
    case "EXISTS":return true;
    case "EQ":return a===b;
    case "NE":return a!==b;
    case "IN":return values.includes(a);
    case "NOT_IN":return !values.includes(a);
    case "STARTS":return a.startsWith(b);
    case "ENDS":return a.endsWith(b);
    case "CONTAINS":return a.includes(b);
  }
  let c;
  try{c=compare(a,b,op.startsWith("VERSION_"))}catch{return false}
  switch(op.replace(/^VERSION_/,"")){
    case "GT":return c>0;
    case "GTE":return c>=0;
    case "LT":return c<0;
    case "LTE":return c<=0;
    default:throw Error();
  }
}
export function evaluate(snapshot,key,id,attributes,bucket){
  if(!attributes||Object.keys(attributes).length>64||Object.values(attributes).some(v=>typeof v!=="string"||v.length>256))throw Error();
  const attrs={...attributes,userId:id},memo=new Map();
  function resolve(k){
    if(memo.has(k)){
      if(!memo.get(k))throw Error();
      return memo.get(k);
    }
    memo.set(k,null);
    if(!Object.hasOwn(snapshot.flags,k))throw Error();
    const f=snapshot.flags[k],t=f.target;
    let name=t.off;
    if(Object.entries(t.requires).every(([parent,want])=>resolve(parent)===want)){
      name=t.individuals[id]&&Object.hasOwn(t.individuals,id)?t.individuals[id]:null;
      if(!name){
        const rule=t.rules.find(r=>r.conditions[r.any?"some":"every"](c=>match(c,attrs)));
        name=rule?.variation??t.fallback;
        if(!rule){
          let n=bucket(snapshot.project,snapshot.environment,k,f.salt,id);
          for(const w of t.weights)if((n-=w.points)<0){name=w.variation;break}
        }
      }
    }
    if(!Object.hasOwn(t.variations,name))throw Error();
    memo.set(k,name);return name;
  }
  return snapshot.flags[key].target.variations[resolve(key)];
}
