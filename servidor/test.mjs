import {DatabaseSync} from 'node:sqlite'
import {readFileSync} from 'node:fs'
import assert from 'node:assert/strict'
const db=new DatabaseSync(':memory:')
let now=1800000000000
Date.now=()=>now
const DB={prepare(sql){const stmt=db.prepare(sql);return {first(){return stmt.get(...this.args||[])},bind(...args){this.args=args;return this},run(){if(sql.startsWith("SELECT"))return this.all();return {meta:stmt.run(...this.args||[])}},all(){return {results:stmt.all(...this.args||[])}}}},batch(q){db.exec('BEGIN');let a=q.map(x=>x.run());db.exec('COMMIT');return a}}
const key='c'.repeat(24),admin='a'.repeat(48),token='b'.repeat(64),next='d'.repeat(24)
import {createHash} from 'node:crypto'
const digest=value=>createHash('sha256').update(value).digest('hex')
const mock=readFileSync('worker/index.js','utf8').replace('api.groq.com','groq.example.org')
 .replace('async function deliver(', 'async function deliver(env,destination,added,finished,device){return globalThis.testPush(destination,added,finished,device)};async function originalDeliver(')
const api=(await import('data:text/javascript;base64,'+Buffer.from(mock).toString('base64'))).default
const root={'X-Admin':admin},dev={'X-Device':token},fam={'X-Cesto':key}
async function req(op,fields={},status=200,headers=fam,ctx){const r=new Request('https://example.org/lista',{method:'POST',headers,body:JSON.stringify({op,id:crypto.randomUUID(),...fields})});let a=await api.fetch(r,{DB,INITIAL_HASH:digest(key),ADMIN_HASH:digest(admin),FCM_SERVICE_ACCOUNT:'{}'},ctx);assert.equal(a.status,status,op+' '+a.status+' expected '+status);if(status===200)return a.json()}
try{
// Upgrade a populated pre-2.9 database without fabricating insertion times.
db.exec('CREATE TABLE items(id TEXT PRIMARY KEY,name TEXT,done INTEGER DEFAULT 0)')
db.exec("CREATE TABLE mb_products(k TEXT PRIMARY KEY,category TEXT NOT NULL); INSERT INTO mb_products VALUES('farinha 1kg','Mercearia'),('sumo 1l','Bebidas'),('sumo 2l','Outros')")
const oldId=crypto.randomUUID()
db.prepare('INSERT INTO items VALUES(?,?,?)').run(oldId,'Legacy',0)
const [legacy]=await req('list')
assert.equal(legacy.addedAt,null)
assert.equal(legacy.id,oldId)
assert.equal(db.prepare("SELECT category FROM mb_products WHERE k='farinha'").get().category,'Mercearia')
assert.equal(db.prepare("SELECT category FROM mb_products WHERE k='sumo'").get(),undefined)
db.prepare('DELETE FROM items WHERE id=?').run(oldId)
await req('history',{},403,{})
await req('devices',{},400)
const id=crypto.randomUUID()
await req('enroll',{id,secret:token,name:'Test'})
{
 const config={model:'example-model',apiKey:'gsk_'+'x'.repeat(32)}
 const enabled=async()=> (await api.fetch(new Request('https://example.org/lista',{method:'POST',headers:dev,body:JSON.stringify({op:'list'})}),{DB,INITIAL_HASH:digest(key),ADMIN_HASH:digest(admin)})).headers.get('X-Basket-AI')
 assert.equal(await enabled(),null)
 await req('aiSave',config,403,dev)
 await req('aiConfig',{},403,dev)
 await req('aiSave',{...config,model:''},400,root)
 await req('aiSave',config,200,root)
 assert.equal(await enabled(),'1')
 assert.deepEqual(await req('aiConfig',{},200,root),[{model:config.model}])
 assert.ok(!db.prepare("SELECT v FROM mb_config WHERE k='groq'").get().v.includes(config.apiKey))
 await req('suggest',{},403)
 assert.deepEqual(await req('suggest',{},200,dev),[])
 const savedFetch=globalThis.fetch
 try{
  for(let i=0;i<2;i++){
   const contents=['Café','Milk','Bread','Tea',...(i?[]:['Eggs','Eggs'])].map(name=>({name,done:name==='Tea'?0:1,id:crypto.randomUUID()}))
   db.prepare('INSERT INTO trips VALUES(?,?,?)').run(crypto.randomUUID(),now-i,JSON.stringify(contents))
  }
  const [single]=await req('add',{name:'CAFE'},200,dev)
  assert.equal(single.addedAt,now)
  now++
  assert.equal((await req('add',{id:single.id,name:'CAFE'},200,dev))[0].addedAt,now-1)
  let requests=0
  globalThis.fetch=async(url,options)=>{
   requests++
   assert.equal(url,'https://groq.example.org/openai/v1/chat/completions')
   assert.ok(options.headers.Authorization==='Bearer '+config.apiKey)
   assert.deepEqual(JSON.parse(JSON.parse(options.body).messages[1].content).map(x=>x.name),['Milk','Bread'])
   return Response.json({choices:[{message:{content:JSON.stringify({ids:[1,0,1,99]})}}]})
  }
  assert.deepEqual(await req('suggest',{},200,dev),[{name:'Bread',count:2},{name:'Milk',count:2}])
  assert.deepEqual(await req('suggest',{},200,dev),[{name:'Bread',count:2},{name:'Milk',count:2}])
  assert.equal(requests,1)
  await req('pick',{names:['Tea']},409,dev)
  assert.deepEqual((await req('pick',{names:['Milk']},200,dev)).map(x=>x.name),['Milk','CAFE'])
  assert.equal((await req('list',{},200,dev))[0].addedAt,now)
  await req('pick',{names:['Milk']},409,dev)
  now+=16000
  globalThis.fetch=async()=>new Response(null,{status:401})
  assert.deepEqual(await req('suggest',{},200,dev),[{name:'Bread',count:2}])
  await req('categories',{},403)
  await req('categoryAdd',{name:'Garden'},403,dev)
  await req('categoryAdd',{name:'  '},400,root)
  await req('categoryAdd',{name:'bebidas'},409,root)
  await req('categoryAdd',{name:'Garden'},200,root)
  await req('categoryAdd',{name:' Gárden '},409,root)
  const [options]=await req('categories',{},200,dev)
  assert.ok(options.labels.includes('Garden')&&options.labels.includes('Outros')&&!options.automatic)
  await req('categoryAuto',{enabled:true},403,dev)
  await req('categoryAuto',{enabled:true},200,root)
  let job
  const ctx={waitUntil(task){job=task}}
  const fallback=await req('list',{},200,dev,ctx)
  await job
  assert.ok(fallback.every(x=>x.category==='Outros'))
  now+=61000
  globalThis.fetch=async(url,options)=>{
   const payload=JSON.parse(JSON.parse(options.body).messages[1].content)
   assert.deepEqual(payload.products,['Milk','CAFE'])
   return Response.json({choices:[{message:{content:JSON.stringify({labels:['Lacticínios e ovos','Bebidas']})}}]})
  }
  await req('list',{},200,dev,ctx)
  await job
  const classified=await req('list',{},200,dev)
  assert.deepEqual(classified.map(x=>x.category),['Lacticínios e ovos','Bebidas'])
  const edit={...classified[0],category:'Garden'}
  await req('categorySet',edit,403)
  await req('categorySet',{...edit,category:'Fake'},400,dev)
  await req('categorySet',{...edit,name:'Changed'},409,dev)
  await req('categorySet',edit,200,dev)
  const trip=(await req('history',{},200,dev))[0]
  const milk=JSON.parse(trip.contents).find(x=>x.name==='Milk')
  assert.equal(milk.category,'Garden')
  await req('categorySet',{...milk,trip:trip.id,category:'Outros'},200,dev)
  assert.equal((await req('list',{},200,dev))[0].category,'Outros')
  now+=61000
  const [newItem]=await req('add',{name:'Plant'},200,dev)
  let resume,started
  const pending=new Promise(resolve=>{resume=resolve})
  const called=new Promise(resolve=>{started=resolve})
  globalThis.fetch=async()=>{
   started()
   await pending
   return Response.json({choices:[{message:{content:JSON.stringify({labels:['Fruta e legumes']})}}]})
  }
  await req('list',{},200,dev,ctx)
  await Promise.race([called,job.then(()=>assert.fail('Classification did not start'))])
  await req('categorySet',{...newItem,category:'Garden'},200,dev)
  resume()
  await job
  assert.equal((await req('list',{},200,dev))[0].category,'Garden')
  const [pack]=await req('add',{name:'Leite 1 L'},200,dev)
  await req('categorySet',{...pack,category:'Garden'},200,dev)
  assert.equal((await req('add',{name:'Leite 1L'},200,dev))[0].category,'Garden')
  assert.equal((await req('add',{name:'Leite sem lactose 1 L'},200,dev))[0].category,'Outros')
  await req('aiSave',{...config,model:'openai/gpt-oss-20b'},200,root)
  const day=86400000
  for(const age of [1,8,15,22,31,61]){
   const products=[]
   if([1,31,61].includes(age))products.push('Detergente')
   if([8,15,22].includes(age))products.push('Leite','Cenouras','Arroz 1kg','Arroz 1 kg')
   db.prepare('INSERT INTO trips VALUES(?,?,?)').run(crypto.randomUUID(),now-age*day,JSON.stringify(products.map(name=>({name,done:1,id:crypto.randomUUID()}))))
  }
  now+=16000
  let optionsSeen
  globalThis.fetch=async(url,options)=>{
   optionsSeen=JSON.parse(options.body)
   return Response.json({choices:[{message:{content:'invalid'}}]})
  }
  const local=await req('suggest',{},200,dev)
  assert.equal(optionsSeen.reasoning_effort,'low')
  assert.equal(optionsSeen.temperature,0.1)
  assert.equal(optionsSeen.response_format.json_schema.strict,true)
  assert.ok(!local.some(x=>x.name==='Detergente'||x.name==='Leite'))
  assert.deepEqual(local.slice(0,2),[{name:'Cenouras',count:3},{name:'Arroz 1kg',count:3}])
  assert.ok(JSON.parse(optionsSeen.messages[1].content).every(x=>Object.keys(x).sort().join()==='count,id,name'))
  await req('pick',{names:['Detergente']},409,dev)
  now+=16000
  globalThis.fetch=async()=>{throw Error('offline')}
  assert.deepEqual(await req('suggest',{},200,dev),local)
  const recipe={dish:'Sopa de abóbora',servings:4}
  await req('recipe',recipe,403,fam)
  for(const bad of [{dish:''},{dish:'x'.repeat(121)},{servings:0},{servings:21},{servings:2.5}])
   await req('recipe',{...recipe,...bad},400,dev)
  const basket=await req('add',{name:'Abóbora 1 kg'},200,dev)
  let output=[{name:'Abobora',amount:1,unit:'kg'},{name:'Alho-francês',amount:2,unit:'un'},{name:'Pimenta',amount:0.5,unit:'g'}]
  globalThis.fetch=async(url,options)=>{
   const sent=JSON.parse(options.body)
   assert.deepEqual(JSON.parse(sent.messages[1].content),recipe)
   assert.equal(sent.response_format.json_schema.strict,true)
   return Response.json({choices:[{message:{content:JSON.stringify({ingredients:output})}}]})
  }
  const preview=await req('recipe',recipe,200,dev)
  assert.equal(preview[0].existing,true)
  assert.equal(preview[1].existing,false)
  assert.deepEqual(JSON.parse(preview[2].details),['0.5','g',''])
  assert.deepEqual(await req('list',{},200,dev),basket)
  await req('recipe',recipe,429,dev)
  const pick={id:crypto.randomUUID(),names:['Abobora','Alho-francês'],itemDetails:preview.slice(0,2).map(i=>i.details)}
  await req('recipeAdd',pick,403,fam)
  await req('recipeAdd',{...pick,itemDetails:[]},400,dev)
  const confirmed=await req('recipeAdd',pick,200,dev)
  assert.equal(confirmed.length,basket.length+1)
  assert.equal(confirmed.find(x=>x.name==='Alho-francês').details,preview[1].details)
  assert.deepEqual(await req('recipeAdd',pick,200,dev),confirmed)
  for(const bad of [null,[{name:'Bad',amount:-2,unit:'kg'}],[{name:'Bad',amount:2,unit:'invalid'}],Array(25).fill(output[0])]){
   now+=16000;output=bad;await req('recipe',recipe,502,dev)
  }
  now+=16000;output=[]
  assert.deepEqual(await req('recipe',recipe,200,dev),[])
  now+=16000;globalThis.fetch=async()=>{throw Error('offline')}
  await req('recipe',recipe,502,dev)
  assert.deepEqual(await req('list',{},200,dev),confirmed)
  await req('aiSave',{disable:true},200,root)
  await req('recipe',recipe,409,dev)
  await req('recipeAdd',pick,409,dev)
  assert.equal(db.prepare("SELECT v FROM mb_config WHERE k='suggest_cache'").get(),undefined)
  assert.equal((await req('categories',{},200,dev))[0].automatic,false)
  await req('categoryAuto',{enabled:true},400,root)
  assert.equal((await req('categorySet',{...newItem,category:'Casa'},200,dev)).find(x=>x.id===newItem.id).category,'Casa')
  assert.equal(await enabled(),null)
  await req('suggest',{},409,dev)
 }finally{
  globalThis.fetch=savedFetch
  db.exec('DELETE FROM trips; DELETE FROM items')
 }
}
db.prepare('UPDATE mb_devices SET stamp=0 WHERE id=?').run(id)
assert.equal((await req('devices',{},200,root))[0].id,id)
const peerId=crypto.randomUUID(),peer={'X-Device':'e'.repeat(64)}
await req('enroll',{id:peerId,secret:peer['X-Device'],name:'Peer'})
await req('push',{},403,fam)
await req('push',{},403,root)
await req('pushConfig',{},403,fam)
await req('pushConfig',{},503,dev)
await req('push',{destination:'invalid'},400,dev)
const pending=who=>db.prepare('SELECT added,due,finished FROM mb_push WHERE device=?').get(who)
const listen={destination:'synthetic-device-token-for-notification-tests'}
await req('push',listen,200,peer)
await req('push',{destination:listen.destination+'-second'},200,dev)
let a=await req('many',{names:['Milk','Café','Water']},200,dev)
const inserted=now
assert.equal(pending(peerId).added,3)
assert.equal(pending(peerId).due,inserted+300000)
assert.equal(pending(id).added,0)
await req('add',{id:a[0].id,name:'Duplicate'},200,dev)
assert.equal(pending(peerId).added,3)
assert(a.every(x=>x.addedAt===inserted))
const pack=JSON.stringify(['1.5','L','Sem açúcar & sem gás'])
const carried=a[1]
await req('saveItem',{id:carried.id,previous:carried.name,name:carried.name,before:'',details:pack},200,dev)
await req('finish',{items:a},409,dev)
now+=1000
let items=await req('check',{id:a[0].id,done:true})
await req('finish',{items:a},409)
assert.equal(pending(peerId).finished,0)
assert.equal(pending(peerId).added,3)
const deliveries=[],tasks=[],context={waitUntil(task){tasks.push(task)}}
let response='sent'
globalThis.testPush=(destination,added,finished,device)=>{
 deliveries.push({destination,added,finished,device})
 return response
}
async function tick(){
 await api.scheduled({}, {DB,FCM_SERVICE_ACCOUNT:'{}'},context)
 await Promise.all(tasks.splice(0))
}
let b=await req('finish',{items,carry:[a[1].id]},200,dev,context)
await Promise.all(tasks.splice(0))
assert.deepEqual(deliveries,[{...listen,added:0,finished:1,device:peerId}])
assert.equal(pending(peerId).finished,0)
assert.equal(pending(id).finished,0)
assert.equal(pending(peerId).due,inserted+300000)
now=inserted+299999
await tick()
assert.equal(deliveries.length,1)
now++
response='retry'
await tick()
assert.equal(deliveries.length,2)
assert.equal(pending(peerId).added,3)
await tick()
assert.equal(deliveries.length,2)
response='sent'
now+=120000
await tick()
assert.deepEqual(deliveries[2],{...listen,added:3,finished:0,device:peerId})
assert.equal(pending(peerId).added,0)
assert.equal(pending(peerId).due,0)
await tick()
assert.equal(deliveries.length,3)
delete globalThis.testPush
now=inserted+1000
await req('push',{disable:true},200,dev)
assert.equal(pending(id),undefined)
await req('logout',{},200,peer)
assert.equal(pending(peerId),undefined)
assert.equal(b[0].addedAt,inserted)
assert.equal(b[0].details,pack)
assert.equal(JSON.parse((await req('history'))[0].contents).find(x=>x.id===carried.id).details,pack)
assert(JSON.parse((await req('history'))[0].contents).every(x=>x.addedAt===inserted))
assert.equal(b.length,1);assert.equal(b[0].id,a[1].id)
assert.equal(JSON.parse((await req('history'))[0].contents).length,3)
await req('clear',{},403);await req('delete',{},403)
assert.equal((await req('backups',{},200,root)).length,2)
await req('recover',{file:'basket/trip0'},200,root)
assert.equal((await req('list')).length,3)
const before=await req('history')
const extra=await req('many',{names:['Milk','Milk']},200,dev)
const change={id:extra[0].id,previous:'Milk',name:' Leite 2 L '}
await req('editItem',change,403,fam)
for(const name of [' ','x'.repeat(121),'ab\ncd'])await req('editItem',{...change,name},400,dev)
const withCheck=await req('check',{id:change.id,done:true},200,dev)
const renamed=await req('editItem',change,200,dev)
const edited=renamed.find(x=>x.id===change.id)
assert.equal(edited.name,'Leite 2 L')
assert.equal(edited.addedAt,extra[0].addedAt)
assert.equal(edited.done,1)
assert.equal(renamed.find(x=>x.id===extra[1].id).name,'Milk')
await req('editItem',change,409,dev)
await req('removeItem',{id:change.id,name:'Milk',done:true,confirm:true},409,dev)
await req('finish',{items:withCheck},409,dev)
await req('editItem',{id:change.id,previous:edited.name,name:'Milk'},200,dev)
await req('check',{id:change.id,done:false},200,dev)
const details=JSON.stringify(['1.25','kg','Maçã & pera'])
const detailed={id:crypto.randomUUID(),name:'Fruit',details}
await req('addDetailed',detailed,403,fam)
for(const invalid of ['bad',JSON.stringify(['0','kg','']),JSON.stringify(['1','bad','']),JSON.stringify(['1','g','a'.repeat(241)])])
 await req('addDetailed',{...detailed,details:invalid},400,dev)
const added=(await req('addDetailed',detailed,200,dev)).find(x=>x.id===detailed.id)
assert.equal(added.details,details)
const saved={...detailed,previous:'Fruit',before:details,details:JSON.stringify(['2','kg','Sem saco'])}
await req('saveItem',saved,403,fam)
const updated=(await req('saveItem',saved,200,dev)).find(x=>x.id===detailed.id)
assert.equal(updated.addedAt,added.addedAt)
assert.equal(updated.details,saved.details)
await req('saveItem',saved,409,dev)
await req('removeItem',{...detailed,before:details,confirm:true,done:false},409,dev)
await req('removeItem',{...detailed,before:saved.details,confirm:true,done:false},200,dev)
await req('many',{names:['Bread'],itemDetails:['malformed']},400,dev)
const copied=await req('many',{names:['Bread'],itemDetails:[details]},200,dev)
const bread=copied.find(x=>x.name==='Bread')
assert.equal(bread.details,details)
await req('removeItem',{id:bread.id,name:'Bread',before:details,done:false,confirm:true},200,dev)
const target={id:extra[0].id,name:'Milk',done:false,confirm:true}
await req('removeItem',target,400,fam)
await req('removeItem',{...target,confirm:false},400,dev)
await req('check',{id:target.id,done:true},200,dev)
await req('removeItem',target,409,dev)
const left=await req('removeItem',{...target,done:true},200,dev)
assert.equal(left.length,4)
assert(left.some(x=>x.id===extra[1].id))
await req('removeItem',{...target,id:extra[1].id},200,dev)
await req('removeItem',target,409,dev)
assert.equal((await req('list')).length,3)
assert.deepEqual(await req('history'),before)
await req('export',{},400,dev)
await req('import',{},400,fam)
for(let i=0;i<55;i++)db.prepare('INSERT INTO trips VALUES(?,?,?)').run(crypto.randomUUID(),i,JSON.stringify(a.map(({id,name,done})=>({id,name,done}))))
const [data]=await req('export',{},200,root)
assert.equal(data.trips.length,56)
assert.equal(data.items.length,3)
assert.equal(data.items.find(x=>x.id===carried.id).details,pack)
await req('import',{data:{...data,items:[{...data.items[0],details:'bad'}]}},400,root)
assert(data.items.every(x=>x.addedAt===inserted))
await req('import',{data:{...data,items:[{...data.items[0],addedAt:-1}]}},400,root)
assert.deepEqual(Object.keys(data).sort(),['exportedAt','format','items','trips','version'])
await req('import',{data:{...data,items:[{name:'invalid'}]}},400,root)
db.exec('DELETE FROM trips;DELETE FROM items')
assert.deepEqual(await req('import',{data},200,root),[{items:3,trips:56}])
assert.deepEqual(await req('import',{data},200,root),[{items:0,trips:0}])
assert.deepEqual((await req('export',{},200,root))[0].trips,data.trips)
const removal={id:before[0].id,stamp:before[0].stamp,confirm:true}
await req('removeTrip',removal,403,fam)
await req('removeTrip',removal,400,root)
await req('removeTrip',{...removal,confirm:false},400,dev)
await req('removeTrip',{...removal,stamp:removal.stamp+1},409,dev)
assert.deepEqual((await req('export',{},200,root))[0].trips,data.trips)
const remaining=await req('removeTrip',removal,200,dev)
assert.equal(remaining.length,50)
assert(!remaining.some(t=>t.id===removal.id))
await req('removeTrip',removal,409,dev)
const [after]=await req('export',{},200,root)
assert.deepEqual(after.trips,data.trips.filter(t=>t.id!==removal.id))
assert.deepEqual(after.items,data.items)
await req('rotate',{next,remove:id},200,root)
await req('list',{},403,dev)
await req('list',{},403)
await req('list',{},200,{'X-Cesto':next})
for(let i=0;i<7;i++)await req('list',{},403,{})
await req('list',{},429,{})
const concurrent={'CF-Connecting-IP':'192.0.2.1'}
const attempts=await Promise.all(Array.from({length:20},async()=>{
 const r=new Request('https://example.org/lista',{method:'POST',headers:concurrent})
 return (await api.fetch(r,{DB,INITIAL_HASH:digest(key),ADMIN_HASH:digest(admin)})).status
}))
assert.equal(attempts.filter(x=>x===403).length,10)
assert.equal(attempts.filter(x=>x===429).length,10)
now+=600000
await req('enroll',{id,secret:token,name:'Test'},200,{'X-Cesto':next})
now+=90*86400000-1
await req('list',{},200,dev)
now++
await req('list',{},403,dev)
assert.deepEqual(await req('devices',{},200,root),[])
db.exec('DELETE FROM trips')
const large=JSON.stringify(Array.from({length:600},()=>({id:crypto.randomUUID(),name:'🍏'.repeat(55),done:1})))
for(let i=0;i<14;i++)db.prepare('INSERT INTO trips VALUES(?,?,?)').run(crypto.randomUUID(),i,large)
const family={'X-Cesto':next}
await req('finish',{items:await req('list',{},200,family)},200,family)
assert(db.prepare("SELECT count(*) n FROM mb_parts WHERE k='basket/trip2'").get().n>0)
db.exec('DELETE FROM trips')
await req('recover',{file:'basket/trip2'},200,root)
assert.equal(db.prepare('SELECT count(*) n FROM trips WHERE contents=?').get(large).n,14)
db.exec('DELETE FROM trips WHERE stamp>=2')
await req('finish',{items:await req('list',{},200,family)},200,family)
assert.equal(db.prepare("SELECT count(*) n FROM mb_parts WHERE k='basket/trip2'").get().n,0)
console.log('OK')
}catch(e){console.error(e.message);process.exit(1)}
