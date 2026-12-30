export class FeatureFlow {
  #key; #base; #closed=false; #healthy=false; #last=new Map();
  constructor(base,key){
    const url=new URL(base);
    if(url.protocol!=="https:"&&!["127.0.0.1","localhost"].includes(url.hostname))throw Error("HTTPS required");
    if(!/^(SERVER|PUBLIC)_/.test(key)||typeof window!=="undefined"&&!key.startsWith("PUBLIC_"))throw Error("Invalid SDK key type");
    this.#key=key;
    this.#base=url.origin+"/api/sdk/";
  }
  get healthy(){return this.#healthy&&!this.#closed}
  close(){this.#closed=true;this.#key="";this.#last.clear()}
  async #send(path,data){
    for(let i=0;i<3&&!this.#closed;i++){
      if(i)await new Promise(resolve=>setTimeout(resolve,100*2**(i-1)));
      if(this.#closed)break;
      try{
        const res=await fetch(this.#base+path,{method:"POST",redirect:"error",credentials:"omit",
          headers:{"Content-Type":"application/json","X-FeatureFlow-Key":this.#key},
          body:JSON.stringify(data),signal:AbortSignal.timeout(1500)});
        if(res.ok){
          const result=path==="convert"?true:await res.json();
          if(this.#closed)break;
          this.#healthy=true;
          return result;
        }
        if(res.status<500){this.#last.clear();break}
      }catch{ /* Retry transport errors within the attempt budget. */ }
    }
    this.#healthy=false;
    return null;
  }
  async batch(keys,subject,expose=false){
    if(this.#closed)return {};
    const cacheKey=JSON.stringify([keys,subject]);
    const data=await this.#send("batch",{keys,subject,expose});
    if(data){
      if(this.#last.size>=128)this.#last.delete(this.#last.keys().next().value);
      this.#last.set(cacheKey,{until:Date.now()+60000,data:structuredClone(data)});
      return data;
    }
    const saved=this.#last.get(cacheKey);
    return saved&&saved.until>Date.now()?structuredClone(saved.data):{};
  }
  async get(key,subject,fallback,expose=false){
    const value=(await this.batch([key],subject,expose))[key]?.value;
    return value!=null&&typeof value===typeof fallback&&Array.isArray(value)===Array.isArray(fallback)?value:fallback;
  }
  async convert(key,version,visitor,metric){
    return !!await this.#send("convert",{key,version,visitor,metric});
  }
}
