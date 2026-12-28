// Presses anything a player could, in every menu, and stops to look after each press.
// LIB=/path/to/lib.js node tests/menu_presser.cjs <homeland> <seed> <place: map|forge|inn|route> [seconds]
const lib=require(process.env.LIB);(async()=>{const [,,land,seed,place,secs]=process.argv;let r=+seed;const rnd=()=>{r=(r*1103515245+12345)&0x7fffffff;return r/0x7fffffff;},pick=a=>a[Math.floor(rnd()*a.length)];
 const a=await lib.start('mk'+Date.now().toString(36)+seed,pick(['WARRIOR','MAGE','CLERIC','ROGUE']),land),p=a.p,found={};p.on('dialog',d=>d.dismiss());

 if(place==='route')await a.cmd('adventure','WHISPERING_WOODS:0');
 await p.evaluate(async k=>{game=await api('/api/game');const m=window.__wf.scene;m.getScenes(true).filter(s=>s.sys.settings.key!=='ui').forEach(s=>s.scene.stop());
  if(k==='map'||k==='route')m.start(k);else{m.getScene('ui').registry.set('door',{id:k,int:null,name:k,town:'Cindergard',svc:k,cap:true,from:{k:'map',x:300,y:300}});m.start('interior');}},place);await p.waitForFunction(()=>window.__wf.scene.getScenes(true).some(s=>s.sys.settings.key!=='ui'&&s.hero),null,{timeout:40000});await p.waitForTimeout(2500);
 await p.evaluate(()=>{const R=window.__wf.renderer;R.preRender=R.render=R.postRender=()=>{};});
 const lookSrc=(()=>{const u=window.__wf.scene.getScene('ui'),s=window.__wf.scene.getScenes(true).find(x=>x!==u),w=document.querySelector('#win'),up=!!w&&!w.hidden,b=[];if(!s)return {b:['no scene'],k:''};
  const over=!!(u.atlas||u.help||document.querySelector('#news,#help,#wm,.sheet'));
  if(up&&u.atlas)b.push('window and World map together');if(up&&u.atlas===null&&s.mapUI&&w.className.startsWith('page'))b.push('window over the area map');
  if(u.atlas&&s.mapUI)b.push('two maps');
  if(s.open&&!s.sitting&&!up&&!over&&!s.mapUI&&!u.entries.length)b.push('FROZEN: open with nothing shown');
  if(!s.open&&up&&s.hero&&!['guild-room'].includes(s.sys.settings.key)&&w.className.startsWith('page'))b.push('window up while the hero can walk');
  if(up){const q=w.querySelector('.box').getBoundingClientRect();if(q.left<-1||q.top<-1||q.right>innerWidth+1||q.bottom>innerHeight+1)b.push('off screen '+w.className);
   if(!w.querySelector('.cur')&&u.entries.length)b.push('no cursor: '+w.querySelector('h2').textContent);
   if(/undefined|NaN|\[object|null/.test(w.innerText))b.push('odd text: '+w.innerText.match(/.{0,30}(undefined|NaN|\[object|null).{0,20}/)[0]);}
  return {b,k:s.sys.settings.key+'/'+(up?w.querySelector('h2').textContent:'')+(u.atlas?'+world':'')+(s.mapUI?'+area':'')};}).toString();const look=()=>p.evaluate('('+lookSrc+')()');
 const res=await p.evaluate(async([src,seed,ms])=>{const look=eval('('+src+')');let r=seed;const rnd=()=>{r=(r*1103515245+12345)&0x7fffffff;return r/0x7fffffff;},pick=a=>a[Math.floor(rnd()*a.length)],nap=t=>new Promise(f=>setTimeout(f,t));
  const seen={},trail=[],out=[],hit={},end=Date.now()+ms;let n=0;
  while(Date.now()<end){n++;let did;
   if(rnd()<.55){const bs=[...document.querySelectorAll('#win:not([hidden]) button')].filter(b=>b.offsetParent&&getComputedStyle(b).visibility!=='hidden');const b=bs.length?pick(bs):null;if(b){did='click '+(b.innerText||b.title||'x').split('\n')[0].slice(0,34);if(/leave guild|yes, leave|switch hero|new hero/i.test(did))continue;b.dispatchEvent(new PointerEvent('pointerenter'));b.click();}}
   if(!did){const k=pick(['Enter','Enter','Escape','Tab','Tab','Backspace','ArrowUp','ArrowDown','ArrowLeft','ArrowRight','m','m','j','h','q','p','1','2','3',' ','e','i']);did=k===' '?'Space':k;for(const t of ['keydown','keyup'])window.dispatchEvent(new KeyboardEvent(t,{key:k,bubbles:true,cancelable:true,shiftKey:k==='Tab'&&rnd()<.4,keyCode:{Enter:13,Escape:27,Tab:9,' ':32,ArrowUp:38,ArrowDown:40,ArrowLeft:37,ArrowRight:39}[k]||k.toUpperCase().charCodeAt(0)}));}
   trail.push(did);if(trail.length>9)trail.shift();sessionStorage.setItem('mk',trail.join(' > ')+' @ '+(document.querySelector('#win h2')?.textContent||''));await nap(45);let l;try{l=look();}catch(e){continue;}
   if(l.b.length&&l.b.some(x=>!hit[x])){await nap(1500);let l2={b:[]};try{l2=look();}catch(e){}for(const x of l.b)if(l2.b.includes(x)&&!hit[x]){hit[x]=1;out.push('!! '+x+' @ '+l.k+' after: '+trail.join(' > '));}}
   seen[l.k]=(seen[l.k]||0)+1;}
  return {out,n,seen};},[lookSrc,+seed,1000*(+secs||40)]).catch(async e=>{await p.waitForTimeout(2500);console.log('RELOADED after',await p.evaluate(()=>sessionStorage.getItem('mk')));await a.b.close();process.exit(0);});
 res.out.forEach(x=>console.log(x));const seen=res.seen,n=res.n;
 for(let i=0;i<7;i++){await p.keyboard.press('Escape');await p.waitForTimeout(250);if(await p.evaluate(()=>{const u=window.__wf.scene.getScene('ui'),s=window.__wf.scene.getScenes(true).find(x=>x!==u);return !s.open&&!u.atlas;}))break;if(i===6)console.log('!! cannot get out with Escape',(await look()).k);}
 console.log(`${land} ${place} ${seed}: ${n} presses, ${Object.keys(seen).length} screens: ${Object.keys(seen).join(', ')}`);const e=[...new Set(a.errs.filter(e=>!/Texture key|400|409/.test(e)))];if(e.length)console.log('ERR',e.slice(0,4));await a.b.close();})().catch(e=>{console.error(String(e));process.exit(1)});
