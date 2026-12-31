// Technique animations for real-time fights. Each technique has a kind (slash, bash, fire, ice, sky, pillar, blades,
// heal, guard, focus, stealth, poison) and a role (opener, finisher, defence, recovery, ultimate) from the server.
// If painted effect art named fx-move-<kind> exists (Part 10) it is played; otherwise a drawn stand-in runs, so the
// fight already feels right and the art can drop in later. Part of the 2D client: plain scripts sharing globals.
const MOVE_COL={slash:0xffe6a0,bash:0xffc060,fire:0xff7a3a,ice:0x9ad8ff,sky:0xff9a4a,pillar:0xfff0b0,blades:0xcfe8ff,heal:0x8affb0,guard:0x9ad7ff,focus:0xb89aff,stealth:0xaaaacc,poison:0x8adf4a};
/** Brief freeze-frame on a heavy hit: slows the whole scene for a moment. */
function hitStop(s,ms,to=.05){ // one at a time: a second hit inside a freeze never makes it longer or leaves the scene slow
  if(!s.time||s.__stop)return;s.__stop=true;s.time.timeScale=s.tweens.timeScale=to;
  setTimeout(()=>{s.__stop=false;if(s.sys&&s.time&&s.tweens)s.time.timeScale=s.tweens.timeScale=1;},ms);}
// The painted ultimates are filed under Cindergard's names; the Nine Peaks names for the same moves share them.
const PEAKS_ULTS={'heaven-splitting-sword':'heaven-sword','heavenly-tribulation':'tribulation','hundred-fist-storm':'hundred-fists','hundred-shadows':'hundred-shadows'};
const PEAKS_EFFECTS=["fx-sword-intent", "fx-flying-sword", "fx-sword-ring", "fx-golden-bell", "fx-shockwave-ring", "fx-talisman", "fx-binding-field", "fx-five-element-array", "fx-lightning-strike", "fx-vanish-smoke", "fx-needle-fan", "fx-shadow-double"];
function ultSlug(name){const s=(name||'').toLowerCase().replace(/['’]/g,'').replace(/[^a-z]+/g,'-').replace(/^-|-$/g,'');return PEAKS_ULTS[s]||s;}
function moveFx(s,hero,foe,kind,role,name){
  if(!s||!hero||!foe)return;
  const col=MOVE_COL[kind]||0xffe6a0,ult=role==='ultimate',fin=role==='finisher'||ult,K=ult?2:fin?1.4:1;
  const slug=ultSlug(name);
  const wild=wildsMove(name)?.[1];
  const art=wild|| (ult&&ART_FILES['fx-ult-'+slug]?'fx-ult-'+slug:fin&&kind==='slash'&&ART_FILES['fx-move-slash-heavy']?'fx-move-slash-heavy':'fx-move-'+kind);
  const selfKind=wild?['fx-healing-totem','fx-pack-howl'].includes(wild):kind==='heal'||kind==='guard'||kind==='focus'||kind==='stealth';
  const gfx=()=>s.add.graphics().setDepth(45);
  const fade=(o,ms,extra={})=>s.tweens.add({targets:o,alpha:0,duration:ms,onComplete:()=>o.destroy(),...extra});
  const hit=(x,y)=>{FX.burst(s,x,y,col,Math.round(9*K),220*K);if(fin){s.cameras.main.shake(ult?260:140,ult?.006:.0035);hitStop(s,ult?90:50);}};
  const dir=foe.x>=hero.x?1:-1;
  const ready=n=>typeof artReady==='function'&&ART_FILES[n]&&artReady(s,n);
  if(ready(art)){
    const tx=selfKind?hero.x:foe.x,ty=(selfKind?hero.y:foe.y)-20,H=ult?230:140*K,impact=()=>{artPuff(s,art,tx,ty,H,46,ult?70:55,{add:!wild,flip:dir<0&&!selfKind});hit(tx,ty);};
    const proj=art+'-projectile';
    if((kind==='fire'||kind==='ice')&&!fin&&ready(proj)){ // a flying bolt first, then the burst
      const f=ART_FILES[proj],b=s.add.image(hero.x+dir*30,hero.y-34,artKey(proj),0).setScale(70/f.fh).setDepth(45).setBlendMode(Phaser.BlendModes.ADD).setFlipX(dir<0);let i=0;
      const ev=s.time.addEvent({delay:70,loop:true,callback:()=>{i=(i+1)%f.frames;b.active&&b.setFrame(i);}});
      s.tweens.add({targets:b,x:foe.x,y:foe.y-30,duration:240,ease:'Quad.easeIn',onComplete:()=>{ev.remove();b.destroy();impact();}});
    }else impact();
  }
  else if(kind==='slash'||kind==='bash'){
    // a crescent across the foe, thicker for a finisher
    const g=gfx(),cx=foe.x,cy=foe.y-30,r=46*K;g.lineStyle(7*K,col,1).beginPath().arc(cx,cy,r,dir>0?-1.9:-1.24,dir>0?-0.3:-2.84,false).strokePath();
    g.lineStyle(3*K,0xffffff,1).beginPath().arc(cx,cy,r-6,dir>0?-1.8:-1.34,dir>0?-0.5:-2.64,false).strokePath();
    g.setAngle(dir*-14);s.tweens.add({targets:g,angle:dir*12,duration:140});fade(g,260);hit(cx,cy);
    if(kind==='bash'){const ring=s.add.circle(cx,cy,10,col,0).setStrokeStyle(4,col).setDepth(45);s.tweens.add({targets:ring,scale:4.5,alpha:0,duration:300,onComplete:()=>ring.destroy()});}
  }else if(kind==='fire'||kind==='ice'||kind==='poison'){
    // a bolt that flies from the hero to the foe with a trail
    const o=s.add.circle(hero.x,hero.y-30,9*K,col,1).setDepth(45).setBlendMode('ADD'),trail=[];
    const tw=s.tweens.add({targets:o,x:foe.x,y:foe.y-30,duration:220,ease:'Quad.easeIn',onUpdate:()=>{const t=s.add.circle(o.x,o.y,6*K,col,.6).setDepth(44).setBlendMode('ADD');s.tweens.add({targets:t,alpha:0,scale:.3,duration:260,onComplete:()=>t.destroy()});},
      onComplete:()=>{o.destroy();hit(foe.x,foe.y-30);const b=s.add.circle(foe.x,foe.y-30,14,col,.8).setDepth(45).setBlendMode('ADD');s.tweens.add({targets:b,scale:3.4*K,alpha:0,duration:320,onComplete:()=>b.destroy()});}});
  }else if(kind==='sky'){
    const mark=s.add.ellipse(foe.x,foe.y+22,90*K,30*K,col,.35).setDepth(38).setStrokeStyle(2,col);
    const m=s.add.circle(foe.x-60,foe.y-300,16*K,col,1).setDepth(46).setBlendMode('ADD');
    s.tweens.add({targets:m,x:foe.x,y:foe.y-10,duration:380,ease:'Quad.easeIn',onComplete:()=>{m.destroy();mark.destroy();hit(foe.x,foe.y);const b=s.add.circle(foe.x,foe.y,20,col,.9).setDepth(45).setBlendMode('ADD');s.tweens.add({targets:b,scale:5*K,alpha:0,duration:420,onComplete:()=>b.destroy()});}});
  }else if(kind==='pillar'){
    const p=s.add.rectangle(foe.x,foe.y-160,34*K,320,col,.0).setDepth(45).setBlendMode('ADD');
    s.tweens.add({targets:p,alpha:.9,scaleX:1.6,duration:150,yoyo:true,hold:120,onComplete:()=>p.destroy()});hit(foe.x,foe.y-30);
  }else if(kind==='blades'){
    const n=ult?18:8;for(let i=0;i<n;i++){const bx=foe.x+Phaser.Math.Between(-90,90),b=s.add.rectangle(bx,foe.y-260,4,34,col,1).setDepth(45).setBlendMode('ADD').setAngle(Phaser.Math.Between(-12,12));
      s.tweens.add({targets:b,y:foe.y-20+Phaser.Math.Between(-20,20),delay:i*(ult?40:60),duration:200,ease:'Quad.easeIn',onComplete:()=>{b.destroy();FX.burst(s,b.x,b.y,col,5,120);}});}
    s.time.delayedCall(ult?600:350,()=>hit(foe.x,foe.y-20));
  }else{ // heal, guard, focus, stealth: a ring around the hero
    const ring=s.add.circle(hero.x,hero.y-20,20,col,0).setStrokeStyle(5,col).setDepth(45);
    s.tweens.add({targets:ring,scale:kind==='guard'?4:3,alpha:0,duration:480,onComplete:()=>ring.destroy()});
    FX.burst(s,hero.x,hero.y-20,col,12,160);
  }
  if(hero.play)hero.play(ult?'ult':fin?'heavy':(selfKind||kind==='fire'||kind==='ice'||kind==='sky'||kind==='pillar'||kind==='poison')?'cast':'attack');
  if(ult){s.cameras.main.flash(220,70,58,40);if(FX.banner)FX.banner(name,'Ultimate');}
}

/** Names of the painted effect art a fight may need (loaded with the scene, so the first technique already looks right). */
function classFinisher(){
  const type=game.player?.type;
  const names=game.kingdom==='ninepeaks'
    ?{WARRIOR:'swordsman',CLERIC:'monk',MAGE:'taoist',ROGUE:'assassin'}
    :{WARRIOR:'warrior',MAGE:'mage',CLERIC:'cleric',ROGUE:'rogue'};
  return 'fx-finisher-'+names[type];
}
function fxNames(){
  const out=["fx-levelup", "fx-qi-palm", "fx-needles", "fx-heart-demon",'fx-hit-sparks','fx-hit-crit','fx-shield-break','fx-charge-ring','ui-flow-pips'];
  out.push(...["fx-tell-quick", "fx-tell-heavy", "fx-tell-charge", "fx-ground-warning", "fx-parry", "fx-break", "ui-bar-break"]);
  if(game.player?.type)out.push(classFinisher());
  if(game.kingdom==='cindergard')out.push(...["fx-oath-seal", "fx-kindle-embers", "fx-pale-shatter", "fx-sanctity-fill", "fx-pyre-mark"]);
  if(game.kingdom==='ninepeaks')out.push(...PEAKS_EFFECTS);
  for(const a of (game.abilities||[])){const wild=wildsMove(a.name)?.[1];if(wild)out.push(wild);
    const k=a.kind||'slash';out.push('fx-move-'+k);
    if(a.role==='finisher'||a.role==='ultimate'){if(k==='slash')out.push('fx-move-slash-heavy');}
    if(a.role==='opener'&&(k==='fire'||k==='ice'))out.push('fx-move-'+k+'-projectile');
    if(a.role==='ultimate')out.push('fx-ult-'+ultSlug(a.name));}
  return out;
}
