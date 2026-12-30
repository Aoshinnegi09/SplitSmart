import {chromium} from "playwright-core";
import {preview} from "vite";
import assert from "node:assert/strict";
const server=await preview({preview:{host:"127.0.0.1",port:4173,strictPort:true}});
let browser;
try {
 browser=await chromium.launch({channel:process.env.BROWSER_CHANNEL||"msedge",headless:true,args:["--disable-gpu"]});
 for(const [name,width,height] of [["desktop",1366,880],["mobile",390,844]]){
   const page=await browser.newPage({viewport:{width,height}});
   const errors=[];
   page.on("pageerror",e=>errors.push(e.message));
   await page.goto("http://127.0.0.1:4173");
   await page.getByRole("button",{name:"Create an account"}).click();
   await page.getByRole("button",{name:"Register"}).waitFor();
   await page.getByRole("button",{name:"Use an existing account"}).click();
   await page.getByLabel("Visitor ID").fill("उदय");
   const slider=page.getByRole("slider");
   await slider.press("End");
   await page.getByText(/Included · Bucket/).waitFor();
   await slider.press("Home");
   await page.getByText(/Excluded · Bucket/).waitFor();
   await slider.press("End");
   await slider.press("PageDown");
   await page.evaluate(()=>{document.activeElement.blur();window.scrollTo(0,0)});
   await page.waitForFunction(()=>!document.body.innerText.includes("Checking API"));
   assert.ok(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth));
   assert.deepEqual(errors,[]);
   await page.screenshot({path:"../docs/screenshots/preview-"+name+".png",fullPage:true});
   console.log(name,"passed");
   await page.close();
 }
} finally {await browser?.close();await server.close()}
