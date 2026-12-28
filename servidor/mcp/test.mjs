import assert from 'node:assert/strict';
import {DatabaseSync} from 'node:sqlite';
import worker from './Worker-MCP.js';
class D1 {
  constructor(){this.sql=new DatabaseSync(':memory:');this.log=[];}
  prepare(sql){
    const db=this;let args=[];
    return {bind(...v){args=v;return this;},
      async run(){db.log.push(sql);return {meta:db.sql.prepare(sql).run(...args)};},
      async first(){db.log.push(sql);return db.sql.prepare(sql).get(...args)||null;},
      async all(){db.log.push(sql);return {results:db.sql.prepare(sql).all(...args)};}};
  }
  async batch(statements){this.sql.exec('BEGIN');try{const results=[];for(const s of statements)results.push(await s.run());this.sql.exec('COMMIT');return results;}catch(e){this.sql.exec('ROLLBACK');throw e;}}
}
const db=new D1(),auth=new D1();
db.sql.exec("CREATE TABLE items(id TEXT PRIMARY KEY,name TEXT,done INTEGER,addedAt INTEGER); CREATE TABLE trips(id TEXT PRIMARY KEY,stamp INTEGER,contents TEXT); INSERT INTO items VALUES('1','Milk',0,1),('2','Rice',1,2),('3','Bread',0,3);");
db.sql.prepare('INSERT INTO trips VALUES(?,?,?)').run('1',1760000000000,JSON.stringify([{name:'Coffee',done:1,addedAt:123},{name:'Tea',done:0}]));
const base='https://basket.example.com', resource=base+'/mcp', redirect='https://chatgpt.com/connector_platform_oauth_redirect';
const env={DB:db,AUTH_DB:auth,MCP_BASE_URL:base,MCP_LOGIN_SECRET:'a'.repeat(64),MCP_CLIENT_SECRET:'b'.repeat(64)};
const fetch=(path,options={})=>worker.fetch(new Request(base+path,options),env);
const req=(method,params={},id=1)=>({jsonrpc:'2.0',id,method,params});
const mcp=(json,token)=>fetch('/mcp',{method:'POST',headers:{'Content-Type':'application/json',...(token?{Authorization:'Bearer '+token}:{})},body:JSON.stringify(json)});
const form=(data)=>new URLSearchParams(data);
const post=(path,data,headers={})=>fetch(path,{method:'POST',headers,body:form(data)});
const client={client_id:'maravilhabasket-chatgpt',client_secret:env.MCP_CLIENT_SECRET};
const verifier='x'.repeat(43), challenge=Buffer.from(await crypto.subtle.digest('SHA-256',new TextEncoder().encode(verifier))).toString('base64url');
const params={client_id:client.client_id,redirect_uri:redirect,response_type:'code',scope:'shopping:read',state:'synthetic',code_challenge:challenge,code_challenge_method:'S256',resource};
assert.equal((await mcp(req('tools/list'))).status,401);
assert.equal((await mcp(req('tools/call',{name:'get_shopping_list'}),'z'.repeat(43))).status,401);
assert.equal(db.log.length,0);
const resourceMetadata=await (await fetch('/.well-known/oauth-protected-resource/mcp')).json();
assert.equal(resourceMetadata.resource,resource);
assert.equal((await (await fetch('/.well-known/oauth-authorization-server')).json()).issuer,base);
assert.equal((await fetch('/oauth/authorize?'+form({...params,redirect_uri:'https://evil.example/'}))).status,400);
const login=await fetch('/oauth/authorize?'+form(params));
assert.equal(login.status,200);
assert.equal(login.headers.get('referrer-policy'),'strict-origin');
assert.ok(login.headers.get('content-security-policy').includes("form-action 'self' https://chatgpt.com/connector_platform_oauth_redirect;"));
const cookie=login.headers.get('set-cookie').split(';')[0],nonce=cookie.split('=')[1];
assert.equal((await post('/oauth/authorize',{nonce,password:env.MCP_LOGIN_SECRET,decision:'allow'},{Cookie:cookie,Origin:'https://evil.example'})).status,403);
assert.equal((await post('/oauth/authorize',{nonce,password:env.MCP_LOGIN_SECRET,decision:'allow'},{Cookie:cookie,Origin:'null'})).status,403);
assert.equal((await post('/oauth/authorize',{nonce,password:env.MCP_LOGIN_SECRET,decision:'allow'},{Cookie:'__Host-mb_mcp='+ 'z'.repeat(43),Origin:base})).status,403);
assert.equal((await post('/oauth/authorize',{nonce,password:env.MCP_LOGIN_SECRET,decision:'allow'},{Origin:base,'Sec-Fetch-Site':'cross-site'})).status,403);
const grant=await post('/oauth/authorize',{nonce,password:env.MCP_LOGIN_SECRET,decision:'allow'},{Origin:base,'Sec-Fetch-Site':'same-origin'});
assert.equal(grant.status,303);
const location=new URL(grant.headers.get('location'));
assert.equal(location.origin+location.pathname,redirect);assert.equal(location.searchParams.get('iss'),base);assert.equal(location.searchParams.get('state'),'synthetic');
const code=location.searchParams.get('code');
const tokenData={...client,grant_type:'authorization_code',code,code_verifier:verifier,redirect_uri:redirect,resource};
assert.equal((await post('/oauth/token',{...tokenData,code_verifier:'y'.repeat(43)})).status,400);
assert.equal((await post('/oauth/token',{...tokenData,resource:'https://other.example/mcp'})).status,400);
assert.equal((await post('/oauth/token',{...tokenData,client_secret:'wrong'})).status,401);
const issued=await (await post('/oauth/token',tokenData)).json();assert.ok(issued.access_token);
assert.equal((await post('/oauth/token',tokenData)).status,400);
const token=issued.access_token;
assert.equal((await (await mcp(req('initialize',{protocolVersion:'2025-11-25'}),token)).json()).result.protocolVersion,'2025-11-25');
const defs=(await (await mcp(req('tools/list'),token)).json()).result.tools;assert.equal(defs.length,3);assert.ok(defs.every(t=>t.annotations.readOnlyHint));
const call=async(name,args={})=>await (await mcp(req('tools/call',{name,arguments:args}),token)).json();
const result=async(...a)=>JSON.parse((await call(...a)).result.content[0].text);
assert.equal((await result('get_shopping_list')).items.length,3);
assert.equal((await result('get_shopping_list',{limit:1})).nextOffset,1);
assert.deepEqual((await result('get_pending_items')).items.map(x=>x.name),['Bread','Milk']);
const trips=await result('get_shopping_history');assert.equal(trips.trips[0].items[0].name,'Coffee');assert.equal(trips.trips[0].items[0].purchased,true);
assert.equal((await call('get_shopping_list',{limit:101})).error.code,-32602);
assert.equal((await call('get_shopping_list',{sql:'DROP TABLE items'})).error.code,-32602);
assert.equal((await call('delete_item')).error.code,-32602);
const refreshData={...client,grant_type:'refresh_token',refresh_token:issued.refresh_token,resource};
const refreshed=await (await post('/oauth/token',refreshData)).json();assert.ok(refreshed.access_token);
assert.equal((await post('/oauth/token',refreshData)).status,400);
auth.sql.exec("UPDATE mb_mcp_grants SET expires=0 WHERE kind='access'");
assert.equal((await mcp(req('tools/list'),refreshed.access_token)).status,401);
assert.ok(db.log.every(s=>/^SELECT\b/i.test(s)));
assert.equal(db.sql.prepare('SELECT count(*) n FROM items').get().n,3);
assert.equal(db.sql.prepare('SELECT count(*) n FROM trips').get().n,1);
console.log('PASS: OAuth discovery, origin/redirect checks, PKCE, client auth, code replay, token rotation/expiry, three read-only tools, pagination, invalid arguments and no shopping DB writes.');
