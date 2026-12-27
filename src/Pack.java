import java.util.*;

/**
 * Several foes in one fight. One stands in front and trades blows with the hero; the others circle, and after each blow
 * the next steps up, so there is always one attack to read and never two at once. Strikes hit the one in front; the last
 * blow of a chain, charged strikes and techniques sweep through all of them.
 * Each is about as tough as a lone foe, since sweeping blows count several times over; the pack pays half as much again, shared out.
 * Those waiting are kept in flags so a saved fight goes on: pk:SLOT:HEALTH:MAX:ATTACK:ELITE:NAME, with pk:size:N and pk:front:SLOT.
 */
final class Pack {
    private Pack(){}
    /** Health of each of two or three, as a share of one lone foe's; how hard each hits; what the whole pack pays; how much of a blow sweeps on. */
    static final double PAIR=1.05,TRIO=.95,BITE=.9,PAY=1.5,SWEEP=.6;
    /** A new hero meets foes one at a time, then two, then whole packs. */
    static final int PAIRS_FROM=3,TRIOS_FROM=6;
    /** How long after one falls the next strikes, and what of the fight's memory it leaves alone. */
    static final long STEP=1500;
    static final List<String> CARRY=List.of("rt:cd:","rt:ult:","rt:potion:","rt:swing:","rt:dodge:","rt:art","rt:cin","rt:wild");
    record Member(int slot,int health,int max,int attack,boolean elite,String name){
        String flag(){return "pk:"+slot+":"+health+":"+max+":"+attack+":"+elite+":"+name;}
    }
    static int size(Set<String> flags){return number(flags,"pk:size:",1);}
    static int front(Set<String> flags){return number(flags,"pk:front:",0);}
    private static int number(Set<String> flags,String p,int none){return flags.stream().filter(f->f.startsWith(p)).mapToInt(f->Integer.parseInt(f.substring(p.length()))).findFirst().orElse(none);}
    private static void set(Set<String> flags,String p,int v){flags.removeIf(f->f.startsWith(p));flags.add(p+v);}
    static void clear(Set<String> flags){flags.removeIf(f->f.startsWith("pk:"));}
    /** Those not in front, in the order they will step up. */
    static List<Member> waiting(Set<String> flags){
        int front=front(flags),n=size(flags);List<Member> out=new ArrayList<>();
        for(String f:flags)if(f.matches("pk:\\d:.*")){String[] w=f.split(":",7);out.add(new Member(Integer.parseInt(w[1]),Integer.parseInt(w[2]),Integer.parseInt(w[3]),Integer.parseInt(w[4]),Boolean.parseBoolean(w[5]),w[6]));}
        out.sort(Comparator.comparingInt(m->Math.floorMod(m.slot()-front-1,n)));return out;
    }
    static boolean on(Set<String> flags){return size(flags)>1;}
    static int most(int wanted,int level){return level<PAIRS_FROM?1:level<TRIOS_FROM?Math.min(2,wanted):Math.min(3,wanted);}
    static double tough(int size){return size>=3?TRIO:size==2?PAIR:1;}
    /** One member's share of what a lone foe pays. */
    static int share(int pay,int size){return size<2?pay:Math.max(1,(int)Math.round(pay*PAY/size));}

    /** On a named road the second and the last fight before the guardian are against several, where its foes are the kind that keep company. */
    static boolean onRoad(int room){return room==1||room==3;}
    static final double ROAD_PAIR=.85,ROAD_TRIO=.7;
    private static Enemy road(String name,int level,int health,int attack,int size){
        int xp=share(Balance.enemyXp(level),size);Enemy e=new Enemy(name,level,health,attack,4+level,share(4+level,size),share(8+level*2,size),xp,xp);Weakness.apply(e);return e;
    }
    /** The same road foe, but with company; alone if it is a loner or the hero is new. */
    static Enemy company(Set<String> flags,Enemy one,int heroLevel){
        KingdomData.Habitat home=WildFight.habitats().stream().max(Comparator.comparingInt(h->h.together(one.getName()))).orElseThrow();
        int n=most(home.together(one.getName()),heroLevel);if(n<2)return one;
        List<Enemy> all=new ArrayList<>();for(String who:home.company(one.getName(),n))all.add(road(who,one.getLevel(),Math.max(1,(int)(one.getMaxHealth()*(n==2?ROAD_PAIR:ROAD_TRIO))),(int)Math.round(one.getAttackPower()*BITE),n));
        return begin(flags,all);
    }
    /** The three who storm a barricade together. Weaker than other road foes, and paid like any three. */
    static final double SIEGE=.6;
    static Enemy siege(Set<String> flags,List<Enemy> three){
        return begin(flags,three.stream().map(e->road(e.getName(),e.getLevel(),Math.max(1,(int)(e.getMaxHealth()*SIEGE)),(int)Math.round(e.getAttackPower()*BITE),three.size())).toList());
    }
    /** Sets the pack out; the first steps up at once and is returned. */
    static Enemy begin(Set<String> flags,List<Enemy> foes){
        clear(flags);if(foes.size()<2)return foes.get(0);
        set(flags,"pk:size:",foes.size());set(flags,"pk:front:",0);
        for(int i=1;i<foes.size();i++)flags.add(of(i,foes.get(i)).flag());
        return foes.get(0);
    }
    private static Member of(int slot,Enemy e){return new Member(slot,e.getHealth(),e.getMaxHealth(),e.getAttackPower(),e.isElite(),e.getName());}
    private static Enemy raise(Set<String> flags,Member m,int level){
        Enemy e=WildFight.on(flags)?WildFight.member(m.name(),level,m.max(),m.attack(),size(flags)):road(m.name(),level,m.max(),m.attack(),size(flags));if(m.elite())e.elite(false);e.restoreHealth(m.health());return e;
    }
    /** The next one steps up. now goes back to circling, or is left out if it has fallen. Null when nobody is waiting. */
    static Enemy step(Set<String> flags,Enemy now,boolean gone){
        List<Member> w=waiting(flags);if(w.isEmpty())return null;Member m=w.get(0);
        if(!gone&&!now.isDead())flags.add(of(front(flags),now).flag());
        flags.remove(m.flag());set(flags,"pk:front:",m.slot());
        return raise(flags,m,now.getLevel());
    }
    /** A foe takes its turn at the back only when nothing is under way: not stunned or marked, and not winding up a heavy blow. */
    static boolean turns(Set<String> flags,Enemy now,int round){
        if(waiting(flags).isEmpty()||now.isDead()||BreakSystem.down(flags)||!now.snapshotStatuses().isEmpty()||now.move(round)==Enemy.Move.HEAVY)return false;
        Member m=waiting(flags).get(0);return raise(flags,m,now.getLevel()).move(round)!=Enemy.Move.HEAVY; // nobody arrives in the middle of a wind-up
    }
    /** A sweeping blow reaches the others too. Returns those it felled. */
    static List<Enemy> sweep(Set<String> flags,int level,int dealt){
        List<Enemy> fallen=new ArrayList<>();int hit=(int)Math.round(dealt*SWEEP);if(hit<1)return fallen;
        for(Member m:waiting(flags)){flags.remove(m.flag());int left=Math.max(0,m.health()-hit);
            if(left==0)fallen.add(raise(flags,m,level));else flags.add(new Member(m.slot(),left,m.max(),m.attack(),m.elite(),m.name()).flag());}
        return fallen;
    }
    /** "Goblin" when all are alike, else each by name. */
    static String names(Set<String> flags,Enemy front){Set<String> all=new LinkedHashSet<>(List.of(front.getName()));for(Member m:waiting(flags))all.add(m.name());return String.join(", ",all);}
    static Map<String,Object> view(Set<String> flags){
        if(!on(flags))return null;
        return Map.of("size",size(flags),"front",front(flags),"others",waiting(flags).stream().map(m->Map.of("slot",m.slot(),"name",m.name(),"health",m.health(),"maxHealth",m.max(),"elite",m.elite())).toList());
    }
}
