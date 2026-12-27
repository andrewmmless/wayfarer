const cog=document.getElementById('cog'),menu=document.getElementById('settings'),sw=document.getElementById('s-sound-sw');
const syncSound=()=>{sw.classList.toggle('on',!FX.muted);document.getElementById('s-sound').setAttribute('aria-checked',String(!FX.muted));};
const setMenu=o=>{menu.hidden=!o;cog.setAttribute('aria-expanded',String(o));};
cog.onclick=e=>{e.stopPropagation();setMenu(menu.hidden);};
document.addEventListener('click',e=>{if(!menu.contains(e.target))setMenu(false);});
document.addEventListener('keydown',e=>{if(e.key==='Escape'&&!menu.hidden){setMenu(false);e.stopPropagation();}},true);
// Power aura: the glow under a strong hero on the map. Same switch as the V key (world.js), saved in the browser.
const auraSw=document.getElementById('s-aura-sw'),auraOn=()=>{try{return localStorage.getItem('wf-aura')!=='off';}catch(e){return true;}};
const syncAura=()=>{auraSw.classList.toggle('on',auraOn());document.getElementById('s-aura').setAttribute('aria-checked',String(auraOn()));};
document.getElementById('s-aura').onclick=e=>{e.stopPropagation();const on=!auraOn();try{localStorage.setItem('wf-aura',on?'on':'off');}catch(err){}
  const m=window.__wf&&window.__wf.scene.getScene('map');if(m)m.auraOff=!on;syncAura();};
window.addEventListener('wf-aura',syncAura);
document.getElementById('s-sound').onclick=e=>{e.stopPropagation();FX.toggleMute();syncSound();};
document.getElementById('s-full').onclick=()=>{setMenu(false);const d=document,el=d.documentElement;try{if(d.fullscreenElement||d.webkitFullscreenElement)(d.exitFullscreen||d.webkitExitFullscreen).call(d);else(el.requestFullscreen||el.webkitRequestFullscreen).call(el);}catch(err){}};
document.getElementById('s-help').onclick=()=>{setMenu(false);window.dispatchEvent(new KeyboardEvent('keydown',{key:'h',bubbles:true}));};
document.getElementById('s-heroes').onclick=async()=>{setMenu(false);
  try{const v=await (await fetch('/api/characters',{credentials:'same-origin'})).json();
    let o=document.getElementById('heroes');if(o)o.remove();o=document.createElement('div');o.id='heroes';
    o.style.cssText='position:fixed;inset:0;z-index:50;background:rgba(0,0,0,.6);display:flex;align-items:center;justify-content:center';
    o.innerHTML='<div style="background:#1d1613;border:1px solid #6b4f3a;border-radius:12px;padding:18px;min-width:300px;color:#f3e6d3"><h3 style="margin:0 0 10px">Your heroes</h3>'+v.slots.map(s=>'<button data-s="'+s.slot+'" '+(s.active?'disabled':'')+' style="display:block;width:100%;margin:6px 0;padding:10px;border-radius:8px;border:1px solid #6b4f3a;background:#2b211b;color:#f3e6d3;cursor:pointer;text-align:left">'+(s.empty?'New hero · slot '+(s.slot+1):String(s.name).replace(/</g,'')+' · '+String(s.type).toLowerCase()+' Lv '+s.level+(s.active?' (playing)':''))+'</button>').join('')+'<button id="heroes-x" style="margin-top:8px;padding:8px 12px;border-radius:8px;border:0;background:#4a3320;color:#f3e6d3;cursor:pointer">Close</button></div>';
    document.body.appendChild(o);o.querySelector('#heroes-x').onclick=()=>o.remove();
    o.querySelectorAll('button[data-s]').forEach(b=>b.onclick=async()=>{try{const c=await (await fetch('/api/csrf')).json();const r=await fetch('/api/characters/select',{method:'POST',credentials:'same-origin',headers:{[c.headerName]:c.token,'Content-Type':'application/json'},body:JSON.stringify({slot:+b.dataset.s,generation:v.generation})});if(!r.ok){const e=await r.json().catch(()=>({}));alert(e.error||'Could not switch hero.');return;}location.reload();}catch(err){alert('Could not switch hero.');}});
  }catch(err){alert('Could not load your heroes.');}
};
document.getElementById('s-out').onclick=async()=>{try{const c=await (await fetch('/api/csrf')).json();await fetch('/api/logout',{method:'POST',headers:{[c.headerName]:c.token}});}catch(err){}location.href='/play/index.html';};
// Comfort: loudness, a still camera and larger panel text on phones. All kept in this browser.
const WORDS=['off','low','full'],byId=id=>document.getElementById(id);
const syncComfort=()=>{
  for(const k of ['music','sfx'])byId('s-'+k).querySelector('kbd').textContent=WORDS[FX.level(k)];
  for(const [id,on] of [['s-shake',!FX.still],['s-big',document.documentElement.classList.contains('big-text')],['s-calm',calmPractice()]]){byId(id).setAttribute('aria-checked',String(on));byId(id).querySelector('.sw').classList.toggle('on',on);}
};
for(const k of ['music','sfx'])byId('s-'+k).onclick=e=>{e.stopPropagation();FX.nextLevel(k);if(k==='sfx')FX.sfx('coin');syncComfort();};
byId('s-shake').onclick=e=>{e.stopPropagation();FX.toggleStill();syncComfort();};
byId('s-calm').onclick=e=>{e.stopPropagation();try{localStorage.setItem('wf-calm',calmPractice()?'0':'1');}catch(err){}syncComfort();};
byId('s-big').onclick=e=>{e.stopPropagation();const on=document.documentElement.classList.toggle('big-text');try{localStorage.setItem('wf-big',on?'1':'0');}catch(err){}syncComfort();};
try{document.documentElement.classList.toggle('big-text',localStorage.getItem('wf-big')==='1');}catch(err){}
// What's new: play/news.json is written by scripts/update_history.py. A dot marks news this browser has not opened yet.
const readNews=()=>fetch('/play/news.json').then(r=>r.ok?r.json():[]),newsDots=on=>{for(const d of [cog,byId('s-news')])d.querySelector('.dot').hidden=!on;};
setTimeout(()=>readNews().then(n=>{let seen='';try{seen=localStorage.getItem('wf-news')||'';}catch(err){}newsDots(!!n.length&&n[0].title!==seen);}).catch(()=>{}),6000);
/** A small page over the game: a title, whatever is put on it, and Close. */
const page=(title,closed)=>{
  byId('news')?.remove();const o=document.createElement('div'),card=document.createElement('div'),put=(tag,text)=>{const el=document.createElement(tag);el.textContent=text;card.appendChild(el);return el;};
  o.id='news';card.className='card';card.setAttribute('role','dialog');card.setAttribute('aria-label',title);o.appendChild(card);put('h2',title);
  const close=()=>{o.remove();document.removeEventListener('keydown',key,true);if(closed)closed();},key=e=>{e.stopPropagation();if(e.key==='Escape'){e.preventDefault();close();}};
  document.addEventListener('keydown',key,true);o.onclick=e=>{if(e.target===o)close();};document.body.appendChild(o);
  return {put,end(){const b=put('button','Close');b.onclick=close;b.focus({preventScroll:true});}};
};
byId('s-news').onclick=async()=>{setMenu(false);let n=[];try{n=await readNews();}catch(err){}
  const p=page('What’s new');
  if(!n.length)p.put('p','The news could not be loaded.');
  for(const x of n){p.put('h3',x.title);p.put('p',x.text);if(x.date)p.put('time',new Date(x.date+'T00:00:00Z').toLocaleDateString('en-GB',{day:'numeric',month:'long',timeZone:'UTC'}));}
  p.end();
  if(n.length){try{localStorage.setItem('wf-news',n[0].title);}catch(err){}newsDots(false);}};
// Keys: press an action, then the key you want for it (keys.js).
byId('s-keys').onclick=()=>{setMenu(false);
  let waiting=null;const rows={},hear=e=>{if(!waiting)return;e.preventDefault();e.stopImmediatePropagation();const id=waiting;waiting=null;note.textContent=e.key==='Escape'?HOW:KEYS.set(id,e.key)||HOW;show();};
  const HOW='Choose an action, then press the key you want. Arrow keys always move too.';
  KEYS.pause(true);window.addEventListener('keydown',hear,true);
  const p=page('Keys',()=>{KEYS.pause(false);window.removeEventListener('keydown',hear,true);}),note=p.put('p',HOW);
  const show=()=>{for(const a of KEYS.list)rows[a.id].textContent=waiting===a.id?'Press a key':KEYS.name(a.id);};
  for(const a of KEYS.list){const b=p.put('button',a.label);b.className='key';rows[a.id]=document.createElement('kbd');b.appendChild(rows[a.id]);b.onclick=()=>{waiting=a.id;b.blur();show();};}
  p.put('button','Back to the usual keys').onclick=()=>{waiting=null;KEYS.reset();show();};
  show();p.end();};
syncComfort();syncSound();syncAura();
