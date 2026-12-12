const cfg=window.LEHALOX_CONFIG;
const configured=cfg&&cfg.SUPABASE_URL.startsWith("https://")&&cfg.SUPABASE_ANON_KEY.startsWith("ey");
const db=configured?supabase.createClient(cfg.SUPABASE_URL,cfg.SUPABASE_ANON_KEY):null;
const $=id=>document.getElementById(id);
let playerId=localStorage.getItem("lehalox_player_id");
if(!playerId){playerId=String(Math.floor(100000+Math.random()*900000));localStorage.setItem("lehalox_player_id",playerId);}
let balance=0;
const products=[["FPV-дрон",0],["Гербера 1",50],["Шахед",75],["Герань 3",125],["Ударная ракета",200],["Тепловизор",45]];
let owned=["FPV-дрон"], movement={};
$("pid").textContent=playerId;
function paint(){ $("coins").textContent=balance; }
async function call(action,extra={}){if(!db)throw Error("Сначала настрой Supabase в public/config.js");const {data,error}=await db.functions.invoke("game-api",{body:{action,player_id:playerId,...extra}});if(error)throw error;if(!data?.ok)throw Error(data?.error||"Ошибка сервера");return data;}
async function refresh(){try{const d=await call("balance");balance=d.balance;paint();}catch(e){$("status").textContent=e.message;}}
$("play").onclick=()=>{$("arena").classList.remove("hidden");$("store").classList.add("hidden");};
$("shop").onclick=()=>{$("store").classList.remove("hidden");$("arena").classList.add("hidden");renderShop();};
$("close").onclick=()=>{$("store").classList.add("hidden");};
$("back").onclick=()=>{$("arena").classList.add("hidden");};
function renderShop(){$("items").innerHTML=products.map(([n,p])=>`<div class="item"><span>${n} · ${p?p+" монет":"стартовый"}</span><button data-item="${n}" ${owned.includes(n)?"disabled":""}>${owned.includes(n)?"Есть":p?"Купить":"Стартовый"}</button></div>`).join("");}
$("items").onclick=async e=>{const n=e.target.dataset.item,p=products.find(x=>x[0]===n)?.[1];if(!n||owned.includes(n)||balance<p)return;try{const d=await call("buy",{item:n,cost:p});balance=d.balance;owned.push(n);paint();renderShop();}catch(err){alert(err.message);}};
document.querySelectorAll("[data-move]").forEach(b=>{b.onpointerdown=()=>movement[b.dataset.move]=true;b.onpointerup=b.onpointerleave=()=>movement[b.dataset.move]=false;});
$("interact").onclick=async()=>{const reward=movement.forward?15:movement.left?5:movement.right?35:5;try{const d=await call("earn",{reward});balance=d.balance;paint();$("status").textContent="Получено "+reward+" монет. Баланс: "+balance;}catch(e){$("status").textContent=e.message;}};
refresh();setInterval(refresh,12000);renderShop();
