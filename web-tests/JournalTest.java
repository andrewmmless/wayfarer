import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class JournalTest {
    private static Set<String> flags(String home){return new HashSet<>(Set.of(Kingdoms.ORIGIN+home));}
    @SuppressWarnings("unchecked") private static List<Map<String,Object>> foes(Map<String,Object> region){return (List<Map<String,Object>>)region.get("foes");}
    private static Map<String,Object> foe(Set<String> f,String name){return Journal.view(f,Set.of()).stream().flatMap(r->foes(r).stream()).filter(x->x.get("name").equals(name)).findFirst().orElseThrow();}
    @Test void yourHomelandComesFirstAndHiddenLandsStayHidden(){
        List<Map<String,Object>> peaks=Journal.view(flags("ninepeaks"),Set.of());
        assertEquals("CLOUDFOOT_VALLEY",peaks.get(0).get("id"));assertEquals(8,peaks.size());assertTrue(peaks.stream().noneMatch(r->r.get("kingdom").equals("wilds")));
        assertEquals("WHISPERING_WOODS",Journal.view(flags("cindergard"),Set.of()).get(0).get("id"));assertEquals("MOSSFALL_WOOD",Journal.view(flags("wilds"),Set.of()).get(0).get("id"));
        for(var r:peaks)assertTrue(foes(r).size()>=6,r.get("id")+" has foes");
    }
    @Test void meetingThenBeatingIsCountedAndStrangersAreIgnored(){
        Set<String> f=flags("ninepeaks");assertEquals(false,foe(f,"Mountain Wolf").get("met"));
        Journal.meet(f,"Mountain Wolf");assertEquals(true,foe(f,"Mountain Wolf").get("met"));assertEquals(0,foe(f,"Mountain Wolf").get("wins"));
        Journal.beat(f,"Mountain Wolf");Journal.beat(f,"Mountain Wolf");Journal.meet(f,"Mountain Wolf");assertEquals(2,foe(f,"Mountain Wolf").get("wins"));
        int size=f.size();Journal.beat(f,"Wooden Post");Journal.meet(f,"Somebody's Hero");assertEquals(size,f.size(),"only listed foes are kept");
    }
    @Test void olderSavesKnowTheGuardiansTheyBeat(){
        Set<String> f=flags("ninepeaks");f.add(SubArea.get(12).key());assertEquals(1,foe(f,SubArea.get(12).guardian()).get("wins"));assertEquals(false,foe(f,SubArea.get(13).guardian()).get("met"));
    }
    @Test void realFightsFillIt(){
        Player p=PlayerClass.WARRIOR.create("J");p.setLevel(12);p.setHealth(p.getMaxHealth());GameSession g=new GameSession(p,new Random(3));g.chooseHomeland("ninepeaks");
        g.command("adventure","CLOUDFOOT_VALLEY:12");
        for(int i=0;i<60&&g.snapshot().battle()==null;i++){try{g.command("continue","");}catch(IllegalArgumentException e){break;}}
        assertNotNull(g.snapshot().battle(),"a fight started");String name=g.snapshot().battle().name();
        assertTrue(g.snapshot().claimed().stream().anyMatch(c->c.startsWith("beast:"+name+":")),name+" is in the journal");
    }
    @Test void theBellsAndOtherPracticeFightsAreNotCounted(){
        GameSession g=new GameSession(PlayerClass.WARRIOR.create("B"),new Random(3));g.chooseHomeland("cindergard");g.player().setLevel(40);RealTimeFightTest bot=new RealTimeFightTest();g.useClock(()->bot.now);
        g.command("bells","");bot.fight(g,1,new Random(1));
        assertTrue(HeroStats.get(g.snapshot().claimed(),"bells")>0,"at least one bell was rung");
        assertEquals(List.of(),g.snapshot().claimed().stream().filter(f->f.startsWith("beast:")).toList());assertEquals(0,HeroStats.get(g.snapshot().claimed(),"won"));assertEquals(0,HeroStats.get(g.snapshot().claimed(),"lost"));
    }
}
