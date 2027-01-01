import java.util.*;

/**
 * The creature journal: every foe on the roads of each kingdom you know, whether you have met it, how often you have beaten
 * it and what it fears. Kept in the save as "beast:&lt;name&gt;:&lt;wins&gt;", only for names listed here, so it stays small.
 * It pays nothing. Saves from before the journal count each cleared road's guardian as beaten once.
 */
final class Journal {
    private Journal(){}
    private static final String PREFIX="beast:";
    private record Foe(String name,boolean boss,int route){}
    /** Foes by region: the common ones, then each road's guardian, then any cave's. */
    private static final Map<Area,List<Foe>> ALL=build();
    private static final Set<String> NAMES=new HashSet<>();
    static{ALL.values().forEach(l->l.forEach(f->NAMES.add(f.name())));}
    private static Map<Area,List<Foe>> build(){
        Map<Area,List<Foe>> all=new LinkedHashMap<>();
        for(Campaign.Region r:Campaign.REGIONS){
            Map<String,Foe> foes=new LinkedHashMap<>();
            for(String n:r.enemies())foes.putIfAbsent(n,new Foe(n,false,-1));
            for(SubArea s:SubArea.ALL)if(s.area()==r.area())foes.put(s.guardian(),new Foe(s.guardian(),true,s.index()));
            for(Caves.Cave c:Caves.ALL)if(SubArea.get(c.route()).area()==r.area())foes.putIfAbsent(c.guardian(),new Foe(c.guardian(),true,-1));
            all.put(r.area(),List.copyOf(foes.values()));
        }
        return all;
    }
    private static int wins(Set<String> flags,String name){String p=PREFIX+name+":";return flags.stream().filter(f->f.startsWith(p)).mapToInt(f->Integer.parseInt(f.substring(p.length()))).findFirst().orElse(-1);}
    private static void put(Set<String> flags,String name,int n){String p=PREFIX+name+":";flags.removeIf(f->f.startsWith(p));flags.add(p+n);}
    static void meet(Set<String> flags,String name){if(NAMES.contains(name)&&wins(flags,name)<0)put(flags,name,0);}
    static boolean knows(String name){return NAMES.contains(name);}
    private static long best(Set<String> flags,String name){String p="best:"+name+":";return flags.stream().filter(f->f.startsWith(p)).mapToLong(f->Long.parseLong(f.substring(p.length()))).findFirst().orElse(0);}
    /** Keep the quickest win and whether any win was untouched. True when this beat an earlier time. */
    static boolean record(Set<String> flags,String name,long seconds,boolean untouched){
        if(untouched)flags.add("clean:"+name);
        long was=best(flags,name);
        if(was==0||seconds<was){String p="best:"+name+":";flags.removeIf(f->f.startsWith(p));flags.add(p+seconds);}
        return was>0&&seconds<was;
    }
    static void beat(Set<String> flags,String name){if(NAMES.contains(name))put(flags,name,Math.min(9999,Math.max(0,wins(flags,name))+1));}

    static List<Map<String,Object>> view(Set<String> flags,Set<String> cleared){
        String home=Kingdoms.origin(flags).id();List<Map<String,Object>> out=new ArrayList<>();
        ALL.forEach((area,foes)->{
            if(Kingdoms.hiddenFrom(area.getKingdom(),flags))return;
            List<Map<String,Object>> list=new ArrayList<>();
            for(Foe f:foes){
                int n=wins(flags,f.name());if(n<1&&f.route()>=0&&SubArea.get(f.route()).complete(flags,cleared))n=1;
                Enemy e=new Enemy(f.name(),area.getMinLevel(),1,1,0,0,0,0,0);Weakness.apply(e);
                Map<String,Object> m=new LinkedHashMap<>();m.put("name",f.name());m.put("boss",f.boss());m.put("met",n>=0);m.put("wins",Math.max(0,n));
                m.put("weak",Weakness.weakTo(e));m.put("resists",Weakness.resists(e));m.put("family",Families.of(f.name()));m.put("lesson",f.boss()?BossPattern.lesson(f.name()):"");m.put("best",best(flags,f.name()));m.put("clean",flags.contains("clean:"+f.name()));list.add(m);
            }
            out.add(Map.of("id",area.name(),"name",area.getDisplayName(),"kingdom",area.getKingdom(),"home",area.getKingdom().equals(home),"foes",list));
        });
        out.sort(Comparator.comparing(m->!(Boolean)m.get("home")));
        return out;
    }
}
