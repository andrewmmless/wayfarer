import java.util.*;

/**
 * Cindergard's way to rank (top of docs/POWER_SYSTEM.md): one vow at a time, sworn once any shrine is lit, kept wherever you happen to be,
 * and dropped for nothing. Kept vows and Faith make a knight; level only opens the door (Ranks).
 * Flags: vow:now:ID:PROGRESS:POTIONS (potions drunk in fights when it last moved), vow:kept:N.
 */
final class Vows {
    private Vows(){}
    record Vow(String id,String name,String text,int goal){}
    static final List<Vow> ALL=List.of(
        new Vow("sober","Vow of the Plain Cup","Win three fights without drinking a potion.",3),
        new Vow("stand","Vow of the Wall","End three won fights with at least half your health.",3),
        new Vow("light","Vow of the Lamp","Win back a dark shrine, or pray twice.",2),
        new Vow("road","Vow of the Open Hand","Help two strangers you meet on the road.",2),
        new Vow("lance","Vow of the Lance","Bring down an elite or a guardian.",1));
    static final int FAITH=6;

    static Vow find(String id){return ALL.stream().filter(v->v.id().equals(id)).findFirst().orElse(null);}
    static int kept(Set<String> flags){return flags.stream().filter(f->f.startsWith("vow:kept:")).mapToInt(f->Integer.parseInt(f.substring(9))).max().orElse(0);}
    private static String[] now(Set<String> flags){return flags.stream().filter(f->f.startsWith("vow:now:")).findFirst().map(f->f.substring(8).split(":")).orElse(null);}
    private static void set(Set<String> flags,String id,int progress){flags.removeIf(f->f.startsWith("vow:now:"));if(id!=null)flags.add("vow:now:"+id+":"+progress+":"+HeroStats.get(flags,"potions"));}
    static boolean open(Set<String> flags){return Ranks.active(flags)&&flags.stream().anyMatch(f->f.startsWith("pp:lit:"));}
    /** Three to choose from; they turn as vows are kept, so the same one is never the only way. */
    static List<Vow> offered(Set<String> flags){int k=kept(flags);return List.of(ALL.get(k%5),ALL.get((k+1)%5),ALL.get((k+3)%5));}

    static String swear(Set<String> flags,String id){
        CoopDungeon.require(Ranks.active(flags),"Your homeland swears no vows.");
        CoopDungeon.require(open(flags),"Win back a dark shrine first. Vows are sworn before a lit flame.");
        if("drop".equals(id)){CoopDungeon.require(now(flags)!=null,"You hold no vow.");set(flags,null,0);return "You let the vow go. Nobody thinks less of you.";}
        Vow v=offered(flags).stream().filter(x->x.id().equals(id)).findFirst().orElse(null);
        CoopDungeon.require(v!=null,"That vow is not offered now.");
        CoopDungeon.require(now(flags)==null,"You already hold a vow. Keep it or let it go first.");
        set(flags,v.id(),0);return v.name()+". "+v.text();
    }
    static Optional<String> afterVictory(Player p,Set<String> flags,boolean mighty){
        String[] n=now(flags);if(n==null)return Optional.empty();
        return switch(n[0]){
            case "sober" -> {if(HeroStats.get(flags,"potions")>Long.parseLong(n[2])){set(flags,"sober",0);yield Optional.of("You drank. The Vow of the Plain Cup begins again.");}yield step(p,flags,"sober",1);}
            case "stand" -> p.getHealth()*2>=p.getMaxHealth()?step(p,flags,"stand",1):Optional.empty();
            case "lance" -> mighty?step(p,flags,"lance",1):Optional.empty();
            default -> Optional.empty();};
    }
    static Optional<String> step(Player p,Set<String> flags,String id,int by){
        String[] n=now(flags);if(n==null||!n[0].equals(id))return Optional.empty();
        Vow v=find(id);int at=Integer.parseInt(n[1])+by;
        if(at<v.goal()){set(flags,id,at);return Optional.of(v.name()+": "+at+" of "+v.goal()+".");}
        int k=kept(flags)+1,xp=Balance.enemyXp(p.getLevel());set(flags,null,0);flags.removeIf(f->f.startsWith("vow:kept:"));flags.add("vow:kept:"+k);
        p.gainXp(xp);Ranks.addFaith(flags,FAITH);
        return Optional.of(v.name()+" is kept. +"+xp+" XP, +"+FAITH+" Faith. Vows kept: "+k+".");
    }
    static Map<String,Object> view(Set<String> flags){
        String[] n=now(flags);Map<String,Object> m=new LinkedHashMap<>();m.put("open",open(flags));m.put("kept",kept(flags));
        m.put("now",n==null?null:Map.of("id",n[0],"name",find(n[0]).name(),"text",find(n[0]).text(),"at",Integer.parseInt(n[1]),"goal",find(n[0]).goal()));
        m.put("offered",offered(flags).stream().map(v->Map.of("id",v.id(),"name",v.name(),"text",v.text())).toList());return m;
    }
}
