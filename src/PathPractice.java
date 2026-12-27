import java.util.*;

/**
 * How a hero grows without fighting, in their homeland's own way (top of docs/POWER_SYSTEM.md). The Nine Peaks sit and move qi through
 * the body; Cindergard prays at shrines. The game played is the client's, and how well it went comes back as 0 to 100: a poor round is
 * worth less but never harms. Afterwards it must settle, and only won fights settle it, so sitting and fighting feed each other and
 * neither can be farmed alone.
 * Flags: pp:on:PLACE:MILLIS while it runs, pp:unsettled:WINS, pp:last:PLACE, pp:been:PLACE, pp:lit:PLACE (a shrine won back).
 */
final class PathPractice {
    private PathPractice(){}
    /** The quickest an honest round can be, and the wins before the next. */
    static final int LEAST_MS=8000,WINS=3;
    static final int CLEAR=85,STEADY=50,FIRST_GIFT=3;
    /** Experience in fights' worth for a perfect round: on open ground, and at a marked place. */
    static final double OPEN_FIGHTS=1.6,PLACE_FIGHTS=2.6;
    private static final String OPEN="open",MERIDIANS="meridians";

    static KingdomData.Practice of(Set<String> flags){return Kingdoms.origin(flags).practice();}
    private static String text(Set<String> flags,String key){String p="pp:"+key+":";return flags.stream().filter(f->f.startsWith(p)).map(f->f.substring(p.length())).findFirst().orElse(null);}
    private static void put(Set<String> flags,String key,Object v){flags.removeIf(f->f.startsWith("pp:"+key+":"));if(v!=null)flags.add("pp:"+key+":"+v);}
    static int unsettled(Set<String> flags){String n=text(flags,"unsettled");return n==null?0:Integer.parseInt(n);}
    static KingdomData.Place place(Set<String> flags,String id){
        KingdomData.Practice p=of(flags);
        return p==null?null:p.places().stream().filter(x->x.id().equals(id)).findFirst().orElse(null);
    }
    static boolean lit(Set<String> flags,KingdomData.Place p){return p.foes()==null||p.foes().isEmpty()||flags.contains("pp:lit:"+p.id());}

    /** Sit down or kneel. value: a marked place, or empty for the ground you stand on. */
    static String start(String value,Player p,Set<String> flags,long now){
        KingdomData.Practice pr=of(flags);
        CoopDungeon.require(pr!=null,"Your homeland has no such practice.");
        CoopDungeon.require(!p.isDead(),"Rest first.");
        if(MERIDIANS.equals(value)){ // before a breakthrough: a longer round that wears the trial down
            CoopDungeon.require(pr.kind().equals("qi")&&Ascension.ready(p,flags),"Your meridians open only when you stand ready at a wall.");
            CoopDungeon.require(Ascension.opened(flags)<0,"Your meridians are open. Face what waits.");
            put(flags,"on",MERIDIANS+":"+now);return "You draw the qi deeper than you ever have.";
        }
        CoopDungeon.require(unsettled(flags)==0,pr.unsettled()+" Win "+wins(unsettled(flags))+" first.");
        String at=value==null||value.isBlank()?OPEN:value;
        if(at.equals(OPEN))CoopDungeon.require(pr.anywhere(),"Find a "+pr.place()+" first.");
        else{
            KingdomData.Place place=place(flags,at);
            CoopDungeon.require(place!=null,"There is no such place.");
            CoopDungeon.require(lit(flags,place),"It is still dark. Drive out what haunts it first.");
            CoopDungeon.require(!at.equals(text(flags,"last")),pr.spent());
        }
        put(flags,"on",at+":"+now);return pr.begin();
    }
    /** Gets up again. score: how well it went, 0 to 100. */
    static List<String> finish(String score,Player p,Set<String> flags,long now){
        KingdomData.Practice pr=of(flags);String on=text(flags,"on");
        CoopDungeon.require(pr!=null&&on!=null,"You have not begun.");
        CoopDungeon.require(score!=null&&score.matches("\\d{1,3}")&&Integer.parseInt(score)<=100,"That is no way to sit.");
        int cut=on.lastIndexOf(':');String at=on.substring(0,cut);
        CoopDungeon.require(now-Long.parseLong(on.substring(cut+1))>=LEAST_MS,"Too soon. Take your time.");
        put(flags,"on",null);
        if(at.equals(MERIDIANS)){Ascension.open(flags,Integer.parseInt(score));int w=Ascension.weaker(flags);return List.of("Your meridians stand open. "+(w>0?"What waits inside you is "+w+"% weaker.":"What waits inside you barely noticed."));}
        int s=Integer.parseInt(score);KingdomData.Place place=place(flags,at);
        int level=place==null?p.getLevel():Math.min(p.getLevel(),place.area().getMaxLevel());
        int xp=(int)Math.round(Balance.enemyXp(level)*(place==null?OPEN_FIGHTS:PLACE_FIGHTS)*(.4+.6*s/100));
        int gift=(s>=STEADY?1:0)+(place!=null?1:0)+(place!=null&&s>=CLEAR?1:0);
        boolean first=place!=null&&flags.add("pp:been:"+at);if(first)gift+=FIRST_GIFT;
        int before=p.getLevel();p.gainXp(xp);
        if(gift>0){if(Ascension.active(flags))Ascension.addInsight(flags,gift);else Ranks.addFaith(flags,gift);}
        put(flags,"unsettled",WINS);put(flags,"last",place==null?null:at);HeroStats.add(flags,"practised",1);
        List<String> out=new ArrayList<>();
        out.add((s>=CLEAR?pr.clear():s>=STEADY?pr.steady():pr.poor())+" +"+xp+" XP"+(gift>0?", +"+gift+" "+(Ascension.active(flags)?Ascension.resource(flags):"Faith"):"")+"."+(p.getLevel()>before?" Level "+p.getLevel()+"!":""));
        if(first)out.add(place.name()+": "+place.text());
        return out;
    }
    /** Any real win settles you a little. Returns a line when you are ready again. */
    static Optional<String> afterVictory(Set<String> flags){
        int n=unsettled(flags);if(n==0)return Optional.empty();
        put(flags,"unsettled",n==1?null:n-1);
        return n==1&&of(flags)!=null?Optional.of(of(flags).ready()):Optional.empty();
    }
    private static String wins(int n){return n==1?"one fight":n==2?"two fights":n==3?"three fights":n+" fights";}

    static Map<String,Object> view(Set<String> flags){
        KingdomData.Practice pr=of(flags);if(pr==null)return null;
        String last=text(flags,"last");Map<String,Object> m=new LinkedHashMap<>();
        m.put("kind",pr.kind());m.put("place",pr.place());m.put("verb",pr.verb());m.put("anywhere",pr.anywhere());m.put("wins",unsettled(flags));m.put("unsettled",pr.unsettled());
        m.put("places",pr.places().stream().filter(p->!Kingdoms.hiddenFrom(p.area().getKingdom(),flags)).map(p->Map.of("id",p.id(),"name",p.name(),"at",p.at(),"level",p.area().getMinLevel(),"top",p.area().getMaxLevel(),
            "text",p.text(),"lit",lit(flags,p),"been",flags.contains("pp:been:"+p.id()),"last",p.id().equals(last))).toList());
        return m;
    }
}
