const initialized=new WeakSet()

const hash=async s=>Array.from(new Uint8Array(await crypto.subtle.digest('SHA-256',new TextEncoder().encode(s))),x=>x.toString(16).padStart(2,'0')).join('')
const fail=status=>new Response(null,{status,headers:{'Cache-Control':'no-store'}})
const reply=x=>Response.json(x,{headers:{'Cache-Control':'no-store'}})
const uuid=x=>typeof x==='string'&&/^[a-f0-9-]{36}$/.test(x)
const code=x=>typeof x==='string'&&/^[a-f0-9]{24}$/.test(x)
const valid=x=>typeof x==='string'&&x.trim()&&x.length<=120
export default {async fetch(r,{DB,INITIAL_HASH:initial,ADMIN_HASH:owner}){
 if(!DB)return new Response('Bind the D1 database as DB',{status:503})
 if(![initial,owner].every(x=>typeof x==='string'&&/^[a-f0-9]{64}$/.test(x))||initial===owner)return fail(503)
 if(new URL(r.url).pathname!='/lista'){
  try{await DB.prepare('SELECT 1').all();return new Response('MaravilhaBasket 2.6 | D1 OK',{headers:{'Cache-Control':'no-store'}})}
  catch{return fail(503)}
 }
 if(r.method!=='POST')return fail(405)
 if(Number(r.headers.get('content-length'))>16000000)return fail(413)
 const q=(sql,...args)=>args.length?DB.prepare(sql).bind(...args):DB.prepare(sql)
 const rows=async(...a)=>(await q(...a).all()).results
 const now=Date.now(),day=Math.floor(now/86400000)
 const key=r.headers.get('X-Cesto')||''
 const token=r.headers.get('X-Device')||''
 const admin=r.headers.get('X-Admin')||''
 const ip=await hash(r.headers.get('CF-Connecting-IP')||'unknown')
 const slot=Math.floor(now/600000)
 if(!initialized.has(DB)){
 await DB.batch([
 q('CREATE TABLE IF NOT EXISTS mb_copies(k TEXT PRIMARY KEY,stamp INTEGER,data TEXT)'),
 q('CREATE TABLE IF NOT EXISTS mb_parts(k TEXT,part INTEGER,data TEXT,PRIMARY KEY(k,part))'),
 q('CREATE TABLE IF NOT EXISTS mb_config(k TEXT PRIMARY KEY,v TEXT)'),
 q('CREATE TABLE IF NOT EXISTS mb_devices(id TEXT PRIMARY KEY,secret TEXT UNIQUE,label TEXT,stamp INTEGER)'),
 q('CREATE TABLE IF NOT EXISTS mb_limit(ip TEXT PRIMARY KEY,windowid INTEGER,n INTEGER)')])
 await DB.batch([q('CREATE TABLE IF NOT EXISTS items(id TEXT PRIMARY KEY,name TEXT,done INTEGER DEFAULT 0)'),q('CREATE TABLE IF NOT EXISTS trips(id TEXT PRIMARY KEY,stamp INTEGER,contents TEXT)')])
 await q("INSERT OR IGNORE INTO mb_config VALUES('session_start',?)",String(now)).run()
 initialized.add(DB)
 }
 const family=(await rows("SELECT v FROM mb_config WHERE k='family'"))[0]?.v||initial
 const active="max(stamp,CAST((SELECT v FROM mb_config WHERE k='session_start') AS INTEGER))>?"
 const cutoff=now-90*86400000
 const device=token?(await rows('SELECT id FROM mb_devices WHERE secret=? AND '+active,await hash(token),cutoff))[0]:null
 const authorized=!!device||code(key)&&await hash(key)===family
 const managing=!!admin&&await hash(admin)===owner
 if((!authorized&&!managing)||(admin&&!managing)){
  const [,attempt]=await DB.batch([q('DELETE FROM mb_limit WHERE windowid<?',slot),
   q('INSERT INTO mb_limit VALUES(?,?,1) ON CONFLICT(ip) DO UPDATE SET n=n+1 WHERE windowid=excluded.windowid AND n<10',ip,slot)])
  return fail(attempt.meta.changes?403:429)
 }
 if((!device||admin)&&(await rows('SELECT n FROM mb_limit WHERE ip=? AND windowid=?',ip,slot))[0]?.n>=10)return fail(429)
 let body
 try{const raw=await r.text();if(raw.length>(managing?16000000:200000))return fail(413);body=JSON.parse(raw)}catch{return fail(400)}
 if(!body||typeof body!=='object')return fail(400)
 const {op,id,name,done,items,carry=[],names}=body
 if(managing){
  if(op==='export'){
   const [list,history]=await DB.batch([
    q('SELECT id,name,done FROM items ORDER BY rowid'),
    q('SELECT id,stamp,contents FROM trips ORDER BY stamp DESC')])
   return reply([{format:'MaravilhaBasket',version:1,exportedAt:now,items:list.results,
    trips:history.results.map(t=>({id:t.id,stamp:t.stamp,items:JSON.parse(t.contents)}))}])
  }
  if(op==='import'){
   const copy=body.data
   if(copy?.format!=='MaravilhaBasket'||copy.version!==1||!Array.isArray(copy.trips))return fail(400)
   const clean=a=>{
    if(!Array.isArray(a)||new Set(a.map(x=>x?.id)).size!==a.length)throw Error()
    return a.map(x=>{
     if(!uuid(x?.id)||!valid(x.name)||![0,1].includes(x.done))throw Error()
     return {id:x.id,name:x.name,done:x.done}
    })
   }
   let list,history
   try{
    list=clean(copy.items)
    if(new Set(copy.trips.map(t=>t.id)).size!==copy.trips.length)throw Error()
    history=copy.trips.map(t=>{
     if(!uuid(t.id)||!Number.isSafeInteger(t.stamp)||t.stamp<0||t.stamp>8640000000000000)throw Error()
     const contents=JSON.stringify(clean(t.items))
     if(new TextEncoder().encode(contents).length>1000000)throw Error()
     return {id:t.id,stamp:t.stamp,contents}
    })
   }catch{return fail(400)}
   const commands=[]
   function chunks(data,sql){
    let part=[],size=0
    for(const x of data){
     const n=new TextEncoder().encode(JSON.stringify(x)).length+1
     if(size+n>1400000&&part.length){commands.push(q(sql,JSON.stringify(part)));part=[];size=0}
     part.push(x);size+=n
    }
    if(part.length)commands.push(q(sql,JSON.stringify(part)))
   }
   chunks(list,"INSERT OR IGNORE INTO items(id,name,done) SELECT json_extract(value,'$.id'),json_extract(value,'$.name'),json_extract(value,'$.done') FROM json_each(?)")
   const count=commands.length
   chunks(history,"INSERT OR IGNORE INTO trips(id,stamp,contents) SELECT json_extract(value,'$.id'),json_extract(value,'$.stamp'),json_extract(value,'$.contents') FROM json_each(?)")
   const results=commands.length?await DB.batch(commands):[]
   const changes=a=>a.reduce((n,x)=>n+x.meta.changes,0)
   return reply([{items:changes(results.slice(0,count)),trips:changes(results.slice(count))}])
  }

  if(op==='devices')return reply(await rows('SELECT id,label,stamp FROM mb_devices WHERE '+active+' ORDER BY stamp DESC',cutoff))
  if(op==='rotate'&&code(body.next)&&await hash(body.next)!==family&&await hash(body.next)!==initial){
   if(body.remove!=='all'&&body.remove!==''&&!uuid(body.remove))return fail(400)
   const commands=[q("INSERT OR REPLACE INTO mb_config VALUES('family',?)",await hash(body.next))]
   if(body.remove==='all')commands.push(q('DELETE FROM mb_devices'))
   else if(body.remove)commands.push(q('DELETE FROM mb_devices WHERE id=?',body.remove))
   await DB.batch(commands)
   return reply([])
  }
  if(op==='backups'){
   return reply(await rows('SELECT k AS key,stamp FROM mb_copies ORDER BY stamp DESC'))
  }
  if(op==='recover'&&/^basket\/(day|trip)\d{1,2}$/.test(body.file)){
   const [header,parts]=await DB.batch([q('SELECT data FROM mb_copies WHERE k=?',body.file),q('SELECT data FROM mb_parts WHERE k=? ORDER BY part',body.file)])
   if(!header.results.length)return fail(404)
   const copy=JSON.parse(header.results[0].data+parts.results.map(p=>p.data).join(''))
   const commands=[...copy.items.map(x=>q('INSERT OR IGNORE INTO items VALUES(?,?,?)',x.id,x.name,x.done)),...copy.trips.map(x=>q('INSERT OR IGNORE INTO trips VALUES(?,?,?)',x.id,x.stamp,x.contents))]
   for(let i=0;i<commands.length;i+=40)await DB.batch(commands.slice(i,i+40))
   return reply([])
  }
  return fail(400)
 }
 if(!['enroll','logout','list','history','add','many','check','finish','clear','delete','removeItem','removeTrip'].includes(op))return fail(400)
 if(op==='enroll'){
  if(device||typeof body.secret!=='string'||!/^[a-f0-9]{64}$/.test(body.secret)||!valid(name)||!uuid(id))return fail(400)
  const result=await q("INSERT INTO mb_devices SELECT ?,?,?,? WHERE COALESCE((SELECT v FROM mb_config WHERE k='family'),?)=?",id,await hash(body.secret),name,now,initial,family).run()
  return result.meta.changes?reply([]):fail(403)
 }
 if(op==='logout'&&device){await q('DELETE FROM mb_devices WHERE id=?',device.id).run();return reply([])}
 async function backup(file){
  const [a,b]=await DB.batch([q('SELECT * FROM items'),q('SELECT * FROM trips ORDER BY stamp DESC LIMIT 50')])
  const snapshot=JSON.stringify({stamp:now,items:a.results,trips:b.results})
  const k='basket/'+file
  const commands=[q('DELETE FROM mb_parts WHERE k=?',k)]
  // Keep each UTF-8 chunk within 1.5 MB without splitting surrogate pairs.
  for(let start=0,part=0;start<snapshot.length;part++){
   let end=Math.min(start+500000,snapshot.length)
   if(/[\uD800-\uDBFF]/.test(snapshot[end-1]))end--
   const data=snapshot.slice(start,end)
   commands.push(part?q('INSERT INTO mb_parts VALUES(?,?,?)',k,part,data):q('INSERT OR REPLACE INTO mb_copies VALUES(?,?,?)',k,now,data))
   start=end
  }
  await DB.batch(commands)
 }
 if((await rows("SELECT v FROM mb_config WHERE k='day'"))[0]?.v!==String(day)){
  try{await backup('day'+day%30);await q("INSERT OR REPLACE INTO mb_config VALUES('day',?)",String(day)).run()}
  catch{console.error('Daily backup failed')}
 }
 const recent='SELECT * FROM trips ORDER BY stamp DESC LIMIT 50'
 if(op==='history')return reply(await rows(recent))
 if(op==='removeTrip'){
  if(!device)return fail(403)
  if(body.confirm!==true||!uuid(id)||!Number.isSafeInteger(body.stamp)||body.stamp<0)return fail(400)
  const [removed,history]=await DB.batch([
   q('DELETE FROM trips WHERE id=? AND stamp=? AND EXISTS (SELECT 1 FROM mb_devices WHERE id=? AND secret=? AND '+active+')',
     id,body.stamp,device.id,await hash(token),cutoff),
   q(recent)])
  return removed.meta.changes===1?reply(history.results):fail(409)
 }
 if(op==='delete'||op==='clear')return fail(403)
 if(op==='check'&&typeof done!=='boolean')return fail(400)
 if(op==='finish'){
  if(!Array.isArray(items)||!items.length||!Array.isArray(carry)||!items.every(x=>uuid(x?.id)&&[0,1].includes(x.done))||!carry.every(v=>items.some(x=>x.id===v&&!x.done)))return fail(400)
  const counter=(await rows('SELECT count(*) n FROM trips'))[0].n
  try{await backup('trip'+counter%12)}catch{return fail(503)}
 }
if(op!=='list'&&!uuid(id))return fail(400)
const snapshot="SELECT json_group_array(json_object('id',id,'name',name,'done',done)) FROM items"
if(op==='finish'){
 if(!Array.isArray(items)||!items.length||!Array.isArray(carry)||!carry.every(uuid))return fail(400)
 const data=JSON.stringify(items), trip=crypto.randomUUID()
 const [result]=await DB.batch([
 q("INSERT OR IGNORE INTO trips SELECT ?,?,("+snapshot+") WHERE (SELECT count(*) FROM items)=? AND NOT EXISTS (SELECT 1 FROM items i WHERE NOT EXISTS (SELECT 1 FROM json_each(?) j WHERE json_extract(j.value,'$.id')=i.id AND json_extract(j.value,'$.done')=i.done))",trip,Date.now(),items.length,data),
 q('DELETE FROM items WHERE EXISTS(SELECT 1 FROM trips WHERE id=?) AND (done=1 OR id NOT IN (SELECT value FROM json_each(?)))',trip,JSON.stringify(carry))
 ])
 if(!result.meta.changes)return fail(409)
}else if(op==='add'&&valid(name))await q('INSERT OR IGNORE INTO items(id,name) VALUES (?,?)',id,name.trim()).run()
else if(op==='many'&&Array.isArray(names)&&names.length&&names.length<=30&&names.every(valid))
 await DB.batch(names.map((n,i)=>q('INSERT OR IGNORE INTO items(id,name) VALUES (?,?)',id.slice(0,32)+i.toString(16).padStart(4,'0'),n.trim())))
else if(op==='removeItem'){
 if(!device||body.confirm!==true||typeof done!=='boolean'||!valid(name))return fail(400)
 const result=await q('DELETE FROM items WHERE id=? AND name=? AND done=?',id,name,done?1:0).run()
 if(!result.meta.changes)return fail(409)
}
else if(op==='check')await q('UPDATE items SET done=? WHERE id=?',done?1:0,id).run()
else if(op!=='list')return fail(400)
return reply((await q('SELECT * FROM items ORDER BY done,rowid DESC').all()).results)
}}
