import {test} from "node:test";
import assert from "node:assert/strict";
import {readFileSync} from "node:fs";
import {createServer} from "node:http";
import {randomUUID} from "node:crypto";
import {once} from "node:events";
import {Offline,bucket} from "./offline.mjs";

test("offline allocation, stale response, outage, recovery and revocation",async()=>{
  const body=JSON.parse(readFileSync(new URL("../golden.json",import.meta.url)));
  let status=200,calls=0;
  const server=createServer((req,res)=>{calls++;res.writeHead(status);res.end(JSON.stringify(body))});
  server.listen(0,"127.0.0.1");await once(server,"listening");
  const base="http://127.0.0.1:"+server.address().port;
  assert.throws(()=>new Offline(base,"PUBLIC_"+randomUUID()));
  const client=new Offline(base,"SERVER_"+randomUUID());
  try{
    assert.equal(bucket("shop","dev","checkout","v1","उदय"),8668);
    assert.deepEqual(await Promise.all([client.refresh(),client.refresh()]),[true,true]);
    assert.equal(calls,1);
    status=503;assert.equal(await client.refresh(),false);assert.equal(calls,3);
    assert.equal(client.get("checkout","उदय",false),true);
    assert.equal(client.get("control","a",""),"classic");
    assert.equal(client.get("checkout","उदय","wrong"),"wrong");
    status=200;body.revision=1;assert.equal(await client.refresh(),false);
    body.revision=3;body.flags.checkout.version=2;body.flags.checkout.weights[0].points=8668;
    assert.equal(await client.refresh(),true);
    assert.equal(client.get("checkout","उदय",true),false);
    status=403;await client.refresh();assert.equal(client.get("control","a","empty"),"empty");
  }finally{client.close();server.close()}
  assert.equal(await client.refresh(),false);
});

test("offline context applies ordered rules, prerequisites, values and expiry",async()=>{
 const sample=readFileSync(new URL("../context.json",import.meta.url));
 const server=createServer((req,res)=>res.end(sample));
 server.listen(0,"127.0.0.1");await once(server,"listening");
 const client=new Offline("http://127.0.0.1:"+server.address().port,"SERVER_"+randomUUID(),60000,500);
 try{
   assert.ok(await client.refresh());
   const attrs={country:"IN",version:"1.10.0",email:"x@example.test",value:"2.01"};
   assert.equal(client.get("gate","id",false,attrs),true);
   assert.equal(client.get("label","id","default",attrs),"early");
   assert.equal(client.get("label","id","default",{country:"IN"}),"later");
   assert.equal(client.get("label","id","default"),"closed");
   assert.equal(client.get("price","id",-1,attrs),3);
   assert.deepEqual(client.get("layout","id",{},attrs),{theme:"mint"});
   await new Promise(resolve=>setTimeout(resolve,510));
   assert.equal(client.get("label","id","default",attrs),"default");
 }finally{client.close();server.close()}
});
