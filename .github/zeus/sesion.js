const fs=require('fs'),os=require('os'),path=require('path');
const s=(process.env.S||'').trim();
if(!s){console.log('::error::Falta el secreto ZEPP_SESION');process.exit(1)}
let t=s;
if(/apptoken=/i.test(s)&&!/^____/m.test(s)){
const q=new URLSearchParams(s.slice(s.indexOf('?')+1).split('#')[0]);
const a=q.get('apptoken'),c=q.get('cname');
if(!a||!c){console.log('::error::La URL de ZEPP_SESION no tiene apptoken y cname');process.exit(1)}
console.log('::add-mask::'+a);
const k='____user_zepp_com__';
t=[k+'token='+a,k+'userid='+(q.get('userid')||''),k+'cname='+c].join('\n');
}else if(!/____user_zepp_com__token=/.test(s)){console.log('::error::ZEPP_SESION no contiene la sesión de zeus (archivo .zeus o URL de callback)');process.exit(1)}
const d=path.join(os.homedir(),'.zepp');fs.mkdirSync(d,{recursive:true});fs.writeFileSync(path.join(d,'.zeus'),t);
console.log('Sesión Zepp preparada');
