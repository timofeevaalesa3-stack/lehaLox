const cfg=window.LEHALOX_CONFIG, $=id=>document.getElementById(id);
const configured=cfg&&cfg.SUPABASE_URL.startsWith("https://")&&cfg.SUPABASE_ANON_KEY.startsWith("ey");
const db=configured?supabase.createClient(cfg.SUPABASE_URL,cfg.SUPABASE_ANON_KEY):null;
let adminPassword="";
async function invoke(action,extra={}){if(!db)throw Error("Сначала настрой Supabase в config.js");const {data,error}=await db.functions.invoke("game-api",{body:{action,password:adminPassword,...extra}});if(error)throw error;if(!data?.ok)throw Error(data?.error||"Ошибка");return data;}
$("loginBtn").onclick=async()=>{adminPassword=$("password").value;try{await invoke("admin_check");$("login").classList.add("hidden");$("panel").classList.remove("hidden");$("loginStatus").textContent="";}catch(e){$("loginStatus").textContent=e.message;adminPassword="";}};
$("credit").onclick=async()=>{const id=$("target").value.trim(),amount=Number($("amount").value);if(!/^\d{6}$/.test(id)||!Number.isSafeInteger(amount)||amount<1){$("result").textContent="Проверь ID и количество монет.";return;}try{const d=await invoke("admin_credit",{target_id:id,amount});$("result").textContent=`Готово. Игроку ${id} начислено ${amount}. Новый баланс: ${d.balance}`;}catch(e){$("result").textContent=e.message;}};
$("logout").onclick=()=>{adminPassword="";$("panel").classList.add("hidden");$("login").classList.remove("hidden");$("password").value="";};
