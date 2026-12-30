// How each homeland grows besides fighting (server rules: src/PathPractice.java, plan: top of docs/POWER_SYSTEM.md).
// Nine Peaks: qi runs round a ring of gates; press as it reaches each one, hold where two gates are joined. Cindergard: bells ring a
// phrase; ring it back. Both work with one key, a mouse or one thumb. Calm mode does it for you, for a middling result.
// Part of the 2D client: plain scripts loaded in order by index.html, sharing globals.
const PRACTICE={CLEAN:105,NEAR:210,SLOTS:12};
const calmPractice=()=>{try{return localStorage.getItem('wf-calm')==='1';}catch(e){return false;}};
/** One circuit: which twelfths of the ring hold a gate, and which gate is held on to the next. Never closer than two twelfths. */
function qiCircuit(gates,held,rnd=Math.random){
  for(let t=0;t<200;t++){const all=[...Array(PRACTICE.SLOTS-1)].map((_,i)=>i+1),out=[];
    while(all.length&&out.length<gates){const s=all.splice(Math.floor(rnd()*all.length),1)[0];if(out.every(o=>Math.abs(o-s)>=2))out.push(s);}
    if(out.length===gates){out.sort((a,b)=>a-b);const hold=held?Math.floor(rnd()*(gates-1)):-1;return {slots:out,hold};}}
  return {slots:[1,3,5,7,9,11].slice(0,gates),hold:held?0:-1};
}
/** The whole sitting for a tier (0 to 5): four circuits, each a little quicker; higher realms have more gates. */
function qiSitting(tier,rnd,deep){return (deep?[0,1,2,3,4,5]:[0,1,2,3]).map(i=>({...qiCircuit(Math.min(6,4+(i>1?1:0)+(tier>1?1:0)+(tier>3?1:0)),i>0,rnd),ms:Math.round((3500-i*250)*(1-.03*tier))}));}
/** Dark cloth over the world and the hero in the middle of it. Returns what both games draw on. */
function practiceStage(scene,word){
  scene.sitting=true; // this screen is drawn on the canvas, with no menu: the random testers must not call it frozen
  const cam=scene.cameras.main,cx=cam.width/2,cy=Math.min(cam.height,H)*.5,D=900,kit=[];
  const add=o=>{kit.push(o);return o.setScrollFactor(0);};
  const veil=add(scene.add.rectangle(cx,cam.height/2,cam.width+40,cam.height+40,0x0b0f16,.8).setDepth(D).setAlpha(0));scene.tweens.add({targets:veil,alpha:1,duration:350});
  const g=add(scene.add.graphics().setDepth(D+2)),hero=add(heroImg(scene,cx,cy,84).setDepth(D+3));
  const cv=scene.game.canvas,shrunk=Phaser.Math.Clamp(cv.width/(cv.clientWidth||cv.width),1,2.1); // an upright phone shows the picture small
  const style=(size,color)=>({fontFamily:UFONT,fontSize:Math.round(size*shrunk)+'px',fontStyle:'bold',color,stroke:'#0b0f16',strokeThickness:5,align:'center'});
  const title=add(scene.add.text(cx,cy-Math.min(215,cy-22),word,style(19,'#f3ead8')).setOrigin(.5).setDepth(D+4));
  const hint=add(scene.add.text(cx,cy+Math.min(205,cam.height-cy-30),'',{...style(15,'#c9d3dc'),wordWrap:{width:cam.width-40}}).setOrigin(.5).setDepth(D+4));
  const call=add(scene.add.text(cx,cy-62,'',style(17,'#ffffff')).setOrigin(.5).setDepth(D+5));
  return {cx,cy,g,hero,title,hint,call,R:Math.min(150,cy-52,cam.height-cy-62),style,add,D,
    say(t,c){call.setText(t).setColor(c||'#ffffff').setAlpha(1).setY(cy-62);scene.tweens.killTweensOf(call);scene.tweens.add({targets:call,alpha:0,y:cy-78,duration:480});},
    end(){scene.sitting=false;kit.forEach(o=>o.destroy());}};
}
/** Runs a game made of press, lift and frame until it calls done(score), or null when the player gets up. Clock time, not frames. */
function practiceRun(scene,make){
  return new Promise(resolve=>{
    let over=false;const st={done:null};
    const down=e=>{if(e.repeat){eat(e);return;}if(e.code==='Escape'){eat(e);finish(null);return;}const n=/^(Digit|Numpad)[1-4]$/.test(e.code)?+e.code.slice(-1):0;
        if(['Space','Enter','KeyE'].includes(e.code)||n||/^Arrow/.test(e.code)){eat(e);game1.press(n,e.code);}},
      up=e=>{if(['Space','Enter','KeyE'].includes(e.code)){eat(e);game1.lift&&game1.lift();}},eat=e=>{e.preventDefault();e.stopImmediatePropagation();},
      tap=p=>game1.press(0,'tap',p),untap=()=>game1.lift&&game1.lift(),frame=()=>{if(!over)game1.frame(performance.now());};
    const finish=score=>{if(over)return;over=true;window.removeEventListener('keydown',down,true);window.removeEventListener('keyup',up,true);
      scene.input.off('pointerdown',tap);scene.input.off('pointerup',untap);scene.events.off('update',frame);scene.events.off('shutdown',gone);scene.game.events.off('uiInteract',deck);scene.game.events.off('uiClose',quit);scene.game.events.off('uiMenu',quit);resolve(score);};
    const gone=()=>finish(null),deck=()=>game1.press(0,'deck'),quit=()=>finish(null);
    const game1=make(finish);
    window.addEventListener('keydown',down,true);window.addEventListener('keyup',up,true);scene.input.on('pointerdown',tap);scene.input.on('pointerup',untap);
    scene.events.on('update',frame);scene.events.once('shutdown',gone);scene.game.events.on('uiInteract',deck);scene.game.events.on('uiClose',quit);scene.game.events.on('uiMenu',quit); // on a phone, Menu is the only way to get up early
  });
}
const QI_NOTES=[261.6,293.7,329.6,392,440,523.3,587.3,659.3]; // five-tone scale: any order sounds right
async function qiGame(scene,deep){
  const st=practiceStage(scene,deep?'Open your meridians':'Follow the qi'),tier=game.ascension?.tierIndex||0,rounds=qiSitting(tier,undefined,deep),calm=calmPractice(),touch=TouchPad.supported();
  const total=rounds.reduce((n,r)=>n+r.slots.length+(r.hold>=0?1:0),0);let points=0;
  st.hint.setText(calm?'Calm: just breathe.':(touch?'Tap':'Press Space')+' as the light meets each gate. Hold across a joined pair.');
  const at=s=>-Math.PI/2+s/PRACTICE.SLOTS*Math.PI*2,xy=(s,r=st.R)=>[st.cx+Math.cos(at(s))*r,st.cy+Math.sin(at(s))*r];
  let i=0,t0=performance.now()+1300,marks=[],holding=null,flow=0;
  const load=()=>{const r=rounds[i];marks=r.slots.map((s,k)=>({s,held:k===r.hold,at:t0+s/PRACTICE.SLOTS*r.ms,got:null}));st.title.setText((deep?'Meridian ':'Circuit ')+(i+1)+' of '+rounds.length);};load();
  const grade=off=>Math.abs(off)<=PRACTICE.CLEAN?1:Math.abs(off)<=PRACTICE.NEAR?.5:0;
  const mark=(m,v,sound)=>{m.got=v;points+=v;flow=v===1?flow+1:v?flow:0;if(v){FX.tone(QI_NOTES[Math.min(7,sound)],.5,'sine',v===1?.13:.07);if(v===1)FX.tone(QI_NOTES[Math.min(7,sound)]*2,.35,'triangle',.04);}st.say(v===1?(flow>4?'Clear ×'+flow:'Clear'):v?'Close':'Missed',v===1?'#9ff0d8':v?'#ffe0a0':'#b7a7a7');};
  const score=await practiceRun(scene,done=>({
    press(){if(calm||holding)return;const now=performance.now(),k=marks.findIndex(m=>m.got===null&&Math.abs(now-m.at)<=PRACTICE.NEAR);
      if(k<0){flow=0;return;}mark(marks[k],grade(now-marks[k].at),k);if(marks[k].held&&marks[k+1])holding=marks[k+1];},
    lift(){if(!holding)return;const m=holding,now=performance.now();holding=null;if(m.end!==undefined)return;m.end=grade(now-m.at);points+=m.end;m.got=m.end;
      if(m.end){FX.tone(QI_NOTES[Math.min(7,marks.indexOf(m)+1)],.6,'sine',.12);flow++;st.say(m.end===1?'Held':'Held, nearly',m.end===1?'#9ff0d8':'#ffe0a0');}else{flow=0;st.say('Let go too soon','#b7a7a7');}},
    frame(now){
      const r=rounds[i],p=(now-t0)/r.ms,slot=p*PRACTICE.SLOTS;
      if(calm)for(const [k,m] of marks.entries())if(m.got===null&&now>=m.at){mark(m,1,k);st.call.setText('');}
      for(const m of marks)if(m.got===null&&now>m.at+PRACTICE.NEAR){if(holding===m){holding=null;m.end=.5;points+=.5;m.got=.5;}else mark(m,0,0);}
      const g=st.g;g.clear();
      g.lineStyle(10,0x24303c,1).strokeCircle(st.cx,st.cy,st.R);g.lineStyle(2,0x51677a,1).strokeCircle(st.cx,st.cy,st.R);
      const glow=Math.min(1,points/total*1.1);g.fillStyle(0x7fe3cf,.10+.22*glow).fillCircle(st.cx,st.cy,40+24*glow+2*Math.sin(now/300));
      marks.forEach((m,k)=>{const [x,y]=xy(m.s),n=marks[k+1];
        if(m.held&&n)g.lineStyle(10,m.got?0x7fe3cf:0xd9b46a,.75).beginPath().arc(st.cx,st.cy,st.R,at(m.s),at(n.s)).strokePath();
      });
      marks.forEach(m=>{const [x,y]=xy(m.s),c=m.got===null?0xf3e0b0:m.got===1?0x7fe3cf:m.got?0xd9b46a:0x5a5060;
        g.fillStyle(0x0b0f16,1).fillCircle(x,y,15);g.lineStyle(3,c,1).strokeCircle(x,y,14);if(m.got)g.fillStyle(c,1).fillCircle(x,y,8);});
      if(p>=0)for(let q=7;q>=0;q--){const s=slot-q*.16;if(s<0||s>PRACTICE.SLOTS)continue;const [x,y]=xy(s);g.fillStyle(q?0x8fead8:0xffffff,q?.5-.055*q:1).fillCircle(x,y,q?9-q*.7:9);}
      else{const [x,y]=xy(0);g.fillStyle(0xffffff,.5+.5*Math.sin(now/90)).fillCircle(x,y,8);}
      if(p>=1){i++;if(i>=rounds.length){done(calm?60:Math.round(100*points/total));return;}
        t0=now+520;load();}
    }}));
  st.end();return score;
}
/** What a prayer asks for: one bell phrase that grows by a note each time. */
const bellPhrase=(n,rnd=Math.random)=>{const out=[];while(out.length<n){const b=Math.floor(rnd()*4);if(out.length>1&&out[out.length-1]===b&&out[out.length-2]===b)continue;out.push(b);}return out;};
const BELL_NOTES=[392,493.9,587.3,784];
async function bellGame(scene){
  const rank=game.ranks?.index||0,LAST=5+Math.min(3,rank),phrase=bellPhrase(LAST),calm=calmPractice(),st=practiceStage(scene,'Listen'),touch=TouchPad.supported();
  st.hero.y=st.cy+62;st.call.y=st.cy+4;
  const gap=Math.min(150,(scene.cameras.main.width-70)/4),bx=i=>st.cx+(i-1.5)*gap,by=st.cy-52,labels=[0,1,2,3].map(i=>st.add(scene.add.text(bx(i),by+52,String(i+1),st.style(17,'#e8dcc0')).setOrigin(.5).setDepth(st.D+4)));
  st.hint.setText(calm?'Calm: listen, and the bells do the rest.':touch?'Tap the bells in the same order.':'Ring them back with 1 2 3 4, or click.');
  const lit=[0,0,0,0];let len=3,turn='wait',next=performance.now()+1100,k=0,slips=0,rung=0;
  const ring=(b,now)=>{lit[b]=now+420;FX.tone(BELL_NOTES[b],1.1,'sine',.15);FX.tone(BELL_NOTES[b]*2.76,.5,'sine',.035);};
  const score=await practiceRun(scene,done=>({
    press(n,code,p){if(turn!=='answer'||calm)return;let b=n-1;
      if(b<0&&p){b=[0,1,2,3].findIndex(i=>Math.abs(p.x-bx(i))<gap/2&&Math.abs(p.y-by)<140);}if(b<0)return;
      const now=performance.now();ring(b,now);if(b!==phrase[k]||k+1>=len)st.title.setText('');
      if(b===phrase[k]){k++;rung=Math.max(rung,k);if(k>=len){if(len>=LAST){turn='over';next=now+900;st.say('Every bell','#ffe9a8');return;}len++;turn='wait';next=now+950;st.say('Yes','#ffe9a8');}}
      else{slips++;FX.tone(150,.3,'sine',.08);st.say(slips>1?'The bells fall quiet':'Listen again','#e0b0a0');turn=slips>1?'over':'wait';next=now+1200;}},
    frame(now){
      if(turn==='wait'&&now>=next){turn='play';k=0;next=now;st.title.setText('Listen');}
      if(turn==='play'&&now>=next){if(k<len){ring(phrase[k],now);k++;next=now+Math.max(430,620-len*18);}else{turn='answer';k=0;next=now+(calm?500:12000);st.title.setText(calm?'':'Now you');}}
      if(turn==='answer'&&now>=next){if(calm){if(len>=LAST)turn='over';else{len++;turn='wait';next=now+300;}}else{slips++;turn=slips>1?'over':'wait';next=now+600;}}
      if(turn==='over'&&now>=next){done(calm?60:Math.max(10,Math.round(100*(len-3+(rung>=LAST&&len>=LAST?1:0))/(LAST-2))-slips*5));return;}
      const g=st.g;g.clear();
      for(let i=0;i<4;i++){const on=Math.max(0,(lit[i]-now)/420),x=bx(i)+Math.sin(now/45)*7*on,y=by,s=1-.09*i;
        if(on)g.fillStyle(0xffe9a8,.28*on).fillCircle(bx(i),y+8,58);
        const c=on?0xffe08a:0xb98f4c;g.lineStyle(3,0x6b5232,1).lineBetween(bx(i),y-46,x,y-24*s);
        g.fillStyle(c,1).fillCircle(x,y-12*s,17*s).fillRect(x-17*s,y-12*s,34*s,24*s).fillTriangle(x-17*s,y-2,x-29*s,y+17*s,x+29*s,y+17*s).fillTriangle(x-17*s,y-2,x+17*s,y-2,x+29*s,y+17*s);
        g.fillStyle(0x6b5232,1).fillCircle(x-Math.sin(now/45)*5*on,y+21*s,6*s);}
      if(turn==='answer')for(let i=0;i<len;i++)g.fillStyle(i<k?0xffe08a:0x4a4438,1).fillCircle(st.cx+(i-(len-1)/2)*20,by-76,6);
    }}));
  st.end();return score;
}
/** Sit or kneel, play it, and take what it gives. place: a marked place, or null for open ground. */
async function doPractice(scene,place){
  const pr=game.practice;if(!pr||scene._practice||scene._gp)return;
  if(game.mode!=='TOWN'){flash('Finish your expedition first.');return;}
  const deep=place?.id==='meridians';
  if(pr.wins&&!deep){flash(pr.unsettled+' '+(pr.wins===1?'One more won fight.':pr.wins+' more won fights.'));FX.sfx('deny');return;}
  scene._practice=true;scene.openNow();scene.target=null;scene.registry.set('hint','');
  try{
    game=await api('/api/command',{version:game.version,action:'practice',value:place?place.id:''});
    const was=game.player.level,t0=performance.now(),score=await (pr.kind==='qi'?qiGame:bellGame)(scene,deep);
    if(!scene.sys.isActive())return;
    if(score===null){flash('You get up again.');return;}
    const early=8300-(performance.now()-t0);if(early>0)await new Promise(f=>setTimeout(f,early)); // an unlucky short prayer still takes its time
    const from=(game.log||[]).length?game.log[game.log.length-1]:'';
    game=await api('/api/command',{version:game.version,action:'practice_done',value:String(score)});
    const lines=game.log.slice(game.log.lastIndexOf(from)+1);
    FX.sfx(score>=50?'level':'heal');FX.burst(scene,scene.hero.x,scene.hero.y-10,pr.kind==='qi'?0x8fead8:0xffe08a,score>=85?46:24,300);
    lastLevel=game.player.level;if(game.player.level>was)FX.banner('LEVEL UP!','You reached level '+game.player.level);
    flash(lines[0]||'');if(lines[1])setTimeout(()=>flash(lines[1]),3600);
    refreshPractice(scene);
  }catch(e){flash(e.message);FX.sfx('deny');if(e.status===409)game=await api('/api/game');}
  finally{scene._practice=false;if(scene.sys.isActive()){scene.game.events.emit('uiClose');scene.refreshHud&&scene.refreshHud();}}
}
/** What stands at each place: painted pieces that are already in the game. */
const PRACTICE_ART={'under-bell':['bldg-bell-tower',120]};
function placePractice(scene,S,inTown){
  scene.practice=[];const pr=game.practice;if(!pr)return;
  const CLEAR=[];for(let a=-4;a<=4;a++)for(let b=-3;b<=5;b++)CLEAR.push([a,b]); // room around it, so no roof hangs over the place
  for(const p of pr.places){
    const at={x:0,y:0,setPosition(x,y){this.x=x;this.y=y;return this;}};let c=mapCol(p.at[0]),r=mapRow(p.at[1]);
    // the nearest open ground that is not in a town: a place must never be walled in
    const ok=(c,r)=>c>4&&r>4&&c<WORLD_COLS-4&&r<WORLD_ROWS-4&&!inTown(c,r)&&CLEAR.every(([a,b])=>!scene.walk.blocked((c+a+.5)*S,(r+b+.5)*S))&&!(scene.pois||[]).some(o=>Math.hypot(o.x-(c+.5)*S,o.y-(r+.5)*S)<180);
    let hit=null;for(let k=0;k<30&&!hit;k++)for(let a=0;a<Math.max(1,k*8)&&!hit;a++){const t=a/Math.max(1,k*8)*Math.PI*2,cc=c+Math.round(Math.cos(t)*k),rr=r+Math.round(Math.sin(t)*k);if(ok(cc,rr))hit=[cc,rr];}
    if(!hit)continue;scene.walk.place(at,(hit[0]+.5)*S,(hit[1]+.5)*S);
    const o={id:'pp-'+p.id,kind:'practice',place:p.id,x:at.x,y:at.y-30,parts:[]};scene.practice.push(o);
    const qi=pr.kind==='qi',art=qi?PRACTICE_ART[p.id]||['landmark-standing-stones',84]:['landmark-lone-shrine',92];
    o.glow=scene.add.ellipse(at.x,at.y+10,qi?120:90,qi?44:32,0xffffff,.2).setDepth(3.1).setBlendMode('ADD');
    o.tw=scene.tweens.add({targets:o.glow,scale:1.22,alpha:.08,yoyo:true,repeat:-1,duration:1700,ease:'Sine.easeInOut'});
    if(qi)o.motes=scene.add.particles(at.x,at.y+8,'spark',{x:{min:-46,max:46},y:{min:-8,max:8},lifespan:2400,speedY:{min:-34,max:-14},scale:{start:.4,end:0},alpha:{start:.8,end:0},tint:0x9ff0d8,frequency:260,blendMode:'ADD'}).setDepth(4);
    if(art&&artOk(art[0])){scene.walk.add(at.x-26,at.y-34,52,18);artLoad(scene,[art[0]],()=>{const im=artStand(scene,at.x,at.y-14,art[0],art[1]);if(im){im.setDepth(3.4);o.im=im;drawPractice(scene,o);}});}
    drawPractice(scene,o);
  }
}
/** A place's look and prompt, from what the server last said about it. */
function drawPractice(scene,o){
  const pr=game.practice,p=pr&&pr.places.find(x=>x.id===o.place);if(!p)return;
  const qi=pr.kind==='qi',strong=p.level>game.player.level+3?' · Lv '+p.level+'+':'';
  o.label=!p.lit?'Dark shrine: '+p.name+strong:!qi&&(p.last||pr.wins)?'Vows: '+p.name:pr.verb+': '+p.name;
  o.glow.setFillStyle(qi?0x7fe3cf:0xffd98a,1).setVisible(p.lit);
  if(o.im)p.lit?o.im.clearTint():o.im.setTint(0x6f7488);
  if(o.motes)p.last?o.motes.stop():o.motes.start();
}
const practicePlace=o=>game.practice?.places.find(p=>p.id===o.place);
/** Its mark on the maps: a diamond, pale jade for a vein, gold for a lit shrine, grey for a dark one, hollow while it rests. */
function practicePin(g,o,x,y,r){
  const p=practicePlace(o);if(!p)return;const c=!p.lit?0x8b90a4:game.practice.kind==='qi'?0x9ff0d8:0xffd98a,pts=[{x,y:y-r},{x:x+r,y},{x,y:y+r},{x:x-r,y}];
  g.fillStyle(0x10160f,1).fillPoints(pts.map(q=>({x:x+(q.x-x)*1.5,y:y+(q.y-y)*1.5})),true);if(p.last)g.lineStyle(1.5,c,1).strokePoints(pts,true,true);else g.fillStyle(c,1).fillPoints(pts,true);
}
/** For the Path page: how the practice stands, and the way to the nearest place that suits you. */
function practiceLine(){
  const p=game.practice;if(!p)return '';
  return p.kind==='qi'?(p.wins?'Your qi is stirred: '+p.wins+(p.wins===1?' more won fight':' more won fights')+' to settle it.':'Your qi is settled. Sit anywhere outside a town, or at a spirit vein for more.')
    :(p.wins?'Your last prayer still rings: '+p.wins+(p.wins===1?' more won fight':' more won fights')+' first.':'You may pray at a lit shrine. Dark ones must be won back first.');
}
function practiceNearest(scene){
  const pr=game.practice;if(!pr||!scene.practice?.length)return null;
  const fit=scene.practice.filter(o=>{const p=practicePlace(o);return p&&!p.last&&p.level<=game.player.level+3;}),far=o=>Math.hypot(o.x-scene.hero.x,o.y-scene.hero.y);
  return fit.sort((a,b)=>far(a)-far(b)||0)[0]||null;
}
/** Set out for the nearest place that suits the hero. */
function walkToPractice(scene,spot=practiceNearest(scene)){
  scene.game.events.emit('uiClose');if(!spot){flash('Nothing near suits you yet.');return;}
  scene.waypoint={x:spot.x,y:spot.y+40,label:practicePlace(spot).name};scene.target={x:spot.x,y:spot.y+45};
}
/** This land's own way to grow, for the Journal, whenever it is ready. */
function practiceHorizon(){
  const p=game.practice;if(!p||p.wins)return null;const lit=p.places.some(x=>x.lit);
  return {id:'practice',kind:'Your way',practice:true,label:p.kind==='qi'?'Cultivate at a spirit vein':lit?'Pray at a shrine':'Win back a dark shrine',
    detail:p.kind==='qi'?'Your qi is settled. Guide it well and you grow without a fight.':lit?'Repeat the bells and the light answers with Faith.':'Drive out what haunts it. Then you can pray there, and swear vows.'};
}
function refreshPractice(scene){for(const o of scene.practice||[])drawPractice(scene,o);}
/** The vow you hold, or the three offered, as buttons. add and lines belong to the page that shows them. */
function vowButtons(V,town,add,lines){
  if(V.now){lines.push('Your vow: '+V.now.text+' '+V.now.at+' of '+V.now.goal+'.');return add('vow-drop','Let the vow go',V.now.name+'. It costs nothing.',town,'vow','drop','You let the vow go.');}
  if(!V.open){lines.push('Win back a dark shrine to swear your first vow.');return '';}
  if(onPhone())lines.push(...V.offered.map(v=>v.name.replace('Vow of the ','')+': '+v.text)); // phones show a button's name alone
  return V.offered.map(v=>add('vow-'+v.id,'Swear: '+v.name,v.text,town,'vow',v.id,v.name+'.')).join('');
}
/** At a lit shrine that cannot be prayed at now: the vows. */
function vowPanel(scene,p){
  const R=game.ranks;scene.openNow();const binds=[],lines=[p.text];
  const add=(id,label,desc,on,action,value)=>{binds.push([id,value]);return '<button id="'+id+'" data-plain data-desc="'+esc(desc)+'"'+(on?'':' disabled')+'>'+esc(label)+'</button>';};
  const h=vowButtons(R.vows,true,add,lines);
  $('panel').innerHTML='<h2>'+esc(p.name)+'</h2><p>'+esc(lines.join('\n'))+'</p>'+h;
  for(const [id,value] of binds)$(id).onclick=async()=>{
    $('panel').querySelectorAll('button').forEach(b=>b.disabled=true);
    try{game=await api('/api/command',{version:game.version,action:'vow',value});FX.sfx('level');flash((game.log||[]).slice(-1)[0]);}
    catch(e){flash(e.message);FX.sfx('deny');if(e.status===409)game=await api('/api/game');}
    if(scene.sys.isActive())scene.game.events.emit('uiClose');};
}
async function usePractice(scene,o){
  const p=game.practice?.places.find(x=>x.id===o.place);if(!p)return;
  if(!p.lit){wildFight(scene,'shrine:'+p.id);return;}
  if(p.lit&&game.ranks?.vows&&(p.last||game.practice.wins)){vowPanel(scene,p);return;}
  if(p.last){flash(game.practice.kind==='qi'?'This vein is thin from last time. Sit somewhere else first.':'You prayed here last time. Carry the light to another shrine.');FX.sfx('deny');return;}
  doPractice(scene,p);
}
