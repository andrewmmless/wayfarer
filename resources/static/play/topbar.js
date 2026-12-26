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
  for(const [id,on] of [['s-shake',!FX.still],['s-big',document.documentElement.classList.contains('big-text')]]){byId(id).setAttribute('aria-checked',String(on));byId(id).querySelector('.sw').classList.toggle('on',on);}
};
for(const k of ['music','sfx'])byId('s-'+k).onclick=e=>{e.stopPropagation();FX.nextLevel(k);if(k==='sfx')FX.sfx('coin');syncComfort();};
byId('s-shake').onclick=e=>{e.stopPropagation();FX.toggleStill();syncComfort();};
byId('s-big').onclick=e=>{e.stopPropagation();const on=document.documentElement.classList.toggle('big-text');try{localStorage.setItem('wf-big',on?'1':'0');}catch(err){}syncComfort();};
try{document.documentElement.classList.toggle('big-text',localStorage.getItem('wf-big')==='1');}catch(err){}
// What's new: play/news.json is written by scripts/update_history.py. A dot marks news this browser has not opened yet.
const readNews=()=>fetch('/play/news.json').then(r=>r.ok?r.json():[]),newsDots=on=>{for(const d of [cog,byId('s-news')])d.querySelector('.dot').hidden=!on;};
setTimeout(()=>readNews().then(n=>{let seen='';try{seen=localStorage.getItem('wf-news')||'';}catch(err){}newsDots(!!n.length&&n[0].title!==seen);}).catch(()=>{}),6000);
byId('s-news').onclick=async()=>{setMenu(false);let n=[];try{n=await readNews();}catch(err){}
  byId('news')?.remove();const o=document.createElement('div'),card=document.createElement('div'),put=(tag,text)=>{const el=document.createElement(tag);el.textContent=text;card.appendChild(el);return el;};
  o.id='news';card.className='card';card.setAttribute('role','dialog');card.setAttribute('aria-label','What’s new');o.appendChild(card);put('h2','What’s new');
  if(!n.length)put('p','The news could not be loaded.');
  for(const x of n){put('h3',x.title);put('p',x.text);if(x.date)put('time',new Date(x.date+'T00:00:00Z').toLocaleDateString('en-GB',{day:'numeric',month:'long',timeZone:'UTC'}));}
  const key=e=>{if(e.key==='Escape'||e.key==='Enter'){e.stopPropagation();e.preventDefault();close();}},close=()=>{o.remove();document.removeEventListener('keydown',key,true);};
  document.addEventListener('keydown',key,true);put('button','Close').onclick=close;o.onclick=e=>{if(e.target===o)close();};document.body.appendChild(o);
  if(n.length){try{localStorage.setItem('wf-news',n[0].title);}catch(err){}newsDots(false);}};
syncComfort();syncSound();syncAura();
