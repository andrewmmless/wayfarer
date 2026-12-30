import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Season finds: a clean reel or strike gets that site's find for the season, once; a missed one gets none. */
class FishBookTest {
    static long[] t={1_000_000};
    static GameSession game(){GameSession g=new GameSession(new Mage("Angler"),new Random(7));g.useClock(()->t[0]);return g;}
    static Map<?,?> book(GameSession g,String id){return (Map<?,?>)((Map<?,?>)g.view().get("seasonBooks")).get(id);}
    @Test void everyTradeSiteAndSeasonHasItsOwnFind(){
        Set<String> names=new HashSet<>();for(Gathering g:Gathering.values())for(Seasons s:Seasons.values())for(int i=0;i<3;i++)names.add(g.seasonFind(s,i));
        assertEquals(36,names.size());
    }
    @Test void eachIsFoundOnceAndTheBooksStayApart(){
        Set<String> flags=new HashSet<>();Player p=new Mage("Angler");int coins=p.getCoins();
        assertTrue(Gathering.FISHING.seasonCatch(0,p,flags,Seasons.SPRING).contains("You land a Speckled dace"));
        assertEquals(coins+20,p.getCoins());
        assertEquals("",Gathering.FISHING.seasonCatch(0,p,flags,Seasons.SPRING),"only the first time");
        assertTrue(Gathering.MINING.seasonCatch(0,p,flags,Seasons.SPRING).contains("You find Rain agate, new to your stone book (1 of 12)"));
        assertTrue(Gathering.FORAGING.seasonCatch(2,p,flags,Seasons.WINTER).contains("Ironwood root"));
        assertEquals(1,Gathering.FISHING.findsMade(flags));assertEquals(1,HeroStats.get(flags,"orebook"));assertEquals(1,HeroStats.get(flags,"woodbook"));
    }
    @Test void aCleanCutInTheGameFindsIt(){
        GameSession g=game();g.command("cast","FORAGING:0");long bite=((Number)g.view().get("castBite")).longValue();t[0]+=bite+100;g.command("reel","FORAGING:0");
        String log=String.valueOf(g.view().get("log"));assertTrue(log.contains("new to your wood book (1 of 12)"),log);
        assertEquals(1,book(g,"FORAGING").get("found"));assertEquals(0,book(g,"MINING").get("found"));
        assertEquals(1,GameSession.restore(g.snapshot(),new Random(1)).snapshot().claimed().stream().filter(f->f.startsWith("wood:")).count(),"it is saved");
    }
    @Test void aMissedCueFindsNothing(){
        GameSession g=game();g.command("cast","FORAGING:0");t[0]+=100;g.command("reel","FORAGING:0");
        assertEquals(0,book(g,"FORAGING").get("found"));
    }
    @Test void aFullBookReadsTwelve(){
        Set<String> flags=new HashSet<>();Player p=new Mage("Angler");
        for(Seasons s:Seasons.values())for(int i=0;i<3;i++)Gathering.MINING.seasonCatch(i,p,flags,s);
        assertEquals(12,Gathering.MINING.findsMade(flags));
    }
}
