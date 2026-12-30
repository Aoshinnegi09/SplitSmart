import {test} from "node:test";
import assert from "node:assert/strict";
import {FeatureFlow} from "./client.mjs";
test("typed fallbacks, retry, authorization loss and shutdown",async t=>{
 const client=new FeatureFlow("http://127.0.0.1","PUBLIC_"+crypto.randomUUID());
 const visitor={id:"a",attributes:{}};
 let status=200;
 const fetch=t.mock.method(globalThis,"fetch",async()=>Response.json({flag:{value:true,version:1}},{status}));
 assert.equal(await client.get("flag",visitor,false),true);
 assert.equal(await client.get("flag",visitor,"fallback"),"fallback");
 status=503;
 assert.equal(await client.get("flag",visitor,false),true);
 assert.equal(fetch.mock.callCount(),5);
 assert.equal(client.healthy,false);
 status=401;
 assert.equal(await client.get("flag",visitor,false),false);
 client.close();
 assert.deepEqual(await client.batch(["flag"],visitor),{});
});
