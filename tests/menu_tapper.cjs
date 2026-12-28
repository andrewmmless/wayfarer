// Random taps on an emulated phone. LIB=/path/to/lib.js node tests/menu_tapper.cjs <homeland> <seed> <port|land> <map|route> [secs]
const lib=require(process.env.LIB);(async()=>{const [,,land,seed,way,place,secs]=process.argv;
 const vp=way==='port'?{width:390,height:844}:{width:844,height:390};
 const a=await lib.start('pk'+Date.now().toString(36)+seed,['WARRIOR','MAGE','CLERIC','ROGUE'][seed%4],land,{viewport:vp,isMobile:true,hasTouch:true,deviceScaleFactor:1}),p=a.p;p.on('dialog',d=>d.dismiss());
 if(place==='route')await a.cmd('adventure',land==='ninepeaks'?'CLOUDFOOT_VALLEY:12':'WHISPERING_WOODS:0');
 await p.evaluate(async k=>{game=await api('/api/game');const m=window.__wf.scene;m.getScenes(true).filter(s=>s.sys.settings.key!=='ui').forEach(s=>s.scene.stop());m.start(k);},place);
 await p.waitForFunction(()=>window.__wf.scene.getScenes(true).some(s=>s.sys.settings.key!=='ui'&&s.hero),null,{timeout:40000});await p.waitForTimeout(2500);
 await p.evaluate(()=>{const R=window.__wf.renderer;R.preRender=R.render=R.postRender=()=>{};});
 const res=await p.evaluate(async([seed,ms,fighty])=>{let r=seed;const rnd=()=>{r=(r*1103515245+12345)&0x7fffffff;return r/0x7fffffff;},pick=a=>a[Math.floor(rnd()*a.length)],nap=t=>new Promise(f=>setTimeout(f,t));
  const vis=b=>b.offsetParent&&getComputedStyle(b).visibility!=='hidden'&&b.getClientRects().length;
  const look=()=>{const u=window.__wf.scene.getScene('ui'),s=window.__wf.scene.getScenes(true).find(x=>x!==u),d=document.querySelector('#deck'),m=d.querySelector('#deck-menu'),b=[];if(!s)return {b:['no scene'],k:'none'};
   const shown=!d.hidden&&!m.hidden,over=!!(u.atlas||u.help||s.mapUI||document.querySelector('#news,#help,#wm,.sheet'));
   if(s.open&&!shown&&!over&&!s.sitting)b.push('FROZEN: open with nothing shown');
   if(d.hidden&&!over)b.push('no controls on screen');
   if(!d.hidden){for(const x of d.querySelectorAll('button')){if(!vis(x))continue;const q=x.getBoundingClientRect();if(q.left<-1||q.right>innerWidth+1)b.push('button cut off sideways: '+x.textContent.slice(0,24));if(q.height<30||q.width<30)b.push('tiny button: '+x.textContent.slice(0,24)+' '+Math.round(q.width)+'x'+Math.round(q.height));if(x.scrollWidth>x.clientWidth+2)b.push('text spills: '+x.textContent.slice(0,30));}
    const o=d.innerText.match(/.{0,30}(undefined|NaN|\[object|\bnull\b).{0,20}/);if(o)b.push('odd text: '+o[0]);
    if(shown){const L=m.querySelector('.list').getBoundingClientRect();if(L.height<44&&u.entries.length&&!m.classList.contains('busy'))b.push('list squeezed to '+Math.round(L.height)+'px');}}
   if(document.documentElement.scrollWidth>innerWidth+1)b.push('page wider than the screen');
   return {b:[...new Set(b)],k:s.sys.settings.key+'/'+(shown?(m.classList.contains('talk')?'~':'')+m.querySelector('h2').textContent:'')+(u.hud.techOn?'+fight':'')+(u.atlas?'+world':'')+(s.mapUI?'+area':'')};};
  const seen={},trail=[],out=[],hit={},end=Date.now()+ms;let n=0;const fire=(b,t)=>b.dispatchEvent(new PointerEvent(t,{bubbles:true,cancelable:true,pointerId:1,pointerType:'touch'}));
  while(Date.now()<end){n++;let did,hold=45;
   const bs=[...document.querySelectorAll('#deck button,#news button,#wm button,.sheet button,#help button')].filter(b=>vis(b)&&!b.disabled);let b=bs.length?pick(bs):null;
   const trailing=fighty&&!document.querySelector('#deck-play').hidden;if(trailing&&rnd()<.5){b=document.querySelector(window.__wf.scene.getScene('ui').hud.techOn?'#deck .strike':'#deck [data-dir=RIGHT]')||b;hold=window.__wf.scene.getScene('ui').hud.techOn?60:700;}
   if(b&&rnd()<.93){did='tap '+(b.innerText||b.getAttribute('aria-label')||'x').split('\n')[0].slice(0,34);if(/leave guild|yes, leave|switch hero|new hero|delete|sign out/i.test(did))continue;try{fire(b,'pointerdown');}catch(e){}if(hold>100)await nap(hold);fire(b,'pointerup');b.click();}
   else{const p=document.querySelector('#deck-menu>p');if(vis(p)){did='tap words';p.click();}else{did='Escape';window.dispatchEvent(new KeyboardEvent('keydown',{key:'Escape',keyCode:27,bubbles:true}));}}
   trail.push(did);if(trail.length>8)trail.shift();sessionStorage.setItem('mk',trail.join(' > '));await nap(150);let l;try{l=look();}catch(e){continue;}
   if(l.b.some(x=>!hit[x])){await nap(1400);let l2={b:[]};try{l2=look();}catch(e){}for(const x of l.b)if(l2.b.includes(x)&&!hit[x]){hit[x]=1;out.push('!! '+x+' @ '+l.k+' after: '+trail.slice(-4).join(' > '));}}
   seen[l.k]=(seen[l.k]||0)+1;}
  return {out,n,seen,mode:game.mode};},[+seed,1000*(+secs||40),place==='route']).catch(async e=>{await p.waitForTimeout(2500);console.log('RELOADED',seed,String(e).slice(0,120),await p.evaluate(()=>sessionStorage.getItem('mk')));await a.b.close();process.exit(0);});
 res.out.slice(0,14).forEach(x=>console.log(seed,x));console.log(`${land} ${way} ${place} ${seed}: ${res.n} taps, ends ${res.mode}, ${Object.keys(res.seen).length} screens: ${Object.keys(res.seen).join(', ')}`);
 const e=[...new Set(a.errs.filter(e=>!/Texture key|400|409/.test(e)))];if(e.length)console.log(seed,'ERR',e.slice(0,4));await a.b.close();})().catch(e=>{console.error(String(e));process.exit(1)});
