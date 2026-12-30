// What roams the open country (server rules: src/WildFight.java). Foes live in cells of the map and appear just out of sight, so there is
// something to meet wherever you walk, never a crowd, and never the same spot again soon. You see them first; those near your strength come
// at you and can be outrun; those you have outgrown leave you alone unless you press Enter on them.
// Part of the 2D client: plain scripts loaded in order by index.html, sharing globals.
const ROAM={CELL:620,MOST:6,NEAR:1250,FAR:1750,SEE:215,CHASE:150,PATIENCE:4500,GRACE:5000,REST:240000,SHARE:.62,SCENES:.22};
const roamLevel=h=>Phaser.Math.Clamp(game.player.level,h.min,h.max);
/** The country under a spot of the map, if anything lives there. */
const roamHabitat=(x,y)=>{const n=kingdomBiome(x/48,y/48,WORLD_COLS,WORLD_ROWS).name;return (game.roaming||[]).find(h=>h.biome===n);};
function roamStart(scene){
  scene.foes=[];scene.roamSeed=Math.floor(Math.random()*1e6);scene.roamRest=ROAM.rest||(ROAM.rest=new Map());scene.roamAt=0;scene.graceTill=scene.time.now+ROAM.GRACE;
}
/** A steady number from 0 to 1 for a cell: the same all visit long. */
const roamRoll=(seed,cx,cy,n)=>{const v=Math.sin(cx*127.1+cy*311.7+seed*.013+n*74.7)*43758.5453;return v-Math.floor(v);};
function roamSpawn(scene){
  const hx=scene.hero.x,hy=scene.hero.y,view=scene.cameras.main.worldView,now=Date.now();
  for(const f of [...scene.foes])if(Math.hypot(f.sp.x-hx,f.sp.y-hy)>ROAM.FAR)roamDrop(scene,f);
  const cx=Math.floor(hx/ROAM.CELL),cy=Math.floor(hy/ROAM.CELL),R=Math.ceil(ROAM.NEAR/ROAM.CELL);
  for(let a=-R;a<=R;a++)for(let b=-R;b<=R;b++){
    if(scene.foes.length>=ROAM.MOST)return;
    const x0=cx+a,y0=cy+b,key=x0+','+y0;if(scene.foes.some(f=>f.key===key)||now<(scene.roamRest.get(key)||0))continue;
    const roll=n=>roamRoll(scene.roamSeed,x0,y0,n);if(roll(0)>ROAM.SHARE)continue;
    const x=(x0+.15+.7*roll(1))*ROAM.CELL,y=(y0+.15+.7*roll(2))*ROAM.CELL,d=Math.hypot(x-hx,y-hy);
    if(d>ROAM.NEAR||d<380||view.contains(x,y)||scene.walk.blocked(x,y)||scene.inTownAt(x,y)||scene.wn.some(n=>Math.hypot(n.x-x,n.y-y)<330)||(scene.practice||[]).some(o=>Math.hypot(o.x-x,o.y-y)<150))continue;
    const h=roamHabitat(x,y);if(!h)continue;
    const own=scene.foes.some(f=>f.scene)?[]:(game.scenes||[]).filter(s=>s.where.includes(h.id));
    if(own.length&&roll(4)<ROAM.SCENES){
      const def=own[Math.floor(roll(5)*own.length)],f={key,id:'wf-'+key,kind:'foe',h,scene:def,size:def.ways?1:def.foes,name:def.foe,x,y,sp:{x,y},label:''};scene.foes.push(f);roamDraw(scene,f);continue;}
    const n=Math.floor(roll(3)*h.foes.length),name=h.foes[n],f={size:(h.packs||[])[n]||1,key,id:'wf-'+key,kind:'foe',h,n,name,x,y,hx:x,hy:y,tx:x,ty:y,next:0,sp:{x,y},label:''};
    scene.foes.push(f);roamDraw(scene,f);
  }
}
/** The pictures a fight here opens with, fetched as soon as a foe is in sight, so stepping into the fight does not wait for them. */
function roamStage(scene,h){
  const seen=scene.staged||(scene.staged=new Set());if(!h.area||seen.has(h.area))return;seen.add(h.area);
  const was=[game.area,game.wild];game.area=h.area;game.wild=game.wild||{on:true};let all=[]; // the names depend on where the fight is
  try{all=[...stageArt(h.area),backdropName(),...routeTileNames()];}finally{[game.area,game.wild]=was;}
  artLoad(scene,[...all,'ui-telegraph-ring','ui-damage-digits','ui-flow-pips']);
}
function roamDraw(scene,f){
  roamStage(scene,f.h);
  if(f.scene?.ways||f.scene?.sides){roamDuellists(scene,f);return;}
  const kind=enemyKind(f.name),an=enemyArtName(f.name,kind),make=()=>{
    if(!scene.foes.includes(f))return;
    const sp=enemyImg(scene,f.sp.x,f.sp.y,kind,56,f.name).setDepth(8).setAlpha(0);scene.walk.place(sp);f.sp=sp;f.hx=sp.x;f.hy=sp.y;scene.tweens.add({targets:sp,alpha:1,duration:400});
    f.shadow=scene.add.ellipse(sp.x,sp.y+27,40,11,0x000000,.32).setDepth(7);
    f.mates=[];for(let i=1;i<(f.size||1);i++){const who=f.scene?f.scene.names?.[i-1]||f.name:i===f.size-1&&f.h.with?.[f.name]||f.name,m=enemyImg(scene,sp.x-(i%2?46:34)*(f.scene?-1:1),sp.y+(i%2?-34:36),enemyKind(who),50,who).setFlipX(!!f.scene).setDepth(7.9).setAlpha(0);scene.tweens.add({targets:m,alpha:1,duration:400});f.mates.push({m,i,sh:scene.add.ellipse(m.x,m.y+24,34,9,0x000000,.28).setDepth(7)});}
    if(f.scene){sp.setFlipX(true);f.said=scene.add.text(sp.x,sp.y-54,'…',{fontFamily:UFONT,fontSize:'24px',fontStyle:'bold',color:'#ffe0a0',stroke:'#1a1410',strokeThickness:5}).setOrigin(.5).setDepth(12);
      if(f.scene.art)artLoad(scene,[f.scene.art],()=>{if(scene.foes.includes(f))f.prop=artStand(scene,sp.x-74,sp.y+22,f.scene.art,/^landmark/.test(f.scene.art)?120:74)?.setDepth(7.5);});}};
  if(an)artLoad(scene,[an,...(f.scene?.names||(f.size>1&&f.h.with?.[f.name]?[f.h.with[f.name]]:[])).map(n=>enemyArtName(n,enemyKind(n))).filter(Boolean)].flatMap(n=>[n,n+'-anim4']),make);else make();
}
/** Martial artists on the road wear a hero's looks: one waiting for you, or two already at it, trading blows until you step in.
 *  A brawl is the same with beasts and bandits. */
function roamDuellists(scene,f){
  const s=f.scene,brawl=!s.ways,two=brawl||s.ways.length>1,all=brawl?s.names:s.ways.map(type=>({type,home:s.home}));
  artLoad(scene,brawl?all.map(n=>enemyArtName(n,enemyKind(n))).filter(Boolean).flatMap(n=>[n,n+'-anim4']):all.flatMap(duellistArt),()=>{
    if(!scene.foes.includes(f))return;
    const made=all.map((d,i)=>{const sp=brawl?enemyImg(scene,f.x+(i?36:-36),f.y,enemyKind(d),58,d):echoArt(scene,f.x+(two?(i?36:-36):0),f.y,64,d)||heroImg(scene,f.x,f.y,64,d.type,d.home);return sp.setDepth(8).setAlpha(0);});
    const sp=made[0];scene.walk.place(sp);f.sp=sp;f.hx=sp.x;f.hy=sp.y;scene.tweens.add({targets:made,alpha:1,duration:400});sp.setFlipX(!two);
    f.shadow=scene.add.ellipse(sp.x,sp.y+30,40,11,0x000000,.32).setDepth(7);
    f.said=scene.add.text(sp.x+(two?36:0),sp.y-(two?54:66),two?'!':'…',{fontFamily:UFONT,fontSize:'24px',fontStyle:'bold',color:'#ffe0a0',stroke:'#1a1410',strokeThickness:5}).setOrigin(.5).setDepth(12);
    if(!two)return;
    const b=made[1].setPosition(sp.x+72,sp.y).setFlipX(true);f.mates=[];f.rival={b,sh:scene.add.ellipse(b.x,b.y+30,40,11,0x000000,.32).setDepth(7),x:sp.x,at:0,turn:0};
  });
}
/** Their fight, seen from the road: one steps in and strikes, the other gives ground, then the other way about. */
function roamSpar(scene,f,time){
  const r=f.rival,a=f.sp,b=r.b;if(time>r.at){r.at=time+1150;r.turn=1-r.turn;r.from=time;r.rang=false;}
  const t=(time-r.from)/1150,who=r.turn?a:b,other=r.turn?b:a,dir=r.turn?1:-1,step=t<.25?t/.25:t<.5?1:Math.max(0,1-(t-.5)/.35);
  who.x=(r.turn?r.x:r.x+72)+dir*18*step;other.x=(r.turn?r.x+72:r.x)+dir*8*(t>.25&&t<.7?1:0);
  if(who.pose){who.pose(t<.25?1:t<.55?2:0);other.pose(t>.28&&t<.5?3:0);}
  if(t>.27&&!r.rang){r.rang=true;if(scene.cameras.main.worldView.contains(a.x,a.y))artPuff(scene,'fx-hit-sparks',r.x+36,a.y-8,46,30,40,{add:true});}
}
function roamDrop(scene,f){if(f.rival){f.rival.b.destroy();f.rival.sh.destroy();}scene.foes=scene.foes.filter(x=>x!==f);if(f.sp.destroy)f.sp.destroy();for(const o of [f.shadow,f.mark,f.said,f.prop,...(f.mates||[]).flatMap(x=>[x.m,x.sh])])o&&o.destroy();}
/** Moves everything near the hero. Returns a foe close enough to fight, for the prompt, or null. */
function roamTick(scene,time,dt,mounted){
  if(!scene.foes)return null;
  const busy=!!scene.race||scene._practice||scene.leaving,calm=busy||mounted||time<scene.graceTill||scene.inTownAt(scene.hero.x,scene.hero.y);
  if(time>scene.roamAt){scene.roamAt=time+500;if(!busy)roamSpawn(scene);}
  let near=null,nd=92;
  for(const f of scene.foes){
    const m=f.sp;if(!m.destroy)continue;
    if(f.scene){const d=Math.hypot(scene.hero.x-m.x+30,scene.hero.y-m.y);f.x=m.x;f.y=m.y;if(f.rival)roamSpar(scene,f,time);else if(m.pose)m.pose(0);if(d<nd+(f.rival?50:20)&&!busy){nd=d;near=f;}continue;}
    const dx=scene.hero.x-m.x,dy=scene.hero.y-m.y,d=Math.hypot(dx,dy),keen=roamLevel(f.h)>=game.player.level-6;
    if(!f.chase&&!calm&&keen&&d<ROAM.SEE&&time>(f.tired||0)){f.chase=time+ROAM.PATIENCE;f.mark=scene.add.text(m.x,m.y-52,'!',{fontFamily:UFONT,fontSize:'24px',fontStyle:'bold',color:'#ff8a6a',stroke:'#1a1410',strokeThickness:5}).setOrigin(.5).setDepth(12);scene.time.delayedCall(700,()=>{f.mark&&f.mark.destroy();f.mark=null;});f.go=time+450;}
    if(f.chase&&(calm||time>f.chase||d>430)){f.chase=0;f.tired=time+6000;}
    let vx=0,vy=0,sp=0;
    if(f.chase){if(time>f.go){vx=dx;vy=dy;sp=ROAM.CHASE;}else m.setFlipX(dx<0);}
    else{if(time>f.next){f.next=time+2600+Math.random()*3200;f.tx=f.hx+Phaser.Math.Between(-130,130);f.ty=f.hy+Phaser.Math.Between(-95,95);}vx=f.tx-m.x;vy=f.ty-m.y;sp=34;}
    const L=Math.hypot(vx,vy);if(L>4&&sp){const k=Math.min(1,sp*dt/1000/L);scene.walk.move(m,vx*k,vy*k);m.setFlipX(vx<0);}
    if(m.pose)m.pose(sp>50?Math.floor(time/130)%2:Math.floor(time/520+f.n)%2);
    for(const {m:a,i,sh} of f.mates||[]){const side=m.flipX?1:-1,gx=m.x+side*(i%2?46:34)-a.x,gy=m.y+(i%2?-34:36)-a.y,g=Math.hypot(gx,gy),k=g>5?Math.min(1,Math.max(40,g*2.6)*dt/1000/g):0;a.x+=gx*k;a.y+=gy*k;a.setFlipX(m.flipX);sh.setPosition(a.x,a.y+24);if(a.pose)a.pose(g>12?Math.floor(time/130+i)%2:Math.floor(time/520+i)%2);} // the pack keeps up with its leader
    f.shadow.setPosition(m.x,m.y+27);f.mark&&f.mark.setPosition(m.x,m.y-52);f.x=m.x;f.y=m.y;
    if(f.chase&&d<46&&scene.walk.clear(m,scene.hero)){roamFight(scene,f);return null;}
    if(d<nd&&!busy){nd=d;near=f;}
  }
  if(near)near.label=near.scene?near.scene.title:'Fight: '+(near.size>1?near.size+' × ':'')+near.name+' · Lv '+roamLevel(near.h);
  return near;
}
/** Into the fight. The map sleeps meanwhile and wakes exactly as it was left. */
async function wildFight(scene,value,line){
  if(scene.leaving||scene._practice||scene._gp)return;
  if(game.mode!=='TOWN'){flash('Finish your expedition first.');return;}
  scene.leaving=true;scene.open=true;scene.target=null;scene.registry.set('hint','');FX.sfx('hurt');scene.cameras.main.flash(160,255,240,220);
  try{game=await api('/api/command',{version:game.version,action:'wild',value});}
  catch(e){flash(e.message);FX.sfx('deny');scene.leaving=false;scene.open=false;if(e.status===409)game=await api('/api/game');scene.graceTill=scene.time.now+ROAM.GRACE;return;}
  if(!scene.sys.isActive())return;
  if(line)flash(line);
  scene.sleptAt=CW+'x'+H;scene.registry.set('prevRoom',undefined);
  scene.scene.get('route').events.once('create',()=>scene.scene.sleep()); // the map stays in view until the fight is ready to be seen
  scene.scene.launch('route');
}
/** A scene asks first: read it, then step in or walk on. */
function roamScene(scene,f){
  const s=f.scene;scene.openNow();
  const lv=' · Lv '+roamLevel(f.h),duel=s.ways&&game.player.level>=4?'<p class="hint">A duellist: strikes bounce off a raised guard. A charged strike or a technique breaks it.</p>':'';
  $('panel').innerHTML='<h2>'+esc(s.title)+'</h2><p>'+esc(s.text)+'</p>'+duel+(s.sides?s.sides.map((x,i)=>'<button id="rs-go'+i+'">'+esc(x)+lv+'</button>').join(''):'<button id="rs-go">'+esc(s.go)+lv+(s.foes>1?', '+s.foes+' foes':'')+'</button>')+'<button id="rs-no">'+(s.sides?'Leave them to it':'Walk on')+'</button>';
  $('rs-no').onclick=()=>scene.game.events.emit('uiClose');
  const step=side=>{$('panel').innerHTML='';scene.roamRest.set(f.key,Date.now()+ROAM.REST);scene.fought=f;wildFight(scene,'scene:'+s.id+':'+f.h.id+side);};
  if(s.sides)s.sides.forEach((x,i)=>{$('rs-go'+i).onclick=()=>step(':'+i);});else $('rs-go').onclick=()=>step('');
}
function roamFight(scene,f){
  if(f.scene){roamScene(scene,f);return;}
  scene.roamRest.set(f.key,Date.now()+ROAM.REST);scene.fought=f;return wildFight(scene,'foe:'+f.h.id+':'+f.n);
}
/** Back from a fight met on the map: wakes the sleeping map, if it is there and still the right shape. True when it did. */
function wakeMap(scene){
  const map=scene.scene.get('map');if(!map||scene===map||!map.sys.isSleeping())return false;
  const at={k:'map',x:map.hero.x,y:map.hero.y};
  if(map.sleptAt!==CW+'x'+H||game.mode!=='TOWN'){map.registry.set('resume',at);return false;}
  scene.scene.stop();scene.scene.wake('map');
  map.time.delayedCall(30,()=>{ // the fight scene clears the shared hints and flags as it closes: set the map's own again
    map.leaving=false;map.open=false;map.near=undefined;map.offer=false;map.registry.set('menuOK',true);map.registry.set('noNav',false);map.registry.set('closable',false);
    map.graceTill=map.time.now+ROAM.GRACE;for(const f of map.foes)f.chase=0;if(map.fought){roamDrop(map,map.fought);map.fought=null;}
    refreshPractice(map);map.input.keyboard.resetKeys();map.refreshHint&&map.refreshHint();map.refreshHud&&map.refreshHud();
    const last=(game.log||[]).slice(-1)[0];if(last)flash(last);
  });
  return true;
}
