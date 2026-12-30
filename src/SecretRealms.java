import java.util.*;

/**
 * Secret realms: three foes in a row under one rule that changes how you fight. Each homeland has three, found by clearing roads.
 * CANDLE burns down while you fight; GLASS starts you on less than half health with no draughts; THRONES lets you pick the order, and each win helps the rest.
 * Foes keep the level of the road they lie behind. Losing costs nothing, and the first finish pays coins, never power.
 * Flags: "realm:run:id:step:order:deadline" during a run (deadline in ms, 0 when nothing burns) and "realm:done:id".
 */
final class SecretRealms {
    private SecretRealms(){}
    static final int ID=280,ROUNDS=3;
    enum Kind {
        CANDLE("Beat all three before the candle burns out. It never waits, not even between foes."),
        GLASS("You go in with less than half your health and no draughts. Every blow you take counts."),
        THRONES("Choose the order. Each keeper you beat gives you something for the fights that are left.");
        final String rule;Kind(String rule){this.rule=rule;}
    }
    static final int CANDLE_SECONDS=100;
    static final double GLASS_HERO=.4;
    static final List<String> GIFTS=List.of("Heals you fully","The rest have a third less health","The rest hit a third softer");
    /** tough and fierce scale the foes; both were tuned with bots in SecretRealmsTest. */
    record Realm(String id,String name,int route,Kind kind,double tough,double fierce,List<String> foes,String intro,String ending){
        int level(){return SubArea.get(route).maxLevel();}
        int coins(){return 100+4*level();}
        /** What burns down in a candle realm: the Nine Peaks use incense. */
        String fuse(){return kind!=Kind.CANDLE?"":id.equals("incense")?"incense":"candle";}
        String rule(){return kind.rule.replace("candle",kind==Kind.CANDLE?fuse():"candle");}
    }
    static final List<Realm> ALL=List.of(
        new Realm("lamplighter","The Lamplighter's Stair",2,Kind.CANDLE,3.2,3,List.of("Bandit Scout","Wild Boar","Alpha Wolf"),
            "A stair behind the grove's oldest oak. One candle stands on the first step, already lit.","You pinch the candle out yourself, at the top, with wax to spare."),
        new Realm("glasshouse","The Glasshouse",6,Kind.GLASS,1.5,1.7,List.of("Wraith","Dark Cultist","Skeleton Knight"),
            "A royal garden under cracked panes. Step in, and you feel yourself grow thin as glass.","A single pane falls. You walk out whole, and it does not."),
        new Realm("crowns","The Three Empty Thrones",10,Kind.THRONES,3.2,3.6,List.of("Frost Elemental","Ancient Guardian","Shadow Knight"),
            "Three thrones face each other in the dark. Each keeper guards one gift and will not share it.","Three empty thrones, and nobody left to argue over them."),
        new Realm("incense","The Hall of One Incense Stick",14,Kind.CANDLE,3.4,3,List.of("Black Wind Archer","Bamboo Boar","Stone Guardian Lion"),
            "A test the valley elders used to set: finish before the incense does. A stick is already smoking.","The last of the ash falls as you bow. An elder would have grumbled, and passed you."),
        new Realm("paper","The Paper Pavilion",18,Kind.GLASS,1.8,1.8,List.of("Moon Assassin","Lotus Thrall","Sword Puppet"),
            "Walls of paper, floors of paper. Step inside and your own arm looks folded.","The pavilion folds itself flat behind you, small enough for a sleeve."),
        new Realm("seats","The Seats of Three Masters",22,Kind.THRONES,3.2,3.7,List.of("Cloud Spirit","Palace Sentinel","Demon Tiger"),
            "Three stone seats, worn smooth. Each master left a keeper, and each keeper one gift.","The three seats are only stone now. You sit in one for a while.")
    );
    static Realm of(String id){return ALL.stream().filter(r->r.id().equals(id)).findFirst().orElse(null);}
    static boolean open(Realm r,Set<String> flags,Set<String> cleared){return Kingdoms.from(flags,SubArea.get(r.route()).area().getKingdom())&&SubArea.get(r.route()).complete(flags,cleared);}
    private static String[] run(Set<String> flags){return flags.stream().filter(f->f.startsWith("realm:run:")).findFirst().map(f->f.substring(10).split(":")).orElse(null);}
    private static void run(Set<String> flags,String id,int step,String order,long deadline){end(flags);flags.add("realm:run:"+id+":"+step+":"+order+":"+deadline);}
    private static void end(Set<String> flags){flags.removeIf(f->f.startsWith("realm:run:"));}
    static boolean running(Set<String> flags){return run(flags)!=null;}
    /** True once the candle is out. */
    static boolean burnt(Set<String> flags,long now){String[] r=run(flags);return r!=null&&!r[3].equals("0")&&now>=Long.parseLong(r[3]);}

    private static Enemy foe(Realm r,int step,String order){
        int which=order.charAt(step)-'0',level=r.level();boolean last=step==ROUNDS-1;
        double health=1,attack=1;
        switch(r.kind()){
            case CANDLE -> {health=1+.15*step;attack=1+.08*step;}
            case GLASS -> {health=1+.2*step;attack=1+.1*step;}
            case THRONES -> { // the mender hits hardest, the smith is toughest, the warden is a little of both
                health=new double[]{.85,1.2,1}[which];attack=new double[]{1.12,.9,1}[which];
                String beaten=order.substring(0,step);if(beaten.contains("1"))health*=.67;if(beaten.contains("2"))attack*=.67;
            }
        }
        Enemy e=new Enemy(r.foes().get(which),level,(int)(Balance.enemyHealth(level)*health*r.tough()),(int)((9+2*(level-1))*attack*r.fierce()),4+level,0,0,0,0);
        Weakness.apply(e);return last?e.asBoss():e;
    }
    /** value is the realm's id, and for thrones ":" and the order, such as "crowns:201". Checks everything before anything changes. */
    static Realm choose(String value,Set<String> flags,Set<String> cleared){
        Realm r=of(value.split(":",2)[0]);CoopDungeon.require(r!=null,"There is no such place.");
        CoopDungeon.require(open(r,flags,cleared),"The way is hidden. Clear "+SubArea.get(r.route()).name()+" in your homeland first.");
        order(r,value);return r;
    }
    private static String order(Realm r,String value){
        if(r.kind()!=Kind.THRONES)return "012";
        String[] p=value.split(":",2);CoopDungeon.require(p.length==2&&Set.of("012","021","102","120","201","210").contains(p[1]),"Choose which keeper to face first, second and last.");return p[1];
    }
    /** The caller has already noted what to give back. */
    static Enemy start(Realm r,String value,Player p,Set<String> flags,long now){
        String order=order(r,value);run(flags,r.id(),0,order,r.kind()==Kind.CANDLE?now+CANDLE_SECONDS*1000L:0);
        p.clearStatuses();p.setResource(p.getMaxResource());p.setPotions(r.kind()==Kind.GLASS?0:1);
        p.setHealth(r.kind()==Kind.GLASS?Math.max(1,(int)(p.getMaxHealth()*GLASS_HERO)):p.getMaxHealth());
        return foe(r,0,order);
    }
    /** After a win: the next foe, or null once the third is down. */
    static Enemy next(Player p,Set<String> flags){
        String[] was=run(flags);Realm r=of(was[0]);int step=Integer.parseInt(was[1])+1;
        if(step>=ROUNDS)return null;
        run(flags,r.id(),step,was[2],Long.parseLong(was[3]));p.clearStatuses();
        double breath=switch(r.kind()){case CANDLE->.2;case GLASS->0;case THRONES->was[2].charAt(step-1)=='0'?1:.1;};
        p.setHealth(Math.min(p.getMaxHealth(),p.getHealth()+(int)Math.round(p.getMaxHealth()*breath)));
        p.setResource(Math.min(p.getMaxResource(),p.getResource()+p.getMaxResource()/3));
        return foe(r,step,was[2]);
    }
    static String line(Set<String> flags,String foe){
        String[] r=run(flags);int step=Integer.parseInt(r[1]);
        return (of(r[0]).kind()==Kind.THRONES&&step>0?GIFTS.get(r[2].charAt(step-1)-'0')+". ":"")+(step+1)+" of "+ROUNDS+": "+foe+".";
    }
    static String finish(Player p,Set<String> flags,boolean won,long now){
        Realm r=of(run(flags)[0]);boolean dark=burnt(flags,now);end(flags);
        if(!won)return (dark?"The "+r.fuse()+" burns out, and you are standing outside again.":r.name()+" puts you gently back outside.")+" Nothing was lost.";
        boolean first=flags.add("realm:done:"+r.id());
        if(first){p.addCoins(r.coins());HeroStats.add(flags,"realms",1);}
        return r.ending()+(first?" +"+r.coins()+" coins.":"");
    }
    static List<Map<String,Object>> view(Set<String> flags,Set<String> cleared){
        return ALL.stream().filter(r->Kingdoms.from(flags,SubArea.get(r.route()).area().getKingdom())).map(r->{Map<String,Object> m=new LinkedHashMap<>();
            m.put("id",r.id());m.put("name",r.name());m.put("kind",r.kind());m.put("rule",r.rule());m.put("intro",r.intro());m.put("level",r.level());
            m.put("open",open(r,flags,cleared));m.put("road",SubArea.get(r.route()).name());m.put("done",flags.contains("realm:done:"+r.id()));m.put("coins",r.coins());
            m.put("foes",r.foes());m.put("gifts",r.kind()==Kind.THRONES?GIFTS:List.of());return m;}).toList();
    }
    /** The run under way: which foe, and how much candle is left. */
    static Map<String,Object> now(Set<String> flags,long now){
        String[] r=run(flags);if(r==null)return Map.of("on",false);
        Realm at=of(r[0]);long end=Long.parseLong(r[3]);
        return Map.of("on",true,"fuse",at.fuse(),"name",at.name(),"step",Integer.parseInt(r[1])+1,"rounds",ROUNDS,"left",end==0?-1:Math.max(0,end-now),"full",CANDLE_SECONDS*1000L);
    }
}
