import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Presses every command the game knows, in any order, with values the game itself shows. A refused press is fine; a crash is not,
 * and after every press the hero must still make sense, draw a screen and survive a save. New commands are picked up from the source.
 */
class RandomButtonsTest {
    private static final int STEPS=Integer.getInteger("buttons.steps",250);
    private static final Map<String,Integer> took=new java.util.concurrent.ConcurrentSkipListMap<>();
    @org.junit.jupiter.api.AfterAll static void tell()throws Exception{List<String> never=commands();never.removeAll(took.keySet());System.out.println("Buttons pressed: "+took+"\nNever accepted: "+never);}
    private static List<String> commands()throws Exception{
        String src=Files.readString(Path.of("src/GameSession.java"));int from=src.indexOf("private void apply(String action");Set<String> out=new TreeSet<>();
        Matcher m=Pattern.compile("case ((?:\"[a-z_]+\",?)+) ->").matcher(src.substring(from));while(m.find())for(String s:m.group(1).split(","))out.add(s.replace("\"",""));
        out.remove("origin");return new ArrayList<>(out);
    }
    /** Values that are fixed words rather than something the game lists. */
    private static final Map<String,List<String>> HINTS=Map.ofEntries(Map.entry("yard",List.of("post","spar")),Map.entry("ferry",List.of("gullharbour","saltreach")),Map.entry("fit",List.of("keen","heavy","needle")),Map.entry("fight_style",List.of("plain","full")),
        Map.entry("road_choice",List.of("rescue","scout")),Map.entry("rite",List.of("","blessing","valour")),Map.entry("pet",List.of("dog","cat","none")),Map.entry("order",Ranks.ORDERS),Map.entry("buy_mount",List.of("","horse")),
        Map.entry("combat",List.of("ATTACK","DEFEND","POTION","RUN")),Map.entry("beast",List.of("wolf","hawk","bear")),Map.entry("beast_order",List.of("attack","guard","fetch")),Map.entry("watchfire",List.of("start:0","start:1","start:2","place:0","place:1","place:2","place:3","place:5","place:6","place:8","place:9","place:11","place:13","place:16","place:18","place:20","place:24")),Map.entry("oath",CinderArts.OATHS),Map.entry("story_choice",List.of("reveal","protect")),Map.entry("home_buy",List.of("door:a|b|Emberwick","door:c|d|Cloud Gate")),Map.entry("home_plant",List.of("0:HERBS","1:HERBS","0:FLOWERS","1:FLOWERS")),Map.entry("home_harvest",List.of("0","1")),
        Map.entry("event",List.of("trap:disarm","honey:take","calf:help","trap:leave","sentry:spar")),Map.entry("realm",List.of("lamplighter","glasshouse","crowns:120","crowns","incense","paper","seats:201")),Map.entry("errand",List.of("FORAGING:market","MINING:help","FISHING:scout")),Map.entry("errand_hear",List.of("FORAGING","MINING","FISHING")),Map.entry("festival_claim",List.of("")),Map.entry("breakthrough",List.of("")),
        Map.entry("vow",List.of("sober","stand","light","road","lance","drop")),Map.entry("knight",List.of("")),
        Map.entry("practice",List.of("","old-pine","mist-pool","edda","woodcutters")),Map.entry("practice_done",List.of("40","100")),Map.entry("wild",List.of("foe:forest:0","foe:cloudfoot:1","foe:estates:2","scene:wagon:forest","scene:challenger:cloudfoot","shrine:edda","shrine:woodcutters")),
        Map.entry("travel",List.of("cindergard","ninepeaks","wilds")),
        Map.entry("gift",List.of("INN:HEARTY","SHOP:KEEN","FRIEND:CALM")),Map.entry("eat",List.of("HEARTY","KEEN","CALM")),Map.entry("claim",List.of("first_steps")));
    private static void ids(Object o,List<String> out){
        if(o instanceof Map<?,?> m)m.forEach((k,v)->{if((k.equals("id")||k.equals("name")||k.equals("area"))&&v!=null)out.add(v.toString());ids(v,out);});else if(o instanceof Collection<?> c)c.forEach(x->ids(x,out));
        else if(o instanceof Equipment e)out.add(e.id());
    }
    private static String value(String action,List<String> pool,List<String> ids,Random r){
        List<String> hint=HINTS.get(action);String id=ids.get(r.nextInt(ids.size())),n=""+r.nextInt(r.nextInt(4)==0?40:4);
        return switch(r.nextInt(hint==null?8:12)){case 0,1,2->id;case 3->id+":"+n;case 4->id+":"+ids.get(r.nextInt(ids.size()));case 5->n;case 6->Gathering.values()[r.nextInt(3)]+":"+r.nextInt(3);case 7->pool.get(r.nextInt(pool.size()));default->hint.get(r.nextInt(hint.size()));};
    }
    private static void words(Object o,List<String> out){
        if(o instanceof Map<?,?> m)m.forEach((k,v)->{out.add(k.toString());words(v,out);});else if(o instanceof Collection<?> c)c.forEach(x->words(x,out));
        else if(o instanceof String s){if(s.length()<60)out.add(s);}else if(o instanceof Number||o instanceof Enum<?>)out.add(o.toString());
    }
    private static void press(String land,PlayerClass type,long seed)throws Exception{
        Random r=new Random(seed);long[] now={1_770_000_000_000L+seed*86_400_000L};List<String> all=commands(),trail=new ArrayList<>();
        GameSession g=new GameSession(type.create("B"),new Random(seed));g.chooseHomeland(land);
        Set<String> flags=new HashSet<>(g.snapshot().claimed());int level=new int[]{1,12,30,45}[(int)(seed%4)];
        g.player().setLevel(level);g.player().setCoins(20000);g.player().setPotions(5);
        for(var x:Kingdoms.origin(flags).routes()){SubArea a=SubArea.get(x.index());if(a.minLevel()<level)flags.add(a.key());}
        for(Gathering c:Gathering.values())for(int tier=0;tier<3;tier++)c.gain(flags,tier,60);flags.add("crew:FORAGING:2");Homes.buy("door:x|y|Emberwick",g.player(),flags);
        for(Cooking c:Cooking.values())flags.add("dish:"+c.name()+":5");
        GameSave s=g.snapshot();Set<String> cleared=new HashSet<>(s.cleared());if(level>=30&&seed%2==1)for(Area a:Area.values())cleared.add(a.name()); // half the veterans have finished their story: the tower, bounties and rematches open
        g=GameSession.restore(new GameSave(1,s.player(),"TOWN",s.area(),0,0,0,0,0,cleared,flags,s.inventory(),s.equipped(),s.log(),null),r);g.useClock(()->now[0]);
        GameSave good=g.snapshot();List<String> pool=new ArrayList<>(),ids=new ArrayList<>();int done=0,fighting=0;
        for(int i=0;i<STEPS;i++){
            if(i%25==0){pool.clear();ids.clear();words(g.view(),pool);ids(g.view(),ids);for(Equipment e:g.snapshot().inventory())ids.add(e.id());pool.addAll(List.of("","0","1","-1","999999999999","x:y","::","attack","swing","dodge","charge","out"));}
            String mode=good.mode();if(!mode.equals("COMBAT"))fighting=0;String action=mode.equals("DEFEAT")&&r.nextBoolean()?"recover":mode.equals("COMPLETE")&&r.nextBoolean()?"town":mode.equals("COMBAT")&&++fighting>25&&r.nextInt(3)==0?"combat":mode.equals("COMBAT")&&r.nextInt(5)>0?"act":mode.equals("TRAIL")&&r.nextInt(3)==0?"continue":all.get(r.nextInt(all.size()));
            for(int tries=0;tries<60;tries++){ // a few values, until the game takes one
            String value=action.equals("act")?List.of("swing","swing","charge","dodge","out","potion","x").get(r.nextInt(7)):value(action,pool,ids,r);
            if(action.equals("adventure")&&r.nextBoolean()){var routes=Kingdoms.origin(good.claimed()).routes();SubArea x=SubArea.get(routes.get(r.nextInt(routes.size())).index());value=x.area().name()+":"+x.index();}
            trail.add(action+"="+value);if(trail.size()>12)trail.remove(0);now[0]+=300+r.nextInt(1500);
            String where=land+" "+type+" seed "+seed+" step "+i+" in "+mode+" after "+trail;
            try{g.command(action,value);done++;took.merge(action,1,Integer::sum);}
            catch(IllegalArgumentException|IllegalStateException refused){g=GameSession.restore(good,r);g.useClock(()->now[0]);continue;} // as the server does: a refused press saves nothing
            catch(RuntimeException e){throw new AssertionError(where,e);}
            Player p=g.player();
            assertTrue(p.getCoins()>=0&&p.getPotions()>=0&&p.getHealth()>=0&&p.getHealth()<=p.getMaxHealth()&&p.getResource()>=0&&p.getResource()<=p.getMaxResource(),where+": coins "+p.getCoins()+" potions "+p.getPotions()+" health "+p.getHealth()+"/"+p.getMaxHealth()+" resource "+p.getResource()+"/"+p.getMaxResource());
            try{good=g.snapshot();if(i%5==0){GameSession again=GameSession.restore(good,r);assertEquals(good,again.snapshot(),where);g.view();g.journal();g.stats();}}
            catch(RuntimeException e){throw new AssertionError("save or screen: "+where,e);}
            break;}
        }
        assertTrue(done>STEPS/4,land+" "+type+" seed "+seed+" got stuck: presses that did something: "+done+", in "+good.mode()+", "+good.claimed().stream().filter(f->f.startsWith("rt:")||f.startsWith("rival:")||f.startsWith("route:")||f.startsWith("mission")).toList()+" health "+g.player().getHealth()+" enemy "+(good.battle()==null?"":good.battle().name()+" "+good.battle().health())+" "+good.log().subList(Math.max(0,good.log().size()-4),good.log().size()));
    }
    private static void land(String id)throws Exception{for(PlayerClass t:PlayerClass.values())for(long s=0;s<4;s++)press(id,t,s+Long.getLong("buttons.seed",0));}
    @Test void cindergard()throws Exception{land("cindergard");}
    @Test void ninePeaks()throws Exception{land("ninepeaks");}
    @Test void theWilds()throws Exception{land("wilds");}
}
