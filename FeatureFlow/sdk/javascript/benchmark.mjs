import {Offline} from "./offline.mjs";
import {createServer} from "node:http";
import {readFileSync} from "node:fs";
import {randomUUID} from "node:crypto";
import {once} from "node:events";
const fixture=readFileSync(new URL("../golden.json",import.meta.url));
const server=createServer((req,res)=>res.end(fixture));
server.listen(0,"127.0.0.1");
await once(server,"listening");
const client=new Offline("http://127.0.0.1:"+server.address().port,"SERVER_"+randomUUID(),60000);
try {
  if(!await client.refresh())throw Error("Fixture load failed");
  for(let i=0;i<1000;i++)client.get("checkout","उदय",false);
  const n=10000,times=[];
  let errors=0;
  const cpu=process.cpuUsage(),start=process.hrtime.bigint();
  for(let i=0;i<n;i++){
    const tick=process.hrtime.bigint();
    if(!client.get("checkout","उदय",false))errors++;
    times.push(Number(process.hrtime.bigint()-tick));
  }
  const elapsed=Number(process.hrtime.bigint()-start);
  const usage=process.cpuUsage(cpu),heap=process.memoryUsage().heapUsed;
  times.sort((a,b)=>a-b);
  console.log(JSON.stringify({n,errors,medianNs:times[4999],p95Ns:times[9499],p99Ns:times[9899],
    perSecond:Math.round(n*1e9/elapsed),cpuMicros:usage.user+usage.system,heapBytes:heap}));
  if(errors)process.exitCode=1;
} finally {client.close();server.close()}
