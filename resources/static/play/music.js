// Music and place sounds, all made in code. Every homeland has its own instrument and scale, and every place its own tune:
// the tune is worked out once from the names, so Emberwick's road sounds the same each time you walk it.
(function(){
const STYLES={
  cindergard:{lead:'lute',root:196,scale:[0,2,4,5,7,9,11],dark:[0,2,3,5,7,8,10],chords:[[0,3,4,0],[0,5,3,4]]},   // hymn-like, major
  ninepeaks:{lead:'zither',root:174.6,scale:[0,2,4,7,9],dark:[0,3,5,7,10],chords:[[0,3,1,0],[0,2,3,0]]},          // five notes, bent strings
  wilds:{lead:'flute',root:146.8,scale:[0,2,3,5,7,9,10],dark:[0,1,3,5,7,8,10],chords:[[0,6,3,0],[0,3,6,0]]}       // low flute and hide drum
};
// beats: per bar. busy: how often a note falls. rest: bars of quiet after each eight, so a long walk never nags.
const PLACES={
  map:{bpm:66,beats:4,busy:.42,rest:4,vol:.8},town:{bpm:84,beats:3,busy:.62,rest:2,vol:.9},village:{bpm:74,beats:3,busy:.5,rest:3,vol:.85},
  route:{bpm:62,beats:4,busy:.36,rest:3,vol:.75,dark:true},pack:{bpm:56,beats:4,busy:.25,rest:4,vol:.6},
  combat:{bpm:112,beats:4,busy:.4,rest:0,vol:.8,dark:true,drive:1},boss:{bpm:126,beats:4,busy:.5,rest:0,vol:.9,dark:true,drive:2}
};
function dice(seed){let h=2166136261;for(const c of seed)h=Math.imul(h^c.charCodeAt(0),16777619);return()=>{h=Math.imul(h^h>>>15,2246822507);h=Math.imul(h^h>>>13,3266489909);return((h^=h>>>16)>>>0)/4294967296;};}
/** A piece: bar(n) lists that bar's notes as {at (beats), kind, freq, len (beats), vol}. The same names always give the same piece. */
function compose(style,place){
  const s=STYLES[style]||STYLES.cindergard,p=PLACES[place],roll=dice(style+'/'+place),scale=p.dark?s.dark:s.scale,n=scale.length;
  const pitch=d=>s.root*(p.drive?.75:1)*Math.pow(2,(scale[((d%n)+n)%n]+12*Math.floor(d/n))/12),chords=s.chords[p.dark?1:0];
  // two four-bar ideas, played A A B A; strong beats sit on the chord, the rest walk by step
  const idea=()=>{let d=Math.floor(roll()*3)+2;return chords.map((c,b)=>{const notes=[];
    for(let h=0;h<p.beats*2;h++){const strong=h===0||h===p.beats;
      if(roll()>(strong?.88:p.busy*(h%2?.6:1)))continue;
      d=strong?c+[0,2,4][Math.floor(roll()*3)]:d+[-1,1,1,-1,2,-2][Math.floor(roll()*6)];d=Math.max(-1,Math.min(n+3,d));
      notes.push([h/2,b===3&&h>=p.beats?c:d]);}
    return notes;});};
  const A=idea(),B=idea(),form=[A,A,B,A],cycle=16+p.rest;
  return {beats:p.beats,beat:60/p.bpm,bar(i){
    const k=i%cycle,out=[],c=chords[k%4];
    if(k<16){const notes=form[k>>2][k%4];
      notes.forEach(([at,d],j)=>{const next=j+1<notes.length?notes[j+1][0]:p.beats;out.push({at,kind:s.lead,freq:pitch(d),len:Math.min(3,next-at+.6),vol:.075*p.vol*(at===0?1:.8)});});}
    if(!p.drive){if(k%2===0||p.beats===3)out.push({at:0,kind:'pad',freq:pitch(c-n),len:p.beats*(p.beats===3?1:2),vol:.05*p.vol});
      if(p.beats===3&&k<16)for(const at of [1,2])out.push({at,kind:s.lead,freq:pitch(c+(at===1?2:4)-n),len:.8,vol:.022*p.vol});
      if(style==='wilds'&&k%2===0)out.push({at:0,kind:'drum',freq:80,len:.4,vol:.09*p.vol},{at:p.beats-.5,kind:'drum',freq:80,len:.3,vol:.05*p.vol});
    }else{for(let h=0;h<8;h++)if(p.drive>1||h!==3&&h!==6)out.push({at:h/2,kind:'bass',freq:pitch(c-n+(h===7?1:0)),len:.45,vol:(h%4?.045:.065)*p.vol});
      out.push({at:0,kind:'drum',freq:92,len:.4,vol:.13*p.vol},{at:2,kind:'drum',freq:92,len:.4,vol:.11*p.vol});
      if(p.drive>1)out.push({at:1.5,kind:'drum',freq:70,len:.3,vol:.09*p.vol},{at:3.5,kind:'drum',freq:70,len:.3,vol:.09*p.vol});}
    return out;}};
}
/** Plays one note on ctx at time t into dest. */
function sound(ctx,dest,note,t,beat){
  const len=note.len*beat,g=ctx.createGain(),osc=(type,freq,level,stop)=>{const o=ctx.createOscillator(),v=ctx.createGain();o.type=type;o.frequency.setValueAtTime(freq,t);v.gain.value=level;o.connect(v).connect(g);o.start(t);o.stop(stop);return o;};
  const shape=(attack,end)=>{g.gain.setValueAtTime(.0001,t);g.gain.linearRampToValueAtTime(note.vol,t+attack);g.gain.exponentialRampToValueAtTime(.0001,end);};
  let end=t+len;g.connect(dest);
  if(note.kind==='lute'){end=t+Math.max(.5,len);shape(.006,end);osc('triangle',note.freq,1,end);osc('sine',note.freq*2,.25,t+Math.min(.4,len));}
  else if(note.kind==='zither'){end=t+Math.max(.9,len*1.2);shape(.004,end);const o=osc('triangle',note.freq*1.018,1,end);o.frequency.exponentialRampToValueAtTime(note.freq,t+.07);osc('sine',note.freq*3,.14,t+.3);}
  else if(note.kind==='flute'){end=t+Math.max(.35,len);shape(.09,end);const o=osc('sine',note.freq,1,end);o.frequency.linearRampToValueAtTime(note.freq*1.006,t+len*.6);osc('sine',note.freq*2,.12,end);}
  else if(note.kind==='pad'){shape(len*.35,end);osc('sine',note.freq,1,end);osc('triangle',note.freq*1.5,.18,end);}
  else if(note.kind==='bass'){shape(.008,end);osc('triangle',note.freq,1,end);osc('sine',note.freq*2,.3,end);}
  else{shape(.004,end);osc('sine',note.freq,1,end).frequency.exponentialRampToValueAtTime(note.freq*.5,end);}
}

// ---------- playing ----------
let now=null,timer=null;
const homeland=()=>{const o=typeof game!=='undefined'&&game?(game.kingdom||game.origin):null;return STYLES[o]?o:'cindergard';};
const inFight=()=>typeof game!=='undefined'&&game&&game.mode==='COMBAT'&&game.enemy;
function music(name){
  const place=name==='combat'&&inFight()&&game.enemy.boss?'boss':name,id=homeland()+'/'+place;
  if(now?.id===id)return;
  if(now?.out){const out=now.out,t=now.ctx.currentTime;out.gain.cancelScheduledValues(t);out.gain.setValueAtTime(out.gain.value,t);out.gain.linearRampToValueAtTime(0,t+.9);setTimeout(()=>out.disconnect(),2500);}
  now=PLACES[place]?{id,place,piece:compose(homeland(),place),bar:0,at:0,out:null,ctx:null}:null;
  air(place);
  if(!timer)timer=setInterval(tick,250);
}
function tick(){
  const a=FX.output();if(!a||a.ctx.state!=='running'||document.hidden)return;
  airTick(a);
  if(!now||!a.on.music)return;
  if(!now.out){now.ctx=a.ctx;now.out=a.ctx.createGain();now.out.gain.value=1;now.out.connect(a.bus.music);}
  if(now.at<a.ctx.currentTime)now.at=a.ctx.currentTime+.15; // first bar, or back from a hidden tab
  if(now.at>a.ctx.currentTime+.6)return;
  const p=now.piece;for(const n of p.bar(now.bar))sound(a.ctx,now.out,n,now.at+n.at*p.beat,p.beat);
  now.at+=p.beats*p.beat;now.bar++;
}

// ---------- the air of a place: wind, birds, dripping caves ----------
let wind=null,weather={wind:0,birds:0,drips:0};
function air(place){
  const area=typeof game!=='undefined'&&game?String(game.area||''):'',winter=typeof game!=='undefined'&&game?.season?.id==='winter',road=place==='route'||place==='combat'||place==='boss';
  const cave=road&&/CAVE/.test(area),high=road&&/SPIRE|RIDGE|PEAKS|WINDSEA|TAIGA/.test(area);
  weather={wind:cave||place==='pack'?0:high?.03:winter?.022:place==='town'?.006:.012,birds:!winter&&!cave&&!high&&['map','village','route'].includes(place)?1:0,drips:cave?1:0};
}
function airTick(a){
  const t=a.ctx.currentTime;
  if(!wind){const n=a.ctx.sampleRate*4,buf=a.ctx.createBuffer(1,n,a.ctx.sampleRate),d=buf.getChannelData(0),f=a.ctx.createBiquadFilter(),s=a.ctx.createBufferSource(),fade=a.ctx.sampleRate/2;
    let v=0;const raw=new Float32Array(n+fade);for(let i=0;i<raw.length;i++)raw[i]=v=v*.97+(Math.random()*2-1)*.25;
    for(let i=0;i<n;i++)d[i]=i<fade?raw[i]*i/fade+raw[n+i]*(1-i/fade):raw[i]; // the end runs into the start, so the loop has no click
    f.type='lowpass';f.frequency.value=420;wind=a.ctx.createGain();wind.gain.value=0;s.buffer=buf;s.loop=true;s.connect(f).connect(wind).connect(a.bus.sfx);s.start();}
  wind.gain.setTargetAtTime(weather.wind*(1+.6*Math.sin(t/3.7)*Math.sin(t/9.1)),t,.8);
  if(!a.on.sfx)return;
  if(weather.birds&&Math.random()<.018){const f=1900+Math.random()*1400,k=2+Math.floor(Math.random()*3);for(let i=0;i<k;i++)FX.tone(f*(1+i*.04),.09,'sine',.012,{slide:i%2?-300:420,delay:i*.13});}
  if(weather.drips&&Math.random()<.05)FX.tone(900+Math.random()*700,.16,'sine',.022,{slide:-350});
}
FX.music=music;FX.score={compose,sound,STYLES,PLACES};
})();
