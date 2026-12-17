const M=require('module'),fs=require('fs'),o=M._load;
M._load=function(r,...a){const m=o.call(this,r,...a);if(r==='qrcode-terminal'&&m&&!m.__h){const g=m.generate;m.generate=function(u,...b){fs.writeFileSync(process.env.QR_OUT,String(u));return g.call(this,u,...b)};m.__h=1}return m};
