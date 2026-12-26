import {randomBytes,createHash} from 'node:crypto'
import {readFileSync,writeFileSync,mkdirSync} from 'node:fs'
import {resolve,join} from 'node:path'
import {homedir} from 'node:os'
const destination=resolve(homedir(),'MaravilhaBasket-private-'+Date.now())
mkdirSync(destination,{mode:0o700})
const family=randomBytes(12).toString('hex')
const admin=randomBytes(24).toString('hex')
const digest=s=>createHash('sha256').update(s).digest('hex')
const template=readFileSync(new URL('./worker/index.js',import.meta.url),'utf8')
const pattern='{DB,INITIAL_HASH:initial,ADMIN_HASH:owner}'
if(!template.includes(pattern))throw Error('Incompatible template')
const worker="const initial='"+digest(family)+"',owner='"+digest(admin)+"'\n"+template.replace(pattern,'{DB}')
for(const [file,value] of [['Worker.js',worker],['Family.txt',family],['Administrator.txt',admin]])
 writeFileSync(join(destination,file),value+'\n',{mode:0o600,flag:'wx'})
console.log('Private files created in '+destination)
