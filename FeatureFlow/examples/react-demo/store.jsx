import React,{useState} from "react";
import {createRoot} from "react-dom/client";
import "./store.css";

const products=[["01","Lavender journal",12],["02","Petal postcards",6],["03","Mint bookmark",3]]
async function post(path,data){
 const r=await fetch("/demo/"+path,{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(data),signal:AbortSignal.timeout(8000)});
 if(!r.ok)throw Error("Store service unavailable");
 return r.json()
}
function Store(){
 const [id,set]=useState("shopper-42"),[offer,show]=useState(),[status,say]=useState(""),[busy,lock]=useState(false)
 const [country,region]=useState("IN"),[plan,level]=useState("premium"),[cart,update]=useState([1,0,0])
 const total=products.reduce((sum,p,i)=>sum+p[2]*cart[i],0)
 function invalidate(){show(undefined);say("")}
 function adjust(i,d){update(cart.map((n,k)=>i===k?Math.max(0,Math.min(25,n+d)):n));invalidate()}
 async function submit(purchase){
   lock(true);say("")
   try{
    if(purchase){
      const event=await post("purchase",{visitor:id,version:offer.version});
      say(event.tracked?"Demo purchase tracked":"Demo completed. No matching active experiment exposure.")
      show(undefined);update([0,0,0])
    }else{
      const data=await post("checkout",{id,attributes:{plan,country}});
      show(data);say(data.online?"Live evaluation":"SDK fallback")
    }
   }catch{show(undefined);say("Check the demo service on port 8090.")}
   finally{lock(false)}
 }
 return <main><small>ORCHID STORE · SYNTHETIC DEMO</small><h1>Paper & petals</h1>
 <p>Choose a visitor and evaluate checkout. Orders have no financial effect.</p>
 <fieldset disabled={busy}>
 <div className="row"><label>Visitor ID<input value={id} maxLength={128} onChange={e=>{set(e.target.value);invalidate()}}/></label>
 <label>Country<select value={country} onChange={e=>{region(e.target.value);invalidate()}}>{["IN","GB","US"].map(c=><option key={c}>{c}</option>)}</select></label>
 <label>Plan<select value={plan} onChange={e=>{level(e.target.value);invalidate()}}><option>premium</option><option>free</option></select></label></div>
 {plan==="premium"&&<aside>Premium visitor · complimentary gift wrap</aside>}
 {products.map(([code,name,price],i)=><div className="row item" key={code}><strong>{name} · ${price}</strong>
 <button aria-label={"Remove "+name} disabled={!cart[i]} onClick={()=>adjust(i,-1)}>−</button>{cart[i]}
 <button aria-label={"Add "+name} disabled={cart[i]===25} onClick={()=>adjust(i,1)}>+</button></div>)}
 <div className="row"><h2>Cart · ${total}</h2><button disabled={!total||!id.trim()} onClick={()=>submit(false)}>View checkout</button></div>
 {offer&&<section><h2>{offer.quick?"Express checkout":"Standard checkout"}</h2><p>Order total ${total} · Configuration v{offer.version}</p>
 {!offer.quick&&<p>Review your sample order before confirming.</p>}
 <button className={offer.quick?"express":""} onClick={()=>submit(true)}>{offer.quick?"Buy in one click":"Confirm sample order"}</button></section>}
 </fieldset><p role="status">{busy?"Working…":status}</p></main>
}
createRoot(document.getElementById("root")).render(<Store/>);
