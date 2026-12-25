import {spawn} from 'child_process';
const chrome=process.env.HOME+'/.cache/ms-playwright/chromium-1148/chrome-linux/chrome';
const W=+process.argv[2]||412,H=+process.argv[3]||915,expr=process.argv[4]||'document.documentElement.scrollWidth';
const p=spawn(chrome,['--headless=new','--no-sandbox','--disable-gpu','--remote-debugging-port=9333',`--window-size=${W},${H}`,'about:blank'],{stdio:'ignore'});
let tabs;for(let i=0;i<40;i++){try{tabs=await (await fetch('http://127.0.0.1:9333/json')).json();break}catch{await new Promise(r=>setTimeout(r,500))}}if(!tabs)throw new Error('chrome CDP not up');
const ws=new WebSocket(tabs[0].webSocketDebuggerUrl);await new Promise(r=>ws.onopen=r);
let id=0;const pend=new Map();ws.onmessage=e=>{const m=JSON.parse(e.data);if(pend.has(m.id)){pend.get(m.id)(m);pend.delete(m.id)}};
const send=(method,params={})=>new Promise(r=>{const i=++id;pend.set(i,r);ws.send(JSON.stringify({id:i,method,params}))});
await send('Page.enable');await send('Emulation.setDeviceMetricsOverride',{width:W,height:H,deviceScaleFactor:2,mobile:true});
await send('Emulation.setEmulatedMedia',{features:[{name:'prefers-color-scheme',value:'dark'}]});
await send('Page.navigate',{url:'file://'+process.env.HOME+'/workspace/android-build/app/assets/index.html'});
await new Promise(r=>setTimeout(r,4000));
let res=await send('Runtime.evaluate',{expression:expr,returnByValue:true,awaitPromise:true});
console.log(JSON.stringify(res.result?.result?.value??res,null,1));
if(process.argv[5]){let s=await send('Page.captureScreenshot',{format:'png'});await import('fs').then(fs=>fs.writeFileSync(process.argv[5],Buffer.from(s.result.data,'base64')));console.log('shot',process.argv[5])}
ws.close();p.kill();
