// Painted art registry. ART_FILES (art-manifest.js, made by scripts/optimize_art.py) lists every image by name.
// Images load lazily: a scene asks for what it shows, and anything missing falls back to the old tile art.
// Part of the 2D client: plain scripts loaded in order by index.html, sharing globals.

// Opt-in, local-only standing reference; existing gameplay textures are never replaced.
const SABER_REFERENCE_PREVIEW=new URLSearchParams(location.search).get('hero-preview')==='saber';
const SABER_REFERENCE_ART='hero-saber-official-reference';
if(SABER_REFERENCE_PREVIEW)ART_FILES[SABER_REFERENCE_ART]={src:'/play/art/reference/hero-saber-official.png?v=0a843e576e',w:1024,h:1536};
const artKey=n=>'art:'+n;
const artOk=n=>!!(typeof ART_FILES!=='undefined'&&ART_FILES[n]);
const artReady=(scene,n)=>artOk(n)&&scene.textures.exists(artKey(n));
// queue images in a scene's preload()
// animation strips (frames in ART_FILES) load as sprite sheets
function artQueue(scene,n){const f=ART_FILES[n];if(f.frames)scene.load.spritesheet(artKey(n),f.src,{frameWidth:f.fw,frameHeight:f.fh});else if(/^life-/.test(n))scene.load.spritesheet(artKey(n),f.src,{frameWidth:Math.floor(f.w/4),frameHeight:f.h});else scene.load.image(artKey(n),f.src);}
// a looping 4-frame life strip (animals, townsfolk at work). h: height on screen, feet on y.
function lifeStrip(scene,x,y,n,h,ms=240,flip=false){if(!artReady(scene,n))return null;const f=ART_FILES[n],fw=Math.floor(f.w/4),s=h/f.h;const sp=scene.add.sprite(x,y,artKey(n),0).setOrigin(.5,1).setScale(s).setFlipX(flip);let i=0;const t=scene.time.addEvent({delay:ms,loop:true,callback:()=>{if(!sp.active){t.remove();return;}i=(i+1)%4;sp.setFrame(i);}});return sp;}
function artNeed(scene,names){for(const n of [].concat(names))if(n&&artOk(n)&&!scene.textures.exists(artKey(n)))artQueue(scene,n);}
// Pictures the player can't see yet. Call at the start of create(): each gets a see-through stand-in of its real size, so the scene can
// place it at once; the picture takes over its stand-in as soon as it arrives. Never for strips or sheets cut from the picture itself.
const ART_SOON=new Set();let artSoonRun=0;
function artSoon(scene,names){
  const want=[...new Set(names)].filter(n=>n&&artOk(n)&&!ART_FILES[n].frames&&!scene.textures.exists(artKey(n)));if(!want.length)return;
  for(const n of want){const f=ART_FILES[n];ART_SOON.add(n);scene.textures.createCanvas(artKey(n),1,1).get().setTrim(f.w,f.h,0,0,1,1);}
  const tag='soon'+(++artSoonRun)+':'; // its own name each time: a picture still on its way when you left would otherwise block the next request
  const arrive=key=>{
    const n=String(key).startsWith(tag)?key.slice(tag.length):'';if(!ART_SOON.has(n)||!want.includes(n))return;
    const t=scene.textures.get(artKey(n)),src=scene.textures.get(key).source[0],old=t.source[0];ART_SOON.delete(n);
    t.source[0]=src;
    for(const f of Object.values(t.frames)){f.source=src;if(f.name==='__BASE'){f.data.trim=false;f.setSize(src.width,src.height,0,0);}else f.setSize(f.cutWidth,f.cutHeight,f.cutX,f.cutY);}
    old.destroy();
    const v=scene.cameras.main.worldView,seen=scene.children.list.filter(o=>o.texture===t&&o.visible&&o.alpha===1&&Phaser.Geom.Intersects.RectangleToRectangle(v,o.getBounds()));
    if(seen.length){seen.forEach(o=>o.setAlpha(0));scene.tweens.add({targets:seen,alpha:1,duration:220});}
    scene.load.emit('filecomplete',artKey(n)); // anyone waiting for this picture by name
  };
  scene.load.on('filecomplete',arrive);
  scene.events.once('preupdate',()=>{for(const n of want)scene.load.image(tag+n,ART_FILES[n].src);scene.load.start();});
  // left before they all came: drop the stand-ins, so the next scene fetches the real pictures
  scene.events.once('shutdown',()=>{scene.load.off('filecomplete',arrive);for(const n of want)if(ART_SOON.delete(n))scene.textures.remove(artKey(n));});
}
// load images after create(); calls done() once they are all there
function artLoad(scene,names,done){
  const want=[...new Set([].concat(names))].filter(n=>n&&artOk(n));
  const left=()=>want.filter(n=>ART_SOON.has(n)||!scene.textures.exists(artKey(n)));
  if(!left().length){done&&done();return;}
  const check=()=>{if(!left().length){scene.load.off('filecomplete',check);done&&scene.sys&&scene.sys.isActive()&&done();}};
  const go=()=>{scene.load.on('filecomplete',check);for(const n of left())if(!ART_SOON.has(n))artQueue(scene,n);scene.load.start();check();};
  // called while the scene is still being built, its loader is closing its first round and would fetch some of these twice
  if(scene.sys.settings.status<Phaser.Scenes.RUNNING)scene.events.once('preupdate',go);else go();
}
// your dog or cat: it trots a few steps behind the hero and waits when you stop. feet: from the hero's centre to the ground.
function petFollower(scene,hero,feet=24){
  let sp=null,shade=null,kind='',t=0,face=1;
  const drop=()=>{sp?.destroy();shade?.destroy();sp=shade=null;kind='';};
  const step=(time,dt)=>{
    const beast=game?.companion?.beast,pet=game?.pet?.active;
    const age=beast?['pup','young','grown','elder'].indexOf(game.companion.age):-1;
    const stage=age<0?3:age+1;
    const want=beast?'companion-'+beast+'-'+stage:pet?'pet-'+pet:'';
    if(want!==kind){
      drop();kind=want;t=0;
      if(want)artLoad(scene,[want],()=>{
      if(kind!==want||sp||!hero.active)return;
      const grown=[.7,.85,1,1.15][stage-1];
      const h=beast?{wolf:48,hawk:38,bear:66}[beast]*grown:pet==='dog'?34:28;
      const scale=h/(ART_FILES[want].ch||ART_FILES[want].h);
      shade=scene.add.ellipse(hero.x-30,hero.y+feet,h*.8,7,0x000000,.3).setDepth(9);
      sp=scene.add.image(hero.x-30,hero.y+feet,artKey(want),0).setOrigin(.5,1).setScale(scale).setDepth(9.8);
      });
    }
    if(!sp||!hero.active)return;
    const gx=hero.x-face*30,gy=hero.y+feet-2,dx=gx-shade.x,dy=gy-shade.y,d=Math.hypot(dx,dy);
    if(d>420){shade.setPosition(gx,gy);}                       // fast travel: come along at once
    else if(d>6){const v=Math.min(d,Math.max(.09,d*.004)*dt);shade.x+=dx/d*v;shade.y+=dy/d*v;t+=dt;
      if(Math.abs(dx)>4)sp.setFlipX(dx<0);}
    else t=0;
    if(beast)sp.setFrame(t?(d>95?2:0)+Math.floor(t/130)%2:0);
    const moved=hero.x-(step.lastX??hero.x);if(Math.abs(moved)>.3)face=Math.sign(moved);step.lastX=hero.x;
    sp.setPosition(shade.x,shade.y-(t?Math.abs(Math.sin(t/90))*5:0)).setDepth(shade.y>hero.y+feet?10.2:9.8).setVisible(hero.visible);shade.setVisible(hero.visible);
  };
  scene.events.on('update',step);
  scene.events.once('shutdown',()=>{scene.events.off('update',step);drop();});
}
// size an art image to a display height, keeping its shape
function artFit(img,n,h,maxW){const f=ART_FILES[n];let w=h*f.w/f.h;if(maxW&&w>maxW){h=h*maxW/w;w=maxW;}img.setDisplaySize(w,h);return img;}

// ----- scene backdrops -----
const ROUTE_BG={'The Rope Bridges':'bg-rope-bridges','Venom Marsh':'bg-venom-marsh','Dragon Gate Falls':'bg-dragon-gate-falls','Thousand Sword Forest':'bg-thousand-sword-forest','The Bell Tower Stair':'bg-bell-tower-stair','Crimson Lotus Temple':'bg-crimson-lotus-temple','Cloudsea Ridge':'bg-cloudsea-ridge','The Ruined Immortal Palace':'bg-immortal-palace','Heaven\u2019s Pillar':'bg-heavens-pillar','The Misty Stair':'bg-misty-stair','The Bamboo Sea':'bg-bamboo-sea','Black Wind Pass':'bg-black-wind-pass','Blighted Grove':'bg-blighted-grove','The Drowned Archive':'bg-drowned-archive',"The Wyrm's Hollow":'bg-wyrms-hollow'};
const AREA_BG={WHISPERING_WOODS:'bg-whispering-woods',STONEFANG_CAVES:'bg-stonefang-caves',FORGOTTEN_RUINS:'bg-forgotten-ruins',DRAGONS_SPIRE:'bg-dragons-spire',CLOUDFOOT_VALLEY:'bg-cloud-gate',JADE_RIVER_GORGES:'bg-reedwater',SECT_PEAKS:'bg-bellrest',HEAVENS_RIDGE:'bg-skyrest',MOSSFALL_WOOD:'bg-mossfall-wood',WINDSEA_PLAINS:'bg-windsea-plains',WHITEPINE_TAIGA:'bg-whitepine-taiga',HEARTWOOD:'bg-heartwood'};
/** A road or a fight takes the wide painting of its region where there is one: it rarely has to repeat. */
const wideBackdrop=()=>{const n=backdropName();return ART_FILES[n+'-wide']?n+'-wide':n;};
function backdropName(){
  if(game.yard||game.bells?.on||game.duel?.on)return 'bg-training-yard';
  const e=game.enemy||{},r=game.route||{};
  if(/Heart Demon/i.test(e.name||''))return 'bg-heart-demon';
  if(ROUTE_BG[r.name])return ROUTE_BG[r.name];
  if(/Ashwing|Wyrm/i.test(e.name||''))return 'bg-wyrms-hollow';
  if(game.wild)return game.area==='CLOUDFOOT_VALLEY'?'bg-misty-stair':AREA_BG[game.area]||'bg-whispering-woods';
  if(inPeaks())return game.area==='CLOUDFOOT_VALLEY'&&r.name?'bg-misty-stair':(AREA_BG[game.area]||'bg-cloud-gate');
  return AREA_BG[game.area]||'bg-whispering-woods';
}
// cover a box with a painting; x0..x1 by y0..y1. Returns the image or null.
function artCover(scene,n,x0,y0,x1,y1,opt={}){
  if(!artReady(scene,n))return null;
  const f=ART_FILES[n],bw=x1-x0,bh=y1-y0,s=Math.max(bw/f.w,bh/f.h);
  const im=scene.add.image((x0+x1)/2,opt.anchorBottom?y1:(y0+y1)/2,artKey(n)).setScale(s).setOrigin(.5,opt.anchorBottom?1:.5).setDepth(opt.depth??-6);
  return im;
}

// ----- heroes -----
function heroArtName(type,walk,home){
  const set=kd(home).heroes,t=String(type||game.player?.type||'WARRIOR').toUpperCase(),b=set[t]||set.WARRIOR;
  return 'hero-'+b+(walk?'-walk':'');
}
const heroAnim=(type,home)=>{const b=heroArtName(type,false,home).slice(5);return {walk:'hero-'+b+'-walk4',attack:'hero-'+b+'-attack4',dodge:'hero-'+b+'-dodge4',hurt:'hero-'+b+'-hurt-death4',cast:'hero-'+b+'-cast4',heavy:'hero-'+b+'-heavy4',ult:'hero-'+b+'-ult6'};};
// Never apply the local preview to an explicitly named other player's homeland.
const heroReferenceName=(type,home)=>SABER_REFERENCE_PREVIEW&&!home&&heroArtName(type,false,home)==='hero-saber'?SABER_REFERENCE_ART:null;
/* home: another player's homeland; without it the hero is drawn in yours. */
const heroArtAll=(type,home)=>[heroArtName(type,false,home),heroArtName(type,true,home),...Object.values(heroAnim(type,home)),heroReferenceName(type,home)].filter(Boolean);
/* What a scene needs before it can show the hero: standing, walking, striking, dodging and getting hit. The big cast, heavy and ultimate strips load after the scene starts. */
const heroArtCore=type=>{const A=heroAnim(type);return [heroArtName(type),heroArtName(type,true),A.walk,A.attack,A.dodge,A.hurt,heroReferenceName(type)].filter(Boolean);};
/* Call in preload: these load in the background once the scene is up (effects, big strips), so they never delay the first frame. Code that uses them already checks artReady. */
function artLater(scene,names){const want=[].concat(names).filter(n=>n&&artOk(n));if(!want.length)return;scene.events.once('create',()=>scene.time.delayedCall(50,()=>artLoad(scene,want)));}
// Show one picture (or one frame of a strip) with the feet on the same spot. h: body height on screen; foot: feet below y.
function artPose(img,n,frame,h,foot){
  const f=ART_FILES[n];
  if(f.frames){img.setTexture(artKey(n),frame||0);const s=h/f.ch;img.setScale(s);img.artCx=f.cx;img.setOrigin(img.flipX?1-f.cx:f.cx,1-foot/(f.fh*s));}
  else{img.setTexture(artKey(n));artFit(img,n,h);img.artCx=.5;img.setOrigin(.5,1-foot/img.displayHeight);}
  img.artCur=n;return img;
}
// Painted hero. Standing: the front pose (or a side stance in fights). Moving: the 4-frame walk.
// img.play('attack'|'dodge'|'hurt'|'death') runs a one-shot from the animation strips.
const HERO_PLAY={cast:[[0,80],[1,90],[2,120],[3,100]],heavy:[[0,110],[1,100],[2,140],[3,120]],ult:[[0,110],[1,110],[2,120],[3,130],[4,150],[5,110]],attack:[[0,70],[1,70],[2,110],[3,90]],dodge:[[0,70],[1,80],[2,80],[3,90]],hurt:[[0,110],[1,150]],death:[[0,140],[1,160],[2,220],[3,0]]};
function heroArt(scene,x,y,size,type,feet,home){
  /* feet: 0 puts the feet at y (default: y is half a size above the feet) */
  const reference=heroReferenceName(type,home),preview=reference&&artReady(scene,reference);
  const idle=preview?reference:heroArtName(type,false,home),walk=heroArtName(type,true,home),A=heroAnim(type,home),h=size*1.6,foot=feet===undefined?size/2:feet;
  if(!artReady(scene,idle))return null;
  const img=scene.add.image(x,y,artKey(idle));artPose(img,idle,0,h,foot);
  const has=k=>artReady(scene,A[k]);
  const flip=Phaser.GameObjects.Image.prototype.setFlipX;
  img.setFlipX=function(v){flip.call(this,v);if(this.artCx!==undefined)this.setOrigin(v?1-this.artCx:this.artCx,this.originY);return this;};
  img.artH=h;img.artIdle=idle;img.artWalk=artReady(scene,walk)?walk:null;img.stance='front';
  img.rest=()=>{if(!preview&&img.stance==='side'&&has('walk'))artPose(img,A.walk,1,h,foot);else artPose(img,img.artIdle,0,h,foot);img.setAngle(0);};
  img.play=(k,done)=>{
    const key=k==='death'?'hurt':k,steps=HERO_PLAY[k];if(!has(key)||!steps){done&&done();return;}
    img.playing=k;let i=0;
    const step=()=>{if(!img.active||img.playing!==k)return;const [fr,ms]=steps[i];artPose(img,A[key],fr,h,foot);i++;
      if(i<steps.length)scene.time.delayedCall(ms,step);else if(k==='death'){done&&done();}else scene.time.delayedCall(ms,()=>{if(img.playing===k){img.playing=null;img.rest();}done&&done();});};
    step();
  };
  let lx=x,ly=y,still=0,walking=false,t=0,dust=0;
  const tick=(time,dt)=>{
    if(!img.active){scene.events.off('postupdate',tick);return;}
    const dist=Math.hypot(img.x-lx,img.y-ly),moved=!img.noWalk&&dist>0.01;lx=img.x;ly=img.y;
    if(img.playing)return;
    if(moved){still=0;t+=dt*Phaser.Math.Clamp(dist/Math.max(1,dt)*1000/275,.7,1.9);walking=true; // steps quicken when running
      if(has('walk')){const fr=Math.floor(t/120)%4;if(img.artCur!==A.walk||img.frame.name!==fr)artPose(img,A.walk,fr,h,foot);}
      else{if(img.artWalk&&img.artCur!==img.artWalk)artPose(img,img.artWalk,0,h,foot);img.setAngle(Math.sin(t/70)*3);}
      if(artReady(scene,'fx-dust-step')&&(dust+=dt)>300){dust=0;artPuff(scene,'fx-dust-step',img.x-(img.flipX?-12:12),img.y+foot-6,size*.7,img.depth-.001);}}
    else if(walking&&(still+=dt)>140){walking=false;img.rest();}
  };
  // Scene.update moves the hero after Phaser emits 'update'. Pick the pose
  // from this frame's final position, before the camera renders it.
  scene.events.on('postupdate',tick);
  img.once('destroy',()=>scene.events.off('postupdate',tick));
  return img;
}
// House style is elegant but cozy: effects glow softly instead of flaring (see docs/art-packs/STYLE.md).
const FX_SOFT=.78;
// play an effect strip once at (x, y) and remove it
function artPuff(scene,n,x,y,h,depth,ms=60,opt={}){
  if(!artReady(scene,n))return null;const f=ART_FILES[n],im=scene.add.image(x,y,artKey(n),0).setScale(h/f.fh).setDepth(depth??60);
  if(opt.flip)im.setFlipX(true);if(opt.tint)im.setTint(opt.tint);if(opt.add)im.setBlendMode('ADD');im.setAlpha(opt.alpha||(opt.add?FX_SOFT:1)); // additive art is softened so it glows rather than glares
  let i=0;const next=()=>{if(!im.active)return;i++;if(i>=f.frames){im.destroy();return;}im.setFrame(i);scene.time.delayedCall(ms,next);};scene.time.delayedCall(ms,next);
  return im;
}

// ----- enemies and bosses: by name first, then by kind -----
const ENEMY_ART=[[/^Wooden Post/,'bldg-training-post'],[/^Sparring Partner/,'enemy-rogue-disciple'],
  // Wilds areas, before broader matches like Boar and Wolf.
  [/Old Mossback/i,'boss-old-mossback'],
  [/Thunder Elk/i,'boss-thunder-elk'],
  [/White Lynx/i,'boss-white-lynx'],
  [/Rootwyrm/i,'boss-rootwyrm'],
  [/Blighted Boar/i,'enemy-blighted-boar'],
  [/Thorn Sprite/i,'enemy-thorn-sprite'],
  [/Rot Spider/i,'enemy-rot-spider'],
  [/Bramble Wolf/i,'enemy-bramble-wolf'],
  [/Iron Snare Poacher/i,'enemy-iron-snare-poacher'],
  [/Plains Raider/i,'enemy-plains-raider'],
  [/Stormhawk/i,'enemy-stormhawk'],
  [/Steppe Boar/i,'enemy-steppe-boar'],
  [/Grass Viper/i,'enemy-grass-viper'],
  [/Raider Archer/i,'enemy-raider-archer'],
  [/Snow Wolf/i,'enemy-snow-wolf'],
  [/Bull Moose/i,'enemy-bull-moose'],
  [/Rime Bear/i,'enemy-rime-bear'],
  [/Ice Wisp/i,'enemy-ice-wisp'],
  [/Iron Snare Trapper/i,'enemy-iron-snare-trapper'],
  [/Rot Treant/i,'enemy-rot-treant'],
  [/Rot Hound/i,'enemy-rot-hound'],
  [/Spore Crawler/i,'enemy-spore-crawler'],
  [/Root Horror/i,'enemy-root-horror'],
  [/Rot Shaman/i,'enemy-rot-shaman'],
  [/Garrick/i,'npc-garrick-iron-snare'],
  [/Pale Stag/i,'enemy-demon-tiger'],[/Raider Chief|Warden Ulf|Drumcaller/i,'enemy-bandit'],
  [/Rootbound Warden/i,'enemy-stone-golem'],[/Mother of Spores/i,'enemy-venom-moths'],
  [/Mistbinder/i,'enemy-dark-cultist'],
  [/Salamander/i,'boss-cave-salamander'],
  [/Admiral Mok/i,'boss-admiral-mok'],[/Cliff Ape Matriarch/i,'boss-cliff-ape-matriarch'],[/Marsh Toad Elder/i,'boss-marsh-toad-elder'],[/Sword Puppet General/i,'boss-sword-puppet-general'],[/Fallen Abbot/i,'boss-fallen-abbot'],
  [/Ashen Moon Envoy/i,'boss-ashen-moon-envoy'],[/Ashen Moon Sovereign/i,'boss-ashen-moon-sovereign'],[/Thunder Roc/i,'boss-thunder-roc'],[/Celestial Guardian/i,'boss-celestial-guardian'],[/Old Jade Carp/i,'boss-old-jade-carp'],[/Arhat/i,'boss-stone-arhat'],[/Mirror Self/i,'boss-mirror-self'],
  [/Pirate Harpooner/i,'enemy-pirate-harpooner'],[/River Pirate/i,'enemy-river-pirate'],[/Jade Water Serpent/i,'enemy-jade-serpent'],[/Marsh Toad/i,'enemy-marsh-toad'],[/Venom Moth/i,'enemy-venom-moths'],[/Cliff Ape/i,'enemy-cliff-ape'],
  [/Ashen Moon Cultist/i,'enemy-ashen-moon-cultist'],[/Moon Assassin/i,'enemy-moon-assassin'],[/Sword Puppet/i,'enemy-sword-puppet'],[/Hungry Ghost/i,'enemy-hungry-ghost'],[/Corrupted Monk/i,'enemy-corrupted-monk'],[/Lotus Thrall/i,'enemy-lotus-thrall'],
  [/Thunder Hawk/i,'enemy-thunder-hawk'],[/Cloud Spirit/i,'enemy-cloud-spirit'],[/Palace Sentinel/i,'enemy-palace-sentinel'],[/Demon Tiger/i,'enemy-demon-tiger'],[/Ashen Moon Elite/i,'enemy-ashen-moon-elite'],[/Elder Fox|Lantern Fox/i,'enemy-elder-fox'],
  [/Mountain Bear/i,'enemy-mountain-bear'],[/Fox Spirit/i,'enemy-fox-spirit'],[/Guardian Lion/i,'enemy-stone-guardian-lion'],[/Archer/i,'enemy-bandit-archer'],
  [/Heart Demon/i,'boss-heart-demon'],[/Your Doubt/i,'boss-mirror-self'],[/Black Wind Bandit King/i,'boss-black-wind-king'],[/Bamboo Sea Bandit Captain/i,'boss-bamboo-captain'],[/Mist Wolf/i,'boss-mist-wolf'],
  [/Bamboo Boar/i,'enemy-bamboo-boar'],[/Black Wind Bandit/i,'enemy-black-wind-bandit'],[/Cliff Spider/i,'enemy-cliff-spider'],[/Mountain Wolf/i,'enemy-mountain-wolf'],[/Rogue Disciple/i,'enemy-rogue-disciple'],
  [/Alpha Wolf|Watchhound/i,'boss-alpha-wolf'],[/Ashwing|Victoria/i,'boss-ashwing'],[/Drowned Castellan/i,'boss-drowned-castellan'],[/Lich/i,'boss-lich-acolyte'],[/Orc Chieftain/i,'boss-orc-chieftain'],
  [/Timberline Packleader/i,'boss-timberline-packleader'],[/Broodmother|Grey Widow/i,'boss-tunnel-broodmother'],[/Cedric Ashford/i,'npc-cedric-ashford'],
  [/Wyvern/i,'enemy-wyvern'],[/Sentinel|Ancient Guardian|Stormbound/i,'enemy-ancient-guardian'],[/Overseer|Troll/i,'enemy-cave-troll'],[/Storm Crone|Harpy/i,'enemy-storm-harpy'],
  [/Pale Queen|Lantern Thief|Wraith/i,'enemy-wraith'],[/Tusk|Boar/i,'enemy-boar'],[/Rat/i,'enemy-rat'],[/Spider/i,'enemy-cave-spider'],[/Wolf/i,'enemy-forest-wolf'],
  [/Skeleton Knight/i,'enemy-skeleton-knight'],[/Skeleton/i,'enemy-skeleton'],[/Knight/i,'enemy-shadow-knight'],[/Cultist/i,'enemy-dark-cultist'],[/Golem/i,'enemy-stone-golem'],
  [/Elemental/i,'enemy-frost-elemental'],[/Gargoyle/i,'enemy-gargoyle'],[/Goblin/i,'enemy-goblin'],[/Orc/i,'enemy-orc-grunt'],[/Scout/i,'enemy-bandit-scout'],[/Bandit|Captain|Brigand/i,'enemy-bandit']
];
const KIND_ART={rat:'enemy-rat',wolf:'enemy-forest-wolf',boar:'enemy-boar',spider:'enemy-cave-spider',orc:'enemy-orc-grunt',knight:'enemy-shadow-knight',skeleton:'enemy-skeleton',caster:'enemy-wraith',golem:'enemy-stone-golem',elemental:'enemy-frost-elemental',winged:'enemy-storm-harpy',bandit:'enemy-bandit',dragon:'boss-ashwing',mirror:'boss-heart-demon'};
const PEAKS_KIND_ART={wolf:'enemy-mountain-wolf',boar:'enemy-bamboo-boar',spider:'enemy-cliff-spider',bandit:'enemy-black-wind-bandit'};
function enemyArtName(name,kind){
  for(const [re,n] of ENEMY_ART)if(name&&re.test(name))return n;
  return (inPeaks()&&PEAKS_KIND_ART[kind])||KIND_ART[kind]||null;
}
/** A friendly duel: the other player's own hero, standing in for a painted enemy. */
/** Whoever is fought like a hero: a friend's echo, or a duellist met on the road. */
/** All a hero needs as an opponent: standing, striking, hurt. The other animations are never shown. */
const duellistArt=d=>{const A=heroAnim(d.type,d.home);return [heroArtName(d.type,false,d.home),A.attack,A.hurt,heroReferenceName(d.type,d.home)].filter(Boolean);};
const heroFoe=()=>game.duel?.on?game.duel:game.wild?.duellist||null;
function echoArt(scene,x,y,size,d=heroFoe()){
  const s=Math.min(size,64),img=heroArt(scene,x,y,s,d.type,undefined,d.home);if(!img)return null;
  const A=heroAnim(d.type,d.home),frames=[null,['attack',0],['attack',2],['hurt',0]];let shown=0;
  img.noWalk=true;img.stance='side';img.rest();img.animated=true;img.artName='hero';
  img.pose=i=>{if(i===shown||!img.active)return;shown=i;const f=frames[i];if(f&&artReady(scene,A[f[0]]))artPose(img,A[f[0]],f[1],img.artH,s/2);else img.rest();};
  return img;
}
const enemyArtAll=(name,kind)=>{const d=heroFoe();if(d)return duellistArt(d);const n=enemyArtName(name,kind);return n?[n,n+'-anim4']:[];};
// Painted enemies. With a 4-frame strip (idle, wind-up, strike, hurt) img.pose(0..3) shows a frame; strips face right.
// Single pictures face left. Either way setFlipX(true) means "face left", as with the old tiles.
function enemyArt(scene,x,y,n,size){
  const big=/^boss-|ancient-guardian|cave-troll|stone-golem/.test(n),an=n+'-anim4';
  if(artReady(scene,an)){
    const f=ART_FILES[an],img=scene.add.image(x,y,artKey(an),0);let s=size*(big?1.35:1.15)/f.ch;s=Math.min(s,size*(big?2.4:2)/f.fw);
    img.setScale(s);img.artCx=f.cx;img.setOrigin(f.cx,1-.5*size/(f.fh*s));
    const flip=Phaser.GameObjects.Image.prototype.setFlipX;img.setFlipX=function(v){flip.call(this,v);return this.setOrigin(v?1-f.cx:f.cx,this.originY);};
    img.pose=i=>{if(img.active&&img.frame.name!==i)img.setFrame(i);};img.artName=n;img.animated=true;
    return img;
  }
  if(!artReady(scene,n))return null;
  const img=scene.add.image(x,y,artKey(n));
  artFit(img,n,size*(big?1.35:1.15),size*(big?1.9:1.6));img.setOrigin(.5,1-.5*size/img.displayHeight);
  const flip=Phaser.GameObjects.Image.prototype.setFlipX;img.setFlipX=function(v){return flip.call(this,!v);};img.setFlipX(false);
  img.artName=n;img.pose=()=>{};
  return img;
}

// ----- people -----
// a painted person or prop standing on (x, y): bottom-centre anchor
function artStand(scene,x,y,n,h){if(!artReady(scene,n))return null;return artFit(scene.add.image(x,y,artKey(n)).setOrigin(.5,1),n,h);}

// ----- towns -----
const PEAKS_TOWN_ART=['bldg-gate','bldg-herb-shop','bldg-house','bldg-sect-hall','bldg-teahouse','bldg-training-post','npc-elder-haneul','npc-granny-sook','npc-little-dok','npc-merchant-dal','npc-porter-gu','npc-senior-sister-yeon','npc-swordsman'];
const CINDER_TOWN_ART=['bldg-cathedral','bldg-chapel','bldg-harbour','bldg-house-a','bldg-house-b','bldg-house-c','bldg-inn','bldg-keep','bldg-kings-gate','bldg-shop','bldg-smithy','villager-baker','villager-blacksmith','villager-child','villager-farmer','villager-guard','villager-merchant','villager-old-woman','villager-priestess','npc-captain-elin','npc-rowan-flint','npc-tessa-reed'];
const townArtNames=()=>inPeaks()?PEAKS_TOWN_ART:CINDER_TOWN_ART;
// which painting stands on a building lot (null keeps the drawn one)
function buildingArtName(town,service,grand,w,x,y){
  const sv=service&&service[0];
  if(town==='cloudgate')return {vinn:'bldg-teahouse',vshop:'bldg-herb-shop',velder:'bldg-sect-hall'}[sv]||(grand?'bldg-sect-hall':w<=4&&x>=104&&y>=36&&y<=64?'bldg-training-post':'bldg-house');
  if(town==='ashwatch'&&!service)return null; // tents
  return {inn:'bldg-inn',vinn:'bldg-inn',market:'bldg-shop',vshop:'bldg-shop',forge:'bldg-smithy',velder:'bldg-chapel',barracks:'bldg-keep',lodge:'bldg-house-c',stable:'bldg-house-b','guild-estate':'bldg-cathedral'}[sv]
    ||(grand&&w>=15?'bldg-cathedral':['bldg-house-a','bldg-house-b','bldg-house-c'][(x*7+y*3)%3]);
}
const PEAKS_FOLK=['npc-porter-gu','npc-swordsman','npc-little-dok','npc-granny-sook','npc-merchant-dal','npc-senior-sister-yeon'];
const CINDER_FOLK=['villager-farmer','villager-merchant','villager-old-woman','villager-guard','villager-baker','villager-child','villager-blacksmith','villager-priestess'];
const NAMED_FOLK=[
  [/\bWren\b/i,'npc-lodge-mother-wren'],
  [/\bRook\b/i,'npc-tracker-rook'],
  [/\bFen\b/i,'npc-herbalist-fen'],
  [/\bBram\b/i,'npc-old-hunter-bram'],
  [/\bGarrick\b/i,'npc-garrick-iron-snare'],
[/Swordsman/,'npc-swordsman'],[/Sook/,'npc-granny-sook'],[/Dok/,'npc-little-dok'],[/Dal\b/,'npc-merchant-dal'],[/Gu\b/,'npc-porter-gu'],[/Yeon/,'npc-senior-sister-yeon'],[/Haneul/,'npc-elder-haneul'],[/Rowan/,'npc-rowan-flint'],[/Tessa/,'npc-tessa-reed'],[/Elin/,'npc-captain-elin'],[/Sister|Oona/,'villager-priestess'],[/Wick|Granny|Old /,'villager-old-woman'],[/Pell|Pip|Kid|boy|girl/i,'villager-child']];
function folkArtName(i,name){
  for(const [re,n] of NAMED_FOLK)if(name&&re.test(name)&&artOk(n))return n;
  const list=inPeaks()?PEAKS_FOLK:CINDER_FOLK;return list[i%list.length];
}
// a painted townsperson whose feet sit where the old 44 px sprite's feet were
const PEAKS_CROWD=[...[0,1,2,3,4,5,6,7].map(f=>['npc-peaks-villagers',f]),['sect-azure-crane-disciple'],['sect-iron-bell-monk'],['sect-crimson-lotus-cultist'],['sect-hundred-venoms-adept']];
function folkImg(scene,x,y,i,name){
  if(!name&&inPeaks()){const [cn,fr]=PEAKS_CROWD[i%PEAKS_CROWD.length];
    if(artReady(scene,cn)){const img=scene.add.image(x,y,artKey(cn),fr);artPose(img,cn,fr||0,cn.startsWith('sect-')?76:70,22);return img;}}
  const n=folkArtName(i,name);if(!artReady(scene,n))return null;
  const h=n==='villager-child'?52:72,img=scene.add.image(x,y,artKey(n));artFit(img,n,h);img.setOrigin(.5,1-22/h);return img;
}
// depth by the feet, so people walk behind buildings and in front of them
const ySort=(img,feet)=>img.setDepth(10+(img.y+(feet||0))/10000);

// ----- icons for menu buttons: by the button's words -----
const ICON_ALIAS=[[/silent blade/,'icon-rogue-backstab'],[/azure crane/,'sect-emblems#0'],[/monastery/,'sect-emblems#1'],[/crimson lotus|blood lotus/,'sect-emblems#2'],[/hundred venoms/,'sect-emblems#3'],[/manual/,'manual-icons#'],[/^attack\b|^strike\b/,'icon-items-sword'],[/^defend|^brace|^guard\b/,'icon-warrior-guard'],[/potion|drink/,'icon-items-red-potion'],[/^run\b|^flee/,'icon-rogue-evade'],
  [/death ?mark/,'icon-rogue-deathmark'],[/smoke/,'icon-rogue-smoke-bomb'],[/judg/,'icon-cleric-judgement'],[/arcane focus|^focus/,'icon-mage-focus'],[/meditat|breath/,'icon-cultivation-meditation-lotus'],
  [/breakthrough|break through/,'icon-cultivation-breakthrough-crack'],[/heart demon/,'icon-cultivation-heart-demon-mask'],[/sect\b|manual/,'icon-cultivation-sect-seal'],[/palm/,'icon-cultivation-azure-wave-palm'],
  [/iron bell|bulwark|barrier/,'icon-cultivation-iron-bell-body'],[/cloud step|steps/,'icon-cultivation-drifting-cloud-steps'],[/crane/,'icon-cultivation-crane-descends'],[/slash|saber/,'icon-warrior-cleave'],
  [/heal|light\b/,'icon-cleric-holy-light'],[/fire|flame|ember/,'icon-mage-fireball'],[/frost|ice/,'icon-mage-frostbolt'],[/poison|venom/,'icon-rogue-poison-blade'],[/shop|buy|sell|merchant/,'icon-items-gem'],
  [/gear|equip|armou?r/,'icon-items-plate-armour'],[/pack|inventory|bag/,'icon-items-scroll'],[/^(escort|light a|cleanse|relight|silence|hold|guide|open a|douse|brace|rescue)\b/,'icon-items-scroll'],[/rest\b|inn\b|tea/,'icon-items-herb']];
/** Techniques whose name matches no icon still get one that fits what they do. */
const KIND_ICON={slash:'icon-warrior-cleave',bash:'icon-warrior-shield-bash',fire:'icon-mage-fireball',ice:'icon-mage-frostbolt',sky:'icon-mage-meteor',pillar:'icon-cleric-judgement',blades:'icon-rogue-twin-strike',heal:'icon-cleric-holy-light',guard:'icon-warrior-guard',focus:'icon-mage-focus',stealth:'icon-rogue-shadow-step',poison:'icon-rogue-poison-blade'};
function techIcon(name){const n=iconFor(name);if(n)return n;const a=(game.abilities||[]).find(x=>x.name===name);if(!a)return null;
  return a.kind==='slash'&&a.role!=='opener'?'icon-warrior-execute':KIND_ICON[a.kind]||null;}
const iconCache={};
// The Wilds uses kingdom-specific names for shared moves. Keep the icon and effect together.
const WILDS_MOVES={
  'long-shot':['long-shot','fx-arrow-shot'],
  'flank-shot':['long-shot','fx-arrow-shot'],
  'kill-shot':['long-shot','fx-arrow-shot'],
  'final-arrow':['long-shot','fx-arrow-shot'],
  'nightshade-arrow':['long-shot','fx-arrow-shot'],
  'arrow-fan':['arrow-fan','fx-arrow-fan'],
  'twin-arrows':['arrow-fan','fx-arrow-fan'],
  'snare':['snare','fx-snare-trap'],
  'dust-kick':['snare','fx-snare-trap'],
  'blinding-dust':['snare','fx-snare-trap'],
  'root-line':['root-line','fx-root-line'],
  'cleaving-root':['root-line','fx-root-line'],
  'splitting-root':['root-line','fx-root-line'],
  'thorn-ring':['thorn-ring','fx-thorn-ring'],
  'ironwood-break':['thorn-ring','fx-thorn-ring'],
  'falling-tree':['falling-tree','fx-falling-tree'],
  'felling-blow':['falling-tree','fx-falling-tree'],
  'great-felling':['falling-tree','fx-falling-tree'],
  'falling-oak':['falling-tree','fx-falling-tree'],
  'healing-totem':['healing-totem','fx-healing-totem'],
  'totem-drum':['healing-totem','fx-healing-totem'],
  'green-blessing':['healing-totem','fx-healing-totem'],
  'spring-rain':['healing-totem','fx-healing-totem'],
  'gust':['gust','fx-gust'],
  'spirit-bolt':['gust','fx-gust'],
  'slowing-rain':['slowing-rain','fx-slowing-rain'],
  'kind-rain':['slowing-rain','fx-slowing-rain'],
  'still-water':['slowing-rain','fx-slowing-rain'],
  'lunge':['lunge','fx-companion-lunge'],
  'stag-charge':['lunge','fx-companion-lunge'],
  'trampling-charge':['lunge','fx-companion-lunge'],
  'pack-howl':['pack-howl','fx-pack-howl'],
  'frost-howl':['pack-howl','fx-pack-howl'],
  'winter-howl':['pack-howl','fx-pack-howl'],
  'hunters-moon':['hunters-moon','fx-ult-hunters-moon'],
  'unseen-hunt':['hunters-moon','fx-ult-hunters-moon'],
  'grove-of-thorns':['grove-of-thorns','fx-ult-grove-of-thorns'],
  'spirit-storm':['spirit-storm','fx-ult-spirit-storm'],
  'storm-call':['spirit-storm','fx-ult-spirit-storm'],
  'wild-storm':['spirit-storm','fx-ult-spirit-storm'],
  'sky-fall':['spirit-storm','fx-ult-spirit-storm'],
  'ancestors-storm':['spirit-storm','fx-ult-spirit-storm'],
  'skys-verdict':['spirit-storm','fx-ult-spirit-storm'],
  'call-of-the-wild':['call-of-the-wild','fx-ult-call-of-the-wild'],
  'spirit-stampede':['call-of-the-wild','fx-ult-call-of-the-wild'],
  'second-breath':['bark-skin',null],
  'saps-return':['bark-skin',null],
  'oak-stance':['bark-skin',null],
  'hide-ward':['spirit-ward',null],
  'deep-listening':['spirit-ward',null],
  'thunder-word':['spirit-storm',null],
  'lightning-spear':['spirit-storm',null],
  'leaf-cover':['weak-spot',null],
  'hamstring-cut':['weak-spot',null],
  'black-nightshade':['weak-spot',null]
};
function wildsMove(label){
  if(typeof game==='undefined'||game?.kingdom!=='wilds')return null;
  const slug=String(label||'').toLowerCase().replace(/['’]/g,'').replace(/[^a-z]+/g,'-').replace(/^-|-$/g,'');
  return WILDS_MOVES[slug]||null;
}
function iconFor(label){
  if(typeof ART_FILES==='undefined')return null;
  const t=String(label||'').split('·')[0].replace(/\b\d+[a-z]*\b/gi,' ').replace(/[^a-z ]/gi,' ').trim().replace(/\s+/g,' ').toLowerCase();if(!t)return null;
  if(['wolf','hawk','bear'].includes(t)&&artOk('icon-wilds-'+t))return 'icon-wilds-'+t;
  const wild=wildsMove(String(label).split('·')[0].trim());
  const icon='icon-wilds-'+(wild?.[0]||t.replace(/ /g,'-'));
  if(typeof game!=='undefined'&&game?.kingdom==='wilds'&&artOk(icon))return icon;
  if(t in iconCache)return iconCache[t];
  const slug=t.replace(/\s+/g,'-');let n=Object.keys(ART_FILES).find(k=>/^icon-(warrior|mage|cleric|rogue|cultivation)-/.test(k)&&k.endsWith('-'+slug))||null;
  if(!n)for(const [re,k] of ICON_ALIAS){const base=k.split('#')[0];if(re.test(t)&&artOk(base)){n=k.endsWith('#')?k+([...t].reduce((a,c)=>a+c.charCodeAt(0),0)%8):k;break;}}
  return iconCache[t]=n;
}

// damage numbers from the painted digit strip; falls back to text
function digitPop(scene,x,y,num,tint,h=30,depth=70){
  const n='ui-damage-digits',str=String(num);if(!artReady(scene,n)||!/^[+-]?\d+$/.test(str))return null;
  const f=ART_FILES[n],s=h/f.fh,w=f.fw*s*.62,box=scene.add.container(x,y).setDepth(depth);let cx=-(str.replace(/\D/g,'').length-1)*w/2;
  for(const ch of str){if(!/\d/.test(ch))continue;box.add(scene.add.image(cx,0,artKey(n),+ch).setScale(s).setTint(tint??0xffffff));cx+=w;}
  scene.tweens.add({targets:box,y:y-50,alpha:{from:1,to:0},duration:900,ease:'Quad.easeOut',onComplete:()=>box.destroy()});
  return box;
}

// ----- ground tiles (4x4 sheets of 128 px cells) -----
// [sheet, ground cells, road sheet, road cells]
const ROUTE_TILES={woods:['tiles-woods',[0,1],'tiles-woods',[9,10]],caves:['tiles-caves',[0,1],'tiles-caves',[9,10]],ruins:['tiles-ruins',[9,10],'tiles-ruins',[0,1,2]],
  spire:['tiles-spire',[4,5],'tiles-spire',[2]],cloudfoot:['tiles-cloudfoot',[0,1],'tiles-cloudfoot',[5]],bamboo:['tiles-bamboo',[1,2,5],'tiles-cloudfoot',[10]],
  blackwind:['tiles-blackwind',[1,2],'tiles-blackwind',[6,10]]};
function routeTileKey(){
  const r=game.route?.name||'';
  if(/Bamboo/.test(r))return 'bamboo';if(/Black Wind/.test(r))return 'blackwind';
  if(inPeaks())return 'cloudfoot';
  return {WHISPERING_WOODS:'woods',STONEFANG_CAVES:'caves',FORGOTTEN_RUINS:'ruins',DRAGONS_SPIRE:'spire'}[game.area]||'woods';
}
const routeTileNames=()=>{const t=ROUTE_TILES[routeTileKey()];return [t[0],t[2]];};
// paint chosen cells of a tile sheet into one canvas texture, cols x rows cells of px each, in a fixed shuffled order
function tileTexture(scene,sheet,cells,cols,rows,px){
  const key='tt-'+sheet+'-'+cells.join('.')+'-'+cols+'x'+rows+'-'+px;
  if(scene.textures.exists(key))return key;if(!artReady(scene,sheet))return null;
  const src=scene.textures.get(artKey(sheet)).getSourceImage(),c=scene.textures.createCanvas(key,cols*px,rows*px),x=c.getContext(),cs=src.width/4;
  x.imageSmoothingEnabled=true;x.imageSmoothingQuality='high';
  for(let r=0;r<rows;r++)for(let q=0;q<cols;q++){const n=cells[(r*7+q*3+((r*q)%5))%cells.length];x.drawImage(src,(n%4)*cs,Math.floor(n/4)*cs,cs,cs,q*px,r*px,px,px);}
  c.refresh();return key;
}
// town ground under the streets: [sheet, cells]
const TOWN_TILES={capital:['tiles-capital',[12]],cloudgate:['tiles-cloudfoot',[0]],hearthglen:['tiles-woods',[0]],stonefang:['tiles-caves',[0]],
  lanternfall:['tiles-ruins',[4]],ashwatch:['tiles-spire',[2]],saltreach:['tiles-capital',[12]]};
const townTileNames=()=>[...new Set(Object.values(TOWN_TILES).map(t=>t[0]))].filter(n=>inPeaks()?/cloudfoot/.test(n):!/cloudfoot/.test(n));

// ----- dialogue portraits: by a name in the menu title or the first words of the text -----
const PORTRAITS=[
  [/\bWren\b/i,'lodge-mother-wren'],
  [/\bRook\b/i,'tracker-rook'],
  [/\bFen\b/i,'herbalist-fen'],
  [/\bBram\b/i,'old-hunter-bram'],
  [/\bGarrick\b/i,'garrick-iron-snare'],
[/Haneul/,'elder-haneul'],[/Yeon/,'senior-sister-yeon'],[/Sook/,'granny-sook'],[/Merchant Dal|\bDal\b/,'merchant-dal'],[/Porter Gu|\bGu\b/,'porter-gu'],[/Dok\b/,'little-dok'],
  [/Swordsman/,'swordsman'],[/Elin/,'captain-elin'],[/Tessa/,'tessa-reed'],[/Cedric/,'cedric-ashford'],[/Rowan/,'rowan-flint'],[/Monarch|the King\b|the Queen\b|Majesty/,'monarch']];
function portraitFor(title,body){
  if((game.scenes||[]).some(s=>s.title===title))return ''; // a scene on the road is told, not spoken: nobody's face belongs to it
  const t=String(title||''),b=String(body||'').slice(0,40);
  for(const [re,n] of PORTRAITS)if(re.test(t)||re.test(b.split(/[:‘']/)[0])){const loud=/!|\?‘|angry|furious|laugh/i.test(body||'');return 'portrait-'+n+(loud&&artOk('portrait-'+n+'-2')?'-2':'');}
  return null;
}
const heroPortrait=()=>'portrait-'+heroArtName(game.player?.type).replace(/^hero-/,'hero-');

// a pulsing golden aura behind elite enemies; follows the enemy
function eliteGlow(scene,foe){
  if(!artReady(scene,'enemy-elite-glow'))return null;
  const g=scene.add.image(foe.x,foe.y,artKey('enemy-elite-glow')).setBlendMode('ADD').setDepth(foe.depth-.01).setOrigin(.5,foe.originY);
  g.setDisplaySize(foe.displayWidth*1.15,foe.displayHeight*1.1);
  scene.tweens.add({targets:g,alpha:{from:.35,to:.8},yoyo:true,repeat:-1,duration:700});
  const follow=()=>{if(!foe.active||!g.active){scene.events.off('update',follow);g.destroy();return;}g.setPosition(foe.x,foe.y);};
  scene.events.on('update',follow);return g;
}
