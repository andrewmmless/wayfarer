/** Flow on screen, for solo and co-op fights: each strike sends a spark from the foe into a gem under your hero, one note
 *  higher per gem. A full row rings and lights you up. Spending it throws the gems at the foe. Rules: RealTime.flow. */
const FLOW_NOTES=[392,494,587]; // three steps of one chord, so filling the row sounds like something being built
class FlowLook{
  constructor(scene){this.s=scene;this.gems=[];this.shown=null;this.fullAt=0;
    this.glow=scene.add.ellipse(0,0,120,34,0xffd24a,.32).setDepth(4).setBlendMode(Phaser.BlendModes.ADD).setVisible(false);
    this.word=scene.add.text(0,0,'FLOW',{fontFamily:'Georgia',fontSize:'11px',fontStyle:'bold',color:'#ffe9b0',stroke:'#000',strokeThickness:4}).setOrigin(.5,0).setDepth(43);}
  /** The strip holds two jade rings that do not sit on its even halves, so each is cut out by hand. */
  jade(){const t=this.s.textures.get(artKey('ui-flow-pips'));if(!t.has('dim')){t.add('dim',0,0,46,82,56);t.add('lit',0,112,46,83,56);}return t.key;}
  gem(i,on){
    let g=this.gems[i];const art=artReady(this.s,'ui-flow-pips');
    if(!g||g.painted!==art){g&&g.destroy();g=art?this.s.add.image(0,0,this.jade(),'dim'):this.s.add.text(0,0,'◇',{fontSize:'18px',color:'#ffd24a',stroke:'#000',strokeThickness:4}).setOrigin(.5);g.painted=art;g.setDepth(43);g.on1=null;this.gems[i]=g;}
    if(g.on1!==on){g.on1=on;if(art){g.setFrame(on?'lit':'dim').setDisplaySize(22,15);on?g.clearTint().setAlpha(1):g.setTint(0x55665a).setAlpha(.7);}else g.setText(on?'◆':'◇');g.base=g.scaleX;g.baseY=g.scaleY;}
    return g;
  }
  bump(g,by){this.s.tweens.killTweensOf(g);g.setScale(g.base*by,g.baseY*by);this.s.tweens.add({targets:g,scaleX:g.base,scaleY:g.baseY,duration:220,ease:'Back.easeOut'});}
  spark(from,to,ms,done){
    const o=this.s.add.circle(from.x,from.y,6,0xffe08a,1).setStrokeStyle(3,0xffa53a,.7).setDepth(47).setBlendMode(Phaser.BlendModes.ADD);
    this.s.tweens.add({targets:o,x:to.x,duration:ms,ease:'Sine.easeIn'});
    this.s.tweens.add({targets:o,y:to.y,scale:.6,duration:ms,ease:'Back.easeIn',onComplete:()=>{o.destroy();done&&done();}});
  }
  /** Every frame: hero and foe are where they stand now, y0 is how far under the hero the row sits. say(text) shows a word over the hero. */
  update(hero,foe,flow,max,y0,say){
    const now=performance.now(),was=this.shown??flow,full=flow>=max;this.shown=flow;
    for(let i=0;i<max;i++){const g=this.gem(i,i<flow);g.setVisible(true).setPosition(hero.x+(i-(max-1)/2)*24,hero.y+y0);}
    for(let i=was;i<flow;i++){const g=this.gems[i];this.spark({x:foe.x,y:foe.y-20},g,190+(i-was)*60,()=>{if(g.active&&g.on1)this.bump(g,1.7);});FX.tone(FLOW_NOTES[Math.min(i,2)],.28,'triangle',.07,{delay:.17+(i-was)*.07});}
    if(flow<was){for(let i=flow;i<was;i++)if(this.gems[i])this.spark(this.gems[i],{x:foe.x,y:foe.y-20},150+(i-flow)*50);FX.tone(330,.22,'sine',.07,{slide:420});}
    if(full&&was<max){this.fullAt=now;FX.tone(784,.5,'triangle',.08,{delay:.28});FX.tone(1175,.6,'sine',.04,{delay:.32});
      const r=this.s.add.circle(hero.x,hero.y+y0,14).setStrokeStyle(4,0xffd24a,1).setDepth(44);this.s.tweens.add({targets:r,scale:4,alpha:0,duration:420,delay:180,onComplete:()=>r.destroy()});
      if(!learn.knows('full'))learn.did('full');if(learn.knows('spend')&&!this.said){this.said=true;say('FULL FLOW');}}
    this.glow.setVisible(full).setPosition(hero.x,hero.y+y0-4);if(full&&!FX.still)this.glow.setScale(1+.08*Math.sin(now/170)).setAlpha(.75+.25*Math.sin(now/170));
    this.word.setVisible(!learn.knows('spend')).setPosition(hero.x,hero.y+y0+10);
  }
  /** What to do with it, until you have done it a few times. */
  lesson(flow,max,touch,techs,many){
    if(many&&flow>=1&&!learn.count('sweep'))return touch?'Surrounded! CHARGE hits them all':'Surrounded! '+KEYS.name('charge')+' hits them all';
    if(learn.knows('spend')||flow<1)return '';
    if(flow<max)return learn.count('full')?'':'Strikes build Flow ◆';
    return touch?'Flow is full! Tap CHARGE'+(techs?' or a technique':''):'Flow is full! '+KEYS.name('charge')+(techs?' or a technique':'')+' spends it';
  }
  hide(){this.gems.forEach(g=>g.setVisible(false));this.glow.setVisible(false);this.word.setVisible(false);}
  destroy(){this.gems.forEach(g=>g.destroy());this.glow.destroy();this.word.destroy();}
}
/** "Flow ◆◆◇" for the phone deck. */
const flowText=(f,m)=>'Flow '+'◆'.repeat(f)+'◇'.repeat(Math.max(0,m-f));
