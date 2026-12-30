import java.util.*;

/**
 * Fights met on the open map, fought where the hero stands and over in one go.
 *  foe:HABITAT:N      a creature or bandit of that country (experience, coins and a chance of gear; it settles qi or a prayer, but gives no
 *                     Insight or Faith by itself, so roads and each homeland's own practice stay the way to rank up);
 *  scene:ID:HABITAT   a scene of that land (a challenger, a robbed wagon): foes in turn, then a little Insight or Faith. The next scene
 *                     waits for five more wins (flag wf:calm:N), so none can be fished for;
 *  shrine:PLACE       what haunts a dark shrine, one foe after another; winning lights it for good (PathPractice).
 * Losing is mild: half health, a few coins, and you are still standing where you were.
 * Flag during a fight: wf:run:KIND:ID:STEP.
 */
final class WildFight {
    private WildFight(){}
    /** Pay beside a road fight, breath between fights, and what a loss costs, in percent. */
    static final int PAY=80,DROP=45,BREATH=20,COIN_LOSS=5;
    static final int SHRINE_FAITH=4,SCENE_GIFT=3,SCENE_WINS=5;
    private static final String RUN="wf:run:";

    static List<KingdomData.Habitat> habitats(){List<KingdomData.Habitat> out=new ArrayList<>();for(KingdomData.Kingdom k:KingdomData.ALL)if(k.wild()!=null)out.addAll(k.wild());return out;}
    private static String[] run(Set<String> flags){return flags.stream().filter(f->f.startsWith(RUN)).findFirst().map(f->f.substring(RUN.length()).split(":")).orElse(null);}
    static boolean on(Set<String> flags){return flags.stream().anyMatch(f->f.startsWith(RUN));}
    /** A passing creature: no Insight, no Faith. */
    static boolean plain(Set<String> flags){String[] r=run(flags);return r!=null&&r[0].equals("foe");}
    static void clear(Set<String> flags){flags.removeIf(f->f.startsWith(RUN));Pack.clear(flags);}
    private static void set(Set<String> flags,String kind,String id,int step){clear(flags);flags.add(RUN+kind+":"+id+":"+step);}

    record Start(Enemy foe,Area area,String line){}
    static Enemy foe(String name,int level,boolean leader){
        int xp=pay(level);
        Enemy e=new Enemy(name,level,(int)(Balance.enemyHealth(level)*tough(level)),(int)((9+2*(level-1))*FIERCE),4+level,(4+level)*PAY/100,(8+level*2)*PAY/100,xp,xp);Weakness.apply(e);
        return leader?e.elite(true):e;
    }
    /** One of a pack of its kind: less health and pay than a lone one (Pack). */
    static Enemy packed(String name,int level,boolean leader,int size){
        Enemy one=foe(name,level,false),e=member(name,level,Math.max(1,(int)(one.getMaxHealth()*Pack.tough(size))),(int)Math.round(one.getAttackPower()*Pack.BITE),size);
        return leader?e.elite(true):e;
    }
    static Enemy member(String name,int level,int health,int attack,int size){
        int xp=Pack.share(pay(level),size);
        Enemy e=new Enemy(name,level,health,attack,4+level,Pack.share((4+level)*PAY/100,size),Pack.share((8+level*2)*PAY/100,size),xp,xp);Weakness.apply(e);return e;
    }
    /** A road foe falls before it strikes once. Out here there is one foe at a time, so it lasts long enough to fight back. */
    static final double FIERCE=1.15;
    private static double tough(int level){return Math.max(1.4,2.2-.03*(level-1));}
    static int pay(int level){return Math.max(1,Balance.enemyXp(level)*PAY/100);}
    private static int clamp(int level,int min,int max){return Math.max(min,Math.min(max,level));}

    static Start start(String value,Player p,Set<String> flags){
        CoopDungeon.require(!p.isDead(),"Rest first.");
        String[] v=(value==null?"":value).split(":",-1);
        if(v[0].equals("foe")&&v.length==3&&v[2].matches("\\d{1,2}")){
            KingdomData.Habitat h=habitats().stream().filter(x->x.id().equals(v[1])).findFirst().orElse(null);int n=Integer.parseInt(v[2]);
            CoopDungeon.require(h!=null&&n<h.foes().size()&&!Kingdoms.hiddenFrom(h.area().getKingdom(),flags),"Nothing of the kind lives here.");
            String name=h.foes().get(n);int level=clamp(p.getLevel(),h.min(),h.max()),size=Pack.most(h.together(name),p.getLevel());set(flags,"foe",h.id(),0);
            if(size>1){List<Enemy> all=new ArrayList<>();for(String one:h.company(name,size))all.add(packed(one,level,false,size));Enemy front=Pack.begin(flags,all);return new Start(front,h.area(),(size==2?"Two":"Three")+" at once: "+Pack.names(flags,front)+", level "+level+".");}
            Enemy e=foe(name,level,false);return new Start(e,h.area(),e.getName()+" (level "+e.getLevel()+") bars your way.");
        }
        if(v[0].equals("shrine")&&v.length==2){
            KingdomData.Place s=PathPractice.place(flags,v[1]);
            CoopDungeon.require(s!=null&&s.foes()!=null,"There is no such shrine.");CoopDungeon.require(!PathPractice.lit(flags,s),"It is already lit.");
            set(flags,"shrine",s.id(),0);return new Start(shrineFoe(s,0,p),s.area(),"The candle is cold. Something moves behind the stone.");
        }
        if(v[0].equals("scene")&&(v.length==3||v.length==4&&v[3].matches("[01]"))){
            KingdomData.Habitat h=habitat(v[2],flags);KingdomData.Scene s=scene(v[1]);
            CoopDungeon.require(h!=null&&s!=null&&s.where().contains(h.id()),"There is nothing here.");CoopDungeon.require(s.pick()==(v.length==4),"Choose who to stand with.");int side=v.length==4?Integer.parseInt(v[3]):0;CoopDungeon.require(calm(flags)==0,"The road is quiet for now.");
            if(s.pick()){int with=side;String stood="You s"+s.sides().get(with).substring(1);set(flags,"scene",s.id()+"@"+h.id()+"@"+with,0);
                if(s.ways()==null&&Pack.most(2,p.getLevel())==2){String other=s.foes().get(1-with);int level=clamp(p.getLevel(),h.min(),h.max()); // a brawl: what is left of the other side comes two at once
                    return new Start(Pack.begin(flags,List.of(packed(other,level,false,2),packed(other,level,true,2))),h.area(),stood+". Two at once.");}
                return new Start(sceneFoe(s,h,1-with,p),h.area(),stood+".");}
            int size=s.ways()!=null?1:Pack.most(s.foes().size(),p.getLevel()),level=clamp(p.getLevel(),h.min(),h.max());
            if(size>1&&size==s.foes().size()){set(flags,"scene",s.id()+"@"+h.id(),size-1);List<Enemy> all=new ArrayList<>();for(int i=0;i<size;i++)all.add(packed(s.foes().get(i),level,i==size-1,size));return new Start(Pack.begin(flags,all),h.area(),s.title()+".");}
            set(flags,"scene",s.id()+"@"+h.id(),0);return new Start(sceneFoe(s,h,0,p),h.area(),s.title()+".");
        }
        throw new IllegalArgumentException("There is nobody to fight here.");
    }
    private static KingdomData.Habitat habitat(String id,Set<String> flags){return habitats().stream().filter(x->x.id().equals(id)&&!Kingdoms.hiddenFrom(x.area().getKingdom(),flags)).findFirst().orElse(null);}
    static KingdomData.Scene scene(String id){for(KingdomData.Kingdom k:KingdomData.ALL)if(k.scenes()!=null)for(KingdomData.Scene s:k.scenes())if(s.id().equals(id))return s;return null;}
    private static Enemy sceneFoe(KingdomData.Scene s,KingdomData.Habitat h,int step,Player p){return foe(s.foes().get(step),clamp(p.getLevel(),h.min(),h.max()),step==s.foes().size()-1||s.pick(),s,step,p);}
    /** From this level a duellist fights like a hero; before it they are only a strong foe. */
    static final int DUELS_FROM=4;
    /** They hit harder than any leader, but no single blow takes half a full health bar (DuellistTest). */
    static final double DUEL_HEALTH=1.9,DUEL_ATTACK=1.25;
    private static Enemy foe(String name,int level,boolean leader,KingdomData.Scene s,int step,Player p){
        Enemy e=foe(name,level,leader);if(s.ways()==null||p.getLevel()<DUELS_FROM)return e;
        Enemy d=new Enemy(name,level,(int)(e.getMaxHealth()*DUEL_HEALTH),(int)(e.getAttackPower()*DUEL_ATTACK),4+level,(4+level)*PAY/100,(8+level*2)*PAY/100,pay(level),pay(level));Weakness.apply(d);
        return d.elite(false).duellist(s.ways().get(step));
    }
    /** The duellist being fought, for a loaded save and the screen: class and homeland, or null. */
    static String[] way(Set<String> flags,Player p){
        return p.getLevel()<DUELS_FROM?null:looks(flags);
    }
    private static String[] looks(Set<String> flags){
        String[] r=run(flags);if(r==null||!r[0].equals("scene"))return null;
        String[] at=r[1].split("@");KingdomData.Scene s=scene(at[0]);if(s==null||s.ways()==null)return null;
        return new String[]{s.ways().get(at.length>2?1-Integer.parseInt(at[2]):Integer.parseInt(r[2])),home(s)};
    }
    /** Where the hero took a side: whoever they stand with, fighting beside them. Null in every other fight. */
    static String ally(Set<String> flags){
        String[] r=run(flags);if(r==null||!r[0].equals("scene"))return null;String[] at=r[1].split("@");
        KingdomData.Scene s=at.length>2?scene(at[0]):null;return s==null?null:s.foes().get(Integer.parseInt(at[2]));
    }
    /** What an ally's blow does each time the foe strikes: company more than rescue. */
    static final int ALLY_PERCENT=4;
    static int help(Set<String> flags,Enemy foe){return ally(flags)==null?0:Math.max(1,foe.getMaxHealth()*ALLY_PERCENT/100);}
    private static String home(KingdomData.Scene s){return KingdomData.ALL.stream().filter(k->k.scenes()!=null&&k.scenes().contains(s)).findFirst().map(KingdomData.Kingdom::id).orElse("cindergard");}
    static int calm(Set<String> flags){return flags.stream().filter(f->f.startsWith("wf:calm:")).mapToInt(f->Integer.parseInt(f.substring(8))).max().orElse(0);}
    private static void setCalm(Set<String> flags,int n){flags.removeIf(f->f.startsWith("wf:calm:"));if(n>0)flags.add("wf:calm:"+n);}
    /** Any real win brings the next scene nearer. */
    static void afterVictory(Set<String> flags){int n=calm(flags);if(n>0)setCalm(flags,n-1);}
    private static Enemy shrineFoe(KingdomData.Place s,int step,Player p){return foe(s.foes().get(step),clamp(p.getLevel(),s.area().getMinLevel(),s.area().getMaxLevel()),step==s.foes().size()-1);}

    /** After a win: the next foe already waiting, or null once it is over. Lines to say go in out. */
    static Enemy next(Player p,Set<String> flags,List<String> out){
        String[] r=run(flags);p.heal(p.getMaxHealth()*BREATH/100);p.restoreResource(p.getMaxResource()*BREATH/100);
        if(r[0].equals("shrine")){
            KingdomData.Place s=PathPractice.place(flags,r[1]);int step=Integer.parseInt(r[2])+1;
            if(s!=null&&step<s.foes().size()){set(flags,"shrine",s.id(),step);Enemy e=shrineFoe(s,step,p);out.add(e.getName()+" comes out of the dark.");return e;}
            if(s!=null){flags.add("pp:lit:"+s.id());HeroStats.add(flags,"shrines",1);if(Ranks.active(flags))Ranks.addFaith(flags,SHRINE_FAITH);
                out.add(s.name()+" is lit again. +"+SHRINE_FAITH+" Faith. Kneel here to pray.");Vows.step(p,flags,"light",2).ifPresent(out::add);}
        }
        if(r[0].equals("scene")){
            String[] at=r[1].split("@");KingdomData.Scene s=scene(at[0]);KingdomData.Habitat h=habitat(at[1],flags);int step=Integer.parseInt(r[2])+1;
            if(s!=null&&h!=null&&!s.pick()&&step<s.foes().size()){set(flags,"scene",r[1],step);Enemy e=sceneFoe(s,h,step,p);out.add(e.getName()+" steps up.");return e;}
            if(s!=null){setCalm(flags,SCENE_WINS);if(Ascension.active(flags))Ascension.addInsight(flags,SCENE_GIFT);else Ranks.addFaith(flags,SCENE_GIFT);
                out.add((s.pick()&&at.length>2?s.wins().get(Integer.parseInt(at[2])):s.win())+" +"+SCENE_GIFT+" "+(Ascension.active(flags)?Ascension.resource(flags):"Faith")+".");if(s.helps())Vows.step(p,flags,"road",1).ifPresent(out::add);}
        }
        clear(flags);return null;
    }
    static String lose(Player p,Set<String> flags){
        clear(flags);int coins=p.getCoins()*COIN_LOSS/100;p.spendCoins(coins);p.clearStatuses();p.setHealth(Math.max(1,p.getMaxHealth()/2));
        return "You come round by the wayside, sore but whole."+(coins>0?" "+coins+" coins are gone.":"");
    }
    static List<Map<String,Object>> view(Set<String> flags,int level){
        return habitats().stream().filter(h->!Kingdoms.hiddenFrom(h.area().getKingdom(),flags)).map(h->Map.<String,Object>of("id",h.id(),"area",h.area().name(),"biome",h.biome(),"min",h.min(),"max",h.max(),"foes",h.foes(),"with",h.with()==null?Map.of():h.with(),"packs",h.foes().stream().map(n->Pack.most(h.together(n),level)).toList())).toList();
    }
    /** The scenes of every open land, or none while the road is quiet. */
    static List<Map<String,Object>> scenes(Set<String> flags){
        List<Map<String,Object>> out=new ArrayList<>();if(calm(flags)>0)return out;
        for(KingdomData.Kingdom k:KingdomData.ALL)if(k.scenes()!=null&&!Kingdoms.hiddenFrom(k.id(),flags))for(KingdomData.Scene s:k.scenes())
            {Map<String,Object> m=new LinkedHashMap<>(Map.of("id",s.id(),"title",s.title(),"where",s.where(),"art",s.art(),"foe",s.foes().get(s.foes().size()-1),"foes",s.pick()?1:s.foes().size(),"text",s.text(),"go",s.go()));
                if(s.ways()!=null){m.put("ways",s.ways());m.put("home",k.id());}m.put("names",s.foes());if(s.pick())m.put("sides",s.sides());out.add(m);}
        return out;
    }
    /** The fight under way, for the screen. */
    static Map<String,Object> now(Set<String> flags){
        String[] r=run(flags),w=looks(flags);if(r==null)return null;
        Map<String,Object> m=new LinkedHashMap<>(Map.of("on",true,"kind",r[0],"id",r[1],"step",Integer.parseInt(r[2])));if(w!=null)m.put("duellist",Map.of("type",w[0],"home",w[1]));
        String ally=ally(flags);if(ally!=null){String[] at=r[1].split("@");KingdomData.Scene s=scene(at[0]);Map<String,Object> a=new LinkedHashMap<>(Map.of("name",ally));
            if(s.ways()!=null){a.put("type",s.ways().get(Integer.parseInt(at[2])));a.put("home",home(s));}m.put("ally",a);}
        return m;
    }
}
