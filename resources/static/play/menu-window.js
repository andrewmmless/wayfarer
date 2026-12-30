// Every menu on a computer or a landscape tablet: one window, drawn in HTML so the type is sharp, lists scroll and each choice says
// what it does. Menus still write plain buttons into #panel; ui.js reads them, keeps the cursor and the keys, and this file
// draws what it read. Phones keep their own sheet (handheld.js). Part of the 2D client: plain scripts, shared globals.
/** Speech, the way games tell it: a few sentences at a time, typed out, with the replies after the last of them. */
class Speech{
  constructor(p,changed){this.p=p;this.changed=changed;this.text=null;this.typing=0;this.pages=[];this.leaf=0;}
  stop(){clearInterval(this.typing);this.typing=0;this.text=null;}
  left(){return this.leaf<this.pages.length-1;}
  busy(){return !!this.typing||this.left();}
  say(text){
    if(text===this.text)return;this.stop();this.text=text;this.pages=[];let page='';
    for(const part of text.match(/[^.!?…\n]*[.!?…]+[”’"]*[ \n]*|[^.!?…\n]*\n+|.+$/g)||[text]){if(page&&(page+part).length>210){this.pages.push(page.trim());page='';}page+=part;}
    if(page.trim()||!this.pages.length)this.pages.push(page.trim());
    this.leaf=0;this.type();
  }
  type(){
    const t=this.pages[this.leaf],on=document.createElement('span'),off=document.createElement('span');this.p.textContent='';off.className='yet';this.p.append(on,off);let n=0;clearInterval(this.typing);this.typing=0;
    const show=()=>{on.textContent=t.slice(0,n);off.textContent=t.slice(n);if(n>=t.length){clearInterval(this.typing);this.typing=0;}this.changed();}; // the unsaid part holds its place, so nothing jumps
    if(matchMedia('(prefers-reduced-motion:reduce)').matches)n=t.length;else this.typing=setInterval(()=>{n=Math.min(t.length,n+2);show();},32);
    this.finish=()=>{n=t.length;show();};show();
  }
  /** First the whole line at once, then the next one. */
  advance(){
    if(this.typing){this.finish();return true;}
    if(this.left()){this.leaf++;FX.sfx('click');this.type();return true;}
    return false;
  }
}
const MenuWindow={
  /** The pages of the main menu, always one press apart. Each is a button of hub() in menus.js. */
  TABS:[['h-journal','Quests'],['h-path','Path'],['h-pack','Equipment'],['h-stats','Stats'],['h-guild','Guild'],['h-adventure','Adventure'],['h-pastimes','Pastimes'],['h-settings','Hero']],
  /** What each choice in the menus is for. Only this window has the room to say it. */
  HINT:{'h-coop':'Two-player dungeons with a friend.','h-journal':'What is worth doing next.','h-path':'Your rank, and the way to the next.','h-pack':'Wear, improve and sell what you find.','h-guild':'Your hall, your friends and shared goals.','h-stats':'Everything you have done, counted.','h-adventure':'Maps, challenges, collections and crafting.','h-settings':'Your build, difficulty and sound.','h-town':'Leave the road and go home.',
    'h-map':'The land around you.','h-wmap':'Every kingdom and road.','h-directions':'Find a door in this town.','h-track':'Read the signs and find a rare beast.','h-beast':'What you have met, and what it fears.','h-deeds':'Marks for what you have done.','h-works':'Rebuild the villages with what you gather.','h-circuit':'Cleared roads again, harder.','h-tower':'One floor after another, as high as you can.','h-relics':'Special gear you earn by use.','h-forge':'Make gear and potions from materials.','h-rival':'Practise. Nothing is won or lost.','h-pastimes':'Seasons, homes, pets and games.','h-board':'How other heroes are doing.',
    'h-wf':'A quiet game against a neighbour.','h-companion':'How your beast is doing.','h-pet':'Company on the road.','h-places':'Spots off the roads, each with a puzzle.','h-academy':'The neutral city between the kingdoms.','h-crew':'They gather for you while you fight.','h-chars':'Play another of your heroes.','h-build':'Points, techniques and training.','h-diff':'How hard foes hit, and how much they take.','h-fights':'Plain fights, or parries and breaks.','h-snd':'All sound in the game.'},
  OWN:['combat','opening','ending'], // scenes that draw their own controls
  tab:null,family:false,gear:null, // which page is open, and whether it belongs to the main menu at all
  FOOT:/^(‹|←|Back\b|Close$)/,
  /** hub() and showScreen() say where they are, so the right tab is lit. */
  enter(tab){this.family=true;this.tab=tab;},
  leave(){this.family=false;this.tab=null;},
  scene(ui){return ui.scene.manager.getScenes(true).find(s=>s!==ui);},
  able(){return !(Handheld.on()||Handheld.covering()||Handheld.sideways());},
  on(ui){
    if(!ui.entries.length||ui.hud?.techOn||ui.atlas)return false;
    if(!this.able())return false;
    const s=this.scene(ui);return !!s&&!this.OWN.includes(s.sys.settings.key);
  },
  /** 'page': a window in the middle. 'talk': someone speaking, along the bottom with the world in view. 'dock': beside something drawn on the canvas. 'sign': signing in. */
  shape(ui){
    const s=this.scene(ui),k=s.sys.settings.key;
    if(k==='title')return 'sign';
    if(this.family)return 'page';
    if(!['map','town','village','interior','route'].includes(k)||s.mapUI||!s.open)return 'dock';
    return portraitFor(ui.title,ui.body)||/^[“‘]/.test(ui.body||'')?'talk':'page';
  },
  gearing(){return this.family&&this.tab==='h-pack'&&this.title==='Equipment';},
  cols(ui){if(this.family&&ui.title==='Equipment')return 4;if(this.family&&ui.title==='Menu')return 1;return this.now==='sign'?1:this.now==='page'&&ui.entries.length<=4&&!this.family?1:2;},
  build(){
    const el=this.el=document.createElement('div');el.id='win';el.hidden=true;
    el.innerHTML='<div class="box" role="dialog"><nav></nav><div class="head"><img class="por" alt=""><div class="words"><h2></h2><p></p></div><button type="button" class="x" aria-label="Close">✕</button></div><div class="hero"></div><div class="tabs2"></div><div class="mid"><div class="doll"></div><div class="list"></div><div class="side"></div></div><div class="foot"></div></div>';
    document.getElementById('wrap').appendChild(el);
    this.q=s=>el.querySelector(s);this.voice=new Speech(this.q('.words p'),()=>this.waiting());
    el.addEventListener('pointerdown',e=>{if(e.target===el&&this.ui?.registry.get('closable'))this.ui.game.events.emit('uiClose');});
    this.q('.head').onclick=e=>{if(this.now==='talk'&&!e.target.closest('.x')&&!this.advance()&&this.ui.entries.every(x=>x.type==='close'))this.ui.game.events.emit('uiClose');};
    this.q('.x').onclick=()=>{FX.sfx('click');this.ui.game.events.emit('uiClose');};
    this.q('.por').onerror=e=>{e.target.hidden=true;};
    addEventListener('resize',()=>this.place());
  },
  waiting(){const v=this.voice;this.el.classList.toggle('busy',v.busy());this.el.classList.toggle('more',!v.typing&&(v.left()||this.ui.entries.every(x=>x.type==='close')));},
  /** Enter, Space or a click while someone speaks. False when there is nothing left to hear. */
  advance(){return this.now==='talk'&&!!this.el&&!this.el.hidden&&this.voice.advance();},
  hide(){this.voice?.stop();if(this.el&&!this.el.hidden){this.el.hidden=true;this.sig='';this.title=null;}},
  /** "Dodges: 12" and "Your first steps · 2 / 3": the short part goes to the right, where it can be scanned down. */
  split(label){
    label=label.replace(/^🔒\s*/,''); // a shut choice is already greyed
    const pt=/^(.+) (\d+) \[(\+\d+)\]$/.exec(label);if(pt)return [pt[1],pt[2]+'  '+pt[3]];
    const dot=label.lastIndexOf(' · '),col=label.lastIndexOf(': '),end=label.slice(dot+3);
    if(dot>0&&end.length<=23&&(/\d/.test(end)||/^(in progress|done|ready|open|locked|on the house|free|worn|complete|claimed)$/i.test(end)))return [label.slice(0,dot),label.slice(dot+3)];
    if(col>0&&/^([\d+]|(yes|no|on|off)$)/.test(label.slice(col+2))&&label.length-col<=20)return [label.slice(0,col),label.slice(col+2)];
    return [label,''];
  },
  icon(e){
    // only a technique's own picture, or a potion: anywhere else a word that happens to match looks like a mistake
    if(!/potion/i.test(e.label)&&!(game?.abilities||[]).some(a=>e.label.includes(a.name)))return null;
    const [n,f]=(e.plain?'':iconFor(e.label)||'').split('#'),a=n&&ART_FILES[n];if(!a)return null;
    const i=document.createElement('i');i.className='ic';
    i.style.backgroundImage='url("'+a.src+'")';
    if(f!==undefined&&a.frames){const c=a.frames;i.style.backgroundSize=c*100+'% 100%';i.style.backgroundPosition=(c>1?100*(+f)/(c-1):0)+'% 0';}
    return i;
  },
  item(ui,e,idx,foot){
    if(e.type==='field'){
      const w=document.createElement('label'),f=document.createElement('input');w.className='field';w.textContent=e.label;
      f.type=e.el.type;f.value=e.el.value;if(e.el.maxLength>0)f.maxLength=e.el.maxLength;f.autocapitalize='off';f.spellcheck=false;
      f.autocomplete=e.el.id==='a-pass'?(/create/i.test(ui.title)?'new-password':'current-password'):e.el.id==='a-user'?'username':'off';f.dataset.i=idx;
      f.addEventListener('input',()=>{const el=this.ui.entries[idx]?.el;if(el){el.value=f.value;el.dispatchEvent(new Event('input'));}});
      f.addEventListener('focus',()=>{ui.cursor=idx;this.mark(ui);});
      f.addEventListener('keydown',k=>{k.stopPropagation(); // typing never walks the hero or opens the map
        if(k.key==='Enter'){k.preventDefault();const next=this.el.querySelector('input[data-i="'+(idx+1)+'"]');if(next)next.focus();else{f.blur();const n=ui.entries.findIndex((x,i)=>i>idx&&x.type==='btn'&&!x.disabled);if(n>=0)ui.choose(n);}}
        else if(k.key==='Escape'){f.blur();if(ui.registry.get('closable'))ui.game.events.emit('uiClose');}});
      w.appendChild(f);return w;}
    const b=document.createElement('button');b.type='button';b.dataset.i=idx;b.setAttribute('aria-disabled',String(!!e.disabled));
    const own=e.el?.style?.background||'';if(/6a2a22|106, 42, 34/.test(own))b.classList.add('danger');
    if(e.disabled)b.classList.add('off');
    if(this.now==='sign'&&!ui.entries.slice(0,idx).some(x=>x.type==='btn'))b.classList.add('main');
    if(e.el?.dataset?.gear){const r=game.inventory.find(x=>x.item.id===e.el.dataset.gear);if(r){this.tile(b,r);b.title=e.label;b.addEventListener('pointerenter',()=>{if(ui.cursor!==idx){ui.cursor=idx;this.mark(ui);}});b.addEventListener('click',()=>{b.blur();ui.choose(idx);});return b;}}
    if(foot){b.textContent=e.label.replace(/^[‹←]\s*/,'');b.classList.add('back');}
    else{
      const ic=this.icon(e);if(ic)b.appendChild(ic);
      const [main,side]=this.split(e.label),t=document.createElement('span'),n=document.createElement('b');t.className='t';n.textContent=main;t.appendChild(n);
      const say=e.desc||this.family&&this.HINT[e.el?.id];
      if(say){const s=document.createElement('small');s.textContent=say;t.appendChild(s);}
      b.appendChild(t);if(side){const s=document.createElement('em');s.textContent=side;b.appendChild(s);}
    }
    b.addEventListener('pointerenter',()=>{if(ui.cursor!==idx){ui.cursor=idx;this.mark(ui);}});
    b.addEventListener('click',()=>{b.blur();ui.choose(idx);});
    return b;
  },
  /** Your hero as they stand, for the menus that are about them. */
  figure(to){const a=ART_FILES[heroArtName(game.player.type)];if(!a)return;const i=document.createElement('img');i.className='fig';i.alt='';i.src=a.src;to.appendChild(i);},
  /** The hero with what they wear beside them, and what it adds up to. Worn pieces are choices like any other. */
  doll(ui){
    const d=this.q('.doll'),p=game.player;d.textContent='';const top=document.createElement('div'),slots=document.createElement('div');top.className='stand';slots.className='slots';this.figure(top);top.appendChild(slots);d.appendChild(top);
    for(const [slot,name] of [['WEAPON','Weapon'],['ARMOUR','Armour'],['CHARM','Charm']]){
      const i=ui.entries.findIndex(e=>e.el?.dataset?.worn===slot);if(i>=0){slots.appendChild(this.item(ui,ui.entries[i],i,false));continue;}
      const x=document.createElement('div');x.className='gear none';x.textContent=name;slots.appendChild(x);}
    const t=document.createElement('dl');for(const [k,v] of [['Attack',p.attack],['Armour',p.defence],['Health',p.maxHealth],['Energy',p.maxResource],['Coins',p.coins]]){const a=document.createElement('dt'),b=document.createElement('dd');a.textContent=k;b.textContent=v;t.append(a,b);}
    d.appendChild(t);
  },
  /** One picture of a piece: the painted icon, or the 16 px gear sheet when there is none. */
  picture(item){
    const i=document.createElement('i'),c=ART_FILES[item.slot==='CHARM'?CHARM_ICON[item.name]:'icon-items-'+(/robe|silk/i.test(item.name)?'robe':{mail:'plate-armour',plate:'plate-armour',coat:'leather-coat'}[gearShape(item)]||gearShape(item))];i.className='gp';
    if(c)i.style.background='url("'+c.src+'") center/contain no-repeat';
    else{const f=GEAR_FRAME[gearShape(item)]||104,cols=12,rows=11;i.classList.add('px');i.style.backgroundImage='url(/play/art/kenney/dungeon.png)';i.style.backgroundSize=cols*100+'% '+rows*100+'%';i.style.backgroundPosition=100*(f%cols)/(cols-1)+'% '+100*Math.floor(f/cols)/(rows-1)+'%';}
    return i;
  },
  tile(b,r){
    const pips=['COMMON','RARE','EPIC','LEGENDARY'].indexOf(r.item.rarity),put=(c,t)=>{const x=document.createElement('span');x.className=c;x.textContent=t;b.appendChild(x);};
    b.className='gear'+(this.gear&&this.gear.item.id===r.item.id?' sel':'')+(r.equipped?' worn':'');b.style.setProperty('--r',RARITY_COL[r.item.rarity]||RARITY_COL.COMMON);
    b.appendChild(this.picture(r.item));put('pw','+'+r.item.power);if(pips>0)put('pips','•'.repeat(pips));if(r.protected)put('on','★');
  },
  /** The chosen piece, spelled out: what it is, what it does, and whether it beats the one you wear. */
  detail(box){
    const r=this.gear;if(!r)return;const i=r.item,cur=game.inventory.find(x=>x.equipped&&x.item.slot===i.slot),stat={WEAPON:'attack',CHARM:'power'}[i.slot]||'armour',d=i.power-(cur?cur.item.power:0);
    const put=(tag,cls,t)=>{const x=document.createElement(tag);x.className=cls;x.textContent=t;box.appendChild(x);return x;};
    const pic=put('div','pic','');pic.style.setProperty('--r',RARITY_COL[i.rarity]||RARITY_COL.COMMON);pic.appendChild(this.picture(i));
    put('b','nm',i.name).style.color=RARITY_COL[i.rarity]||'';put('span','kind',prettyName(i.rarity)+' '+prettyName(i.slot).toLowerCase()+' · level '+i.level+' · improved '+i.upgrades+'/5');
    put('span','big','+'+i.power+' '+stat);
    put('span','cmp '+(r.equipped?'':d>0?'up':d<0?'down':''),r.equipped?'You are wearing it.':(d>0?'▲ +'+d:d<0?'▼ '+d:'Same as')+(cur?(d?' against ':' ')+cur.item.name:' if you put it on'));
    put('span','kind',(i.attribute&&i.attribute!=='NONE'?prettyName(i.attribute)+': ':'')+(r.attributeDescription||'No special attribute.'));
  },
  /** The ladder of ranks or realms and how far along it you are, at the head of the path page. */
  ladder(){
    const h=this.q('.hero'),a=game.ascension,r=game.ranks,p=game.player,names=a?a.tiers:r?.names||[],at=a?a.tierIndex:r?.index||0;h.textContent='';
    const line=document.createElement('ol');names.forEach((n,i)=>{const li=document.createElement('li');li.className=i<at?'done':i===at?'now':'';li.textContent=n;if(!a&&r.at)li.dataset.at='Level '+r.at[i];line.appendChild(li);});h.appendChild(line);
    const bars=document.createElement('div');bars.className='bars';h.appendChild(bars);
    const bar=(k,v,m,t)=>{const x=document.createElement('div'),i=document.createElement('i'),e=document.createElement('em');x.className='bar '+k;i.style.width=Math.max(0,Math.min(100,100*v/Math.max(1,m)))+'%';e.textContent=t;x.append(i,e);bars.appendChild(x);};
    if(!(a&&a.atWall))bar('xp',p.xp,p.nextXp||1,'Level '+p.level+(p.nextXp?' · XP '+p.xp+' / '+p.nextXp:''));
    if(a)bar('rs',a.insight,a.need,(a.resource||'Insight')+' '+a.insight+' / '+a.need);else if(r&&r.faith!=null)bar('rs',r.faith,r.faithMax,'Faith '+r.faith+' / '+r.faithMax);
  },
  /** Who you are, at the head of the main menu. */
  hero(){
    const p=game.player,a=game.ascension,h=this.q('.hero');h.textContent='';
    const add=(to,tag,cls,text)=>{const x=document.createElement(tag);if(cls)x.className=cls;if(text)x.textContent=text;to.appendChild(x);return x;};
    this.figure(h);
    const w=add(h,'div','who');add(w,'b','',p.name);add(w,'span','',classLabel(p.type)+' · '+(a?a.title+' · ':'')+'Level '+p.level);
    const bars=add(w,'div','bars'),bar=(k,v,m,t)=>{const x=add(bars,'div','bar '+k);add(x,'i').style.width=Math.max(0,Math.min(100,100*v/Math.max(1,m)))+'%';add(x,'em','',t);};
    bar('hp',p.health,p.maxHealth,'Health '+p.health+' / '+p.maxHealth);bar('rs',p.resource,p.maxResource,'Energy '+p.resource+' / '+p.maxResource);
    if(a&&a.atWall)bar('xp',a.insight,a.need,(a.resource||'Insight')+' '+a.insight+' / '+a.need);else bar('xp',p.xp,p.nextXp||1,'XP '+p.xp+' / '+p.nextXp);
    const s=add(h,'div','purse');add(s,'span','',p.coins+' coins');add(s,'span','',p.potions+' potions');
  },
  go(id){const s=this.scene(this.ui);if(!s||this.tab===id)return;FX.sfx('click');this.pick(id);hub(s,id==='h-pastimes'?'adventure':'main');document.getElementById(id)?.click();},
  /** The arrow keys go to whatever is nearest that way on the screen, across the list, the side and the foot. */
  near(ui,dx,dy){
    const all=[...this.el.querySelectorAll('[data-i]')].filter(b=>b.offsetParent),from=all.find(b=>+b.dataset.i===ui.cursor);if(!from)return all.length?+all[0].dataset.i:ui.cursor;
    const a=from.getBoundingClientRect();let best=ui.cursor,score=1e9;
    for(const b of all){if(b===from)continue;const r=b.getBoundingClientRect();
      const ahead=dx?(dx>0?r.left-a.right:a.left-r.right):(dy>0?r.top-a.bottom:a.top-r.bottom);if(ahead<-4)continue;
      const off=dx?Math.max(0,r.top-a.bottom,a.top-r.bottom):Math.max(0,r.left-a.right,a.left-r.right),mid=dx?Math.abs(r.top+r.bottom-a.top-a.bottom):Math.abs(r.left+r.right-a.left-a.right);
      if(dx&&off>0&&b.classList.contains('x'))continue;
      const v=ahead+off*(dx?6:2)+mid*.05;if(v<score){score=v;best=+b.dataset.i;}}
    return best;
  },
  /** Tab and Shift+Tab step through the pages. */
  step(d){if(!this.family)return false;const n=this.TABS.length,i=this.TABS.findIndex(t=>t[0]===this.tab);this.go(this.TABS[i<0?(d>0?0:n-1):(i+d+n)%n][0]);return true;},
  pick(id){if(this.family&&(id==='h-coop'||this.TABS.some(t=>t[0]===id)))this.next=id;},
  draw(ui){
    this.ui=ui;if(!this.el)this.build();
    if(this.next){this.tab=this.next;this.next=null;}
    const groups=ui.entries.map(e=>e.group).filter(Boolean),body=(ui.body||'').split('\n').filter(l=>!groups.includes(l)&&!(this.family&&this.tab==='h-path'&&/^(Insight|Faith) \d+ \/ \d+$/.test(l))).join('\n');
    const shape=this.now=this.shape(ui),el=this.el,menu=this.family&&ui.title==='Menu';
    const sig=[shape,this.family&&this.tab,ui.title,ui.body,ui.entries.map(e=>e.label+'|'+e.disabled+'|'+(e.desc||'')).join('~')].join('^');
    if(sig!==this.sig||el.hidden){
      const same=this.title===ui.title&&!el.hidden,list=this.q('.list'),mid=this.gearing()?list:this.q('.mid'),top=same?mid.scrollTop:0,typing=same?document.activeElement?.dataset?.i:undefined;
      this.sig=sig;this.title=ui.title;el.hidden=false;el.className=shape+(menu?' home':'')+(this.family&&!menu?' fam':'')+(ui.entries.length<=4&&!this.family?' few':'')+(ui.registry.get('closable')?' shut':'');
      const nav=this.q('nav');nav.hidden=!this.family||menu;nav.textContent='';
      if(!nav.hidden)for(const [id,t] of this.TABS){const b=document.createElement('button');b.type='button';b.textContent=t;b.className=id===this.tab?'on':'';b.onclick=()=>{b.blur();this.go(id);};nav.appendChild(b);}
      const talk=shape==='talk',cut=talk?(ui.title||'').split(' · '):[ui.title||''];
      this.q('h2').textContent=cut[0];if(cut[1]){const who=document.createElement('small');who.textContent=cut.slice(1).join(' · ');this.q('h2').appendChild(who);}
      if(talk){this.voice.say(body);this.waiting();}else{this.voice.stop();this.q('.words p').textContent=menu?'':body;}this.q('.box').setAttribute('aria-label',ui.title||'Menu');
      const n=portraitFor(ui.title,ui.body),src=n&&ART_FILES[n]?.src,por=this.q('.por');por.hidden=!src;if(src&&por.getAttribute('src')!==src)por.src=src;
      const way=this.family&&this.tab==='h-path',gear=this.gearing();el.classList.toggle('way',way);el.classList.toggle('pack',gear);
      this.q('.hero').hidden=!menu&&!way;if(menu)this.hero();else if(way)this.ladder();
      const side=this.q('.side');side.hidden=!gear||!this.gear;side.textContent='';if(!side.hidden)this.detail(side);
      const chips=this.q('.tabs2'),doll=this.q('.doll');chips.textContent='';chips.hidden=doll.hidden=!gear;if(gear)this.doll(ui);
      const foot=this.q('.foot');list.textContent='';foot.textContent='';list.style.gridTemplateColumns='repeat('+this.cols(ui)+',minmax(0,1fr))';
      ui.entries.forEach((e,i)=>{if(e.type==='close'){this.q('.x').dataset.i=i;if(e.label==='Close')return;}
        const f=e.type==='btn'&&this.FOOT.test(e.label);if(e.group&&!f&&!gear){const g=document.createElement('p');g.className='group';g.textContent=e.group;list.appendChild(g);}
        if(gear&&e.el.dataset.worn)return;
        const chip=gear&&/^gf-/.test(e.el.id),b=this.item(ui,e,i,f);if(chip&&e.el.hasAttribute('data-on'))b.classList.add('on');
        (chip?chips:gear&&/^ga-/.test(e.el.id)?side:f?foot:list).appendChild(b);});
      if(gear)for(let n=list.children.length,to=Math.max(16,Math.ceil(n/4)*4);n<to;n++){const x=document.createElement('div');x.className='gear none';list.appendChild(x);}
      foot.hidden=!foot.children.length;list.hidden=!list.children.length;
      this.place();mid.scrollTop=top;
      if(typing!==undefined)el.querySelector('input[data-i="'+typing+'"]')?.focus();
      this.fresh=true;
    }else for(const f of el.querySelectorAll('input')){const v=ui.entries[f.dataset.i]?.el;if(v&&v.value!==f.value&&document.activeElement!==f)f.value=v.value;}
    this.mark(ui);
  },
  mark(ui){
    for(const b of this.el.querySelectorAll('[data-i]')){const on=+b.dataset.i===ui.cursor;if(on!==b.classList.contains('cur'))b.classList.toggle('cur',on);
      if(on&&!this.fresh){const l=this.gearing()?this.q('.list'):this.q('.mid');if(l.contains(b)){const r=b.getBoundingClientRect(),v=l.getBoundingClientRect();if(r.top<v.top)l.scrollTop-=v.top-r.top+6;else if(r.bottom>v.bottom)l.scrollTop+=r.bottom-v.bottom+6;}}}
    this.fresh=false;
  },
  /** The dock and a conversation sit exactly over the strip the canvas keeps for them, so nothing drawn above is covered. */
  place(){
    if(!this.el||this.el.hidden)return;const box=this.q('.box');box.removeAttribute('style');
    if(this.now!=='dock'&&this.now!=='talk')return;
    const c=window.__wf.canvas.getBoundingClientRect(),w=this.el.getBoundingClientRect(),k=c.height/(H+DOCK),top=this.now==='talk'?H-130:H-(this.ui.registry.get('noNav')?43:103);
    const wide=Math.min(c.width-16,Math.max((W-20)*k,760));
    box.style.left=(c.left-w.left+(c.width-wide)/2)+'px';box.style.width=wide+'px';
    if(this.now==='talk'){box.style.bottom=(w.bottom-c.bottom+8)+'px';box.style.maxHeight=(H+DOCK)*k*.55+'px';}
    else{box.style.top=(c.top-w.top+top*k)+'px';box.style.maxHeight=((H+DOCK-top)*k-8)+'px';}
  }
};
