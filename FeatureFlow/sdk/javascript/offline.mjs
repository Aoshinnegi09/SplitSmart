import {evaluate} from "./target.mjs";
import {createHash} from "node:crypto";
export function bucket(...parts){
  const hash=createHash("sha256");
  for(const part of parts){
    const length=Buffer.alloc(4);
    length.writeUInt32BE(Buffer.byteLength(part));
    hash.update(length).update(part);
  }
  return hash.digest().readUInt32BE()%10000;
}
const kind=x=>x===null?"null":Array.isArray(x)?"array":typeof x;
function valid(s,old){
  if(s?.schema!==1||!Number.isSafeInteger(s.revision)||s.revision<0||
    typeof s.project!=="string"||!s.project||typeof s.environment!=="string"||!s.environment||
    kind(s.flags)!=="object")return false;
  if(old&&(old.project!==s.project||old.environment!==s.environment||old.revision>s.revision))return false;
  return Object.entries(s.flags).every(([k,f])=>{
    let total=0;
    return /^[a-z][a-z0-9-]{0,79}$/.test(k)&&Number.isSafeInteger(f.version)&&f.version>0&&
      f.version<=s.revision&&f.version>=(old?.flags[k]?.version??0)&&typeof f.salt==="string"&&
      f.fallback!=null&&Array.isArray(f.weights)&&f.weights.every(w=>Number.isInteger(w.points)&&
      w.points>=0&&(total+=w.points)<=10000&&kind(w.value)===kind(f.fallback));
  });
}
export class Offline {
  #url; #key; #timer; #flight; #data; #closed=false; #abort=new AbortController();
  #until=0; #age;
  constructor(base,key,intervalMs=30000,maxAgeMs=300000){
    if(!Number.isSafeInteger(maxAgeMs)||maxAgeMs<=0)throw Error("Invalid expiry");
    this.#age=maxAgeMs;
    const url=new URL(base);
    if(typeof window!=="undefined"||!key.startsWith("SERVER_")||
      (url.protocol!=="https:"&&!(url.protocol==="http:"&&["localhost","127.0.0.1"].includes(url.hostname)))||
      !Number.isInteger(intervalMs)||intervalMs<1000||intervalMs>2147483647)throw Error("Invalid offline configuration");
    this.#url=url.origin+"/api/sdk/snapshot";this.#key=key;
    this.#timer=setInterval(()=>this.refresh(),intervalMs);
    this.#timer.unref();
  }
  refresh(){
    if(this.#closed)return Promise.resolve(false);
    return this.#flight??=this.#fetch().finally(()=>{this.#flight=undefined});
  }
  async #fetch(){
    for(let i=0;i<2&&!this.#closed;i++){
      try{
        const res=await fetch(this.#url,{method:"POST",redirect:"error",headers:{"X-FeatureFlow-Key":this.#key,"X-Flow-Context":"true"},
          signal:AbortSignal.any([this.#abort.signal,AbortSignal.timeout(1500)])});
        if(res.status===401||res.status===403){this.#data=undefined;return false}
        if(res.status>=500){await res.body?.cancel();continue}
        if(!res.ok)return false;
        const data=await res.json();
        if(this.#closed||!valid(data,this.#data))return false;
        if(this.#data?.revision!==data.revision)this.#data=data;
        this.#until=performance.now()+this.#age;
        return true;
      }catch{}
    }
    return false;
  }
  get(key,id,fallback,attributes={}){
    const s=this.#data;
    if(performance.now()>=this.#until||!s||!Object.hasOwn(s.flags,key)||typeof id!=="string"||!id.trim()||id.length>256)return fallback;
    const f=s.flags[key];
    let b=bucket(s.project,s.environment,key,f.salt,id),value=f.fallback;
    for(const w of f.weights)if((b-=w.points)<0){value=w.value;break}
    if(f.target){
      try{value=evaluate(s,key,id,attributes,bucket)}catch{return fallback}
    }
    return kind(value)===kind(fallback)?structuredClone(value):fallback;
  }
  close(){this.#closed=true;this.#abort.abort();clearInterval(this.#timer);this.#data=undefined}
}
