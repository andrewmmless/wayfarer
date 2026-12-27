import java.util.*;

/**
 * Fights met on the open map, fought where the hero stands and over in one go. Three kinds:
 *  foe:HABITAT:N      a creature or bandit of that country (experience, coins and a chance of gear; it settles qi or a prayer, but gives no
 *                     Insight or Faith by itself, so roads and each homeland's own practice stay the way to rank up);
 *  shrine:PLACE       what haunts a dark shrine, one foe after another; winning lights it for good (PathPractice).
 * Losing is mild: half health, a few coins, and you are still standing where you were.
 * Flag during a fight: wf:run:KIND:ID:STEP.
 */
final class WildFight {
    private WildFight(){}
    /** Pay beside a road fight, breath between fights, and what a loss costs, in percent. */
    static final int PAY=80,DROP=45,BREATH=20,COIN_LOSS=5;
    static final int SHRINE_FAITH=4;
    private static final String RUN="wf:run:";

    static List<KingdomData.Habitat> habitats(){List<KingdomData.Habitat> out=new ArrayList<>();for(KingdomData.Kingdom k:KingdomData.ALL)if(k.wild()!=null)out.addAll(k.wild());return out;}
    private static String[] run(Set<String> flags){return flags.stream().filter(f->f.startsWith(RUN)).findFirst().map(f->f.substring(RUN.length()).split(":")).orElse(null);}
    static boolean on(Set<String> flags){return flags.stream().anyMatch(f->f.startsWith(RUN));}
    /** A passing creature: no Insight, no Faith. */
    static boolean plain(Set<String> flags){String[] r=run(flags);return r!=null&&r[0].equals("foe");}
    static void clear(Set<String> flags){flags.removeIf(f->f.startsWith(RUN));}
    private static void set(Set<String> flags,String kind,String id,int step){clear(flags);flags.add(RUN+kind+":"+id+":"+step);}

    record Start(Enemy foe,Area area,String line){}
    static Enemy foe(String name,int level,boolean leader){
        int xp=pay(level);
        Enemy e=new Enemy(name,level,(int)(Balance.enemyHealth(level)*tough(level)),(int)((9+2*(level-1))*FIERCE),4+level,(4+level)*PAY/100,(8+level*2)*PAY/100,xp,xp);Weakness.apply(e);
        return leader?e.elite(true):e;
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
            Enemy e=foe(h.foes().get(n),clamp(p.getLevel(),h.min(),h.max()),false);set(flags,"foe",h.id(),0);
            return new Start(e,h.area(),e.getName()+" (level "+e.getLevel()+") bars your way.");
        }
        if(v[0].equals("shrine")&&v.length==2){
            KingdomData.Place s=PathPractice.place(flags,v[1]);
            CoopDungeon.require(s!=null&&s.foes()!=null,"There is no such shrine.");CoopDungeon.require(!PathPractice.lit(flags,s),"It is already lit.");
            set(flags,"shrine",s.id(),0);return new Start(shrineFoe(s,0,p),s.area(),"The candle is cold. Something moves behind the stone.");
        }
        throw new IllegalArgumentException("There is nobody to fight here.");
    }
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
        clear(flags);return null;
    }
    static String lose(Player p,Set<String> flags){
        clear(flags);int coins=p.getCoins()*COIN_LOSS/100;p.spendCoins(coins);p.clearStatuses();p.setHealth(Math.max(1,p.getMaxHealth()/2));
        return "You come round by the wayside, sore but whole."+(coins>0?" "+coins+" coins are gone.":"");
    }
    static List<Map<String,Object>> view(Set<String> flags){
        return habitats().stream().filter(h->!Kingdoms.hiddenFrom(h.area().getKingdom(),flags)).map(h->Map.<String,Object>of("id",h.id(),"biome",h.biome(),"min",h.min(),"max",h.max(),"foes",h.foes())).toList();
    }
    /** The fight under way, for the screen. */
    static Map<String,Object> now(Set<String> flags){String[] r=run(flags);return r==null?null:Map.of("on",true,"kind",r[0],"id",r[1],"step",Integer.parseInt(r[2]));}
}
