// Your own keys. The game keeps listening for its usual keys; a key you chose is turned into the usual one before anything sees it.
// Kept in this browser. Arrow keys, Enter, Esc, Tab, F, H and the numbers stay as they are.
const KEYS=(()=>{
  const LIST=[['up','Move up','w',87],['left','Move left','a',65],['down','Move down','s',83],['right','Move right','d',68],['strike','Strike','space',32],['charge','Charged strike','c',67],
    ['dodge','Dodge, ride','shift',16],['use','Work, talk','e',69],['potion','Drink a potion','q',81],['map','Map','m',77],['journal','Quest tracker','j',74]].map(([id,label,key,code])=>({id,label,key,code}));
  const FIXED=/^(arrow.*|enter|escape|tab|[0-9]|f|h|\?|f\d+|control|alt|altgraph|meta|contextmenu|capslock|dead|process|unidentified|pageup|pagedown)$/;
  const norm=k=>k===' '?'space':String(k||'').toLowerCase();
  let mine={},paused=false;
  try{const m=JSON.parse(localStorage.getItem('wf-keys')||'{}');for(const a of LIST)if(typeof m[a.id]==='string'&&m[a.id]&&!FIXED.test(m[a.id]))mine[a.id]=m[a.id];}catch(e){}
  const now=a=>mine[a.id]||a.key,find=id=>LIST.find(a=>a.id===id),save=()=>{try{localStorage.setItem('wf-keys',JSON.stringify(mine));}catch(e){}};
  const typing=e=>{if(e.target&&/^(INPUT|TEXTAREA)$/.test(e.target.tagName))return true;const ui=window.__wf&&window.__wf.scene.getScene('ui'),f=ui&&ui.entries&&ui.entries[ui.cursor];return !!f&&f.type==='field';};
  const turn=e=>{
    if(e.wfKey||paused||!Object.keys(mine).length||e.ctrlKey||e.metaKey||e.altKey||typing(e))return;
    const k=norm(e.key),a=LIST.find(x=>now(x)===k);
    if(a?a.key===k:!LIST.some(x=>x.key===k))return; // an ordinary key, or one that was not moved
    e.stopImmediatePropagation();
    if(!a)return; // its old job has moved to another key
    const key=a.key==='space'?' ':a.key==='shift'?'Shift':a.key,o=new KeyboardEvent(e.type,{key,bubbles:true,cancelable:true,repeat:e.repeat,shiftKey:e.shiftKey});
    Object.defineProperties(o,{keyCode:{value:a.code},which:{value:a.code},wfKey:{value:true}});
    if(!(e.target||window).dispatchEvent(o))e.preventDefault();
  };
  window.addEventListener('keydown',turn,true);window.addEventListener('keyup',turn,true);
  return {
    list:LIST,
    /** The key to press, as written on screen. */
    name(id){const k=now(find(id));return k.length===1?k.toUpperCase():k[0].toUpperCase()+k.slice(1);},
    /** Gives an action a key; whatever had that key takes the old one. Returns what went wrong, or ''. */
    set(id,pressed){const k=norm(pressed),a=find(id);if(!k||FIXED.test(k))return 'That key is taken by the game. Try another.';
      const other=LIST.find(x=>x!==a&&now(x)===k),old=now(a);mine[id]=k;if(other)mine[other.id]=old;for(const x of LIST)if(mine[x.id]===x.key)delete mine[x.id];save();return '';},
    reset(){mine={};save();},
    pause(on){paused=on;}
  };
})();
