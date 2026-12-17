const q=process.argv[2]||'',n=x=>String(x||'').toLowerCase().replace(/[^a-z0-9]+/g,'');
(async()=>{let j;try{j=await (await fetch('https://upload-cdn.zepp.com/zeppos/devkit/zeus/v1/devices.json')).json()}catch(e){console.log(q);return}
const L=[];(function w(o){if(Array.isArray(o))o.forEach(w);else if(o&&typeof o==='object'){if(typeof o.deviceName==='string')L.push(o.deviceName);Object.values(o).forEach(w)}})(j);
const u=[...new Set(L)];console.error('Relojes: '+u.join(', '));
console.log(u.find(x=>n(x)===n(q))||u.find(x=>n(x).includes(n(q)))||q)})();
