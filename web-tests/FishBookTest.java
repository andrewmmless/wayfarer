import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Season fish: a clean reel lands that water's fish for the season, once; a missed reel or another trade lands none. */
class FishBookTest {
    static long[] t={1_000_000};
    static GameSession game(){GameSession g=new GameSession(new Mage("Angler"),new Random(7));g.useClock(()->t[0]);return g;}
    @Test void everyWaterAndSeasonHasItsOwnFish(){
        Set<String> names=new HashSet<>();for(Seasons s:Seasons.values())for(int i=0;i<3;i++)names.add(Gathering.seasonFish(s,i));
        assertEquals(12,names.size());
    }
    @Test void aCleanReelLandsTheSeasonsFishOnce(){
        Set<String> flags=new HashSet<>();Player p=new Mage("Angler");int coins=p.getCoins();
        assertTrue(Gathering.FISHING.landSeasonFish(0,p,flags,Seasons.SPRING).contains("Speckled dace"));
        assertEquals(coins+20,p.getCoins());
        assertEquals("",Gathering.FISHING.landSeasonFish(0,p,flags,Seasons.SPRING),"only the first time");
        assertEquals("",Gathering.MINING.landSeasonFish(0,p,flags,Seasons.SUMMER),"fishing only");
        assertTrue(Gathering.FISHING.landSeasonFish(0,p,flags,Seasons.SUMMER).contains("Sunperch"));
        assertEquals(2,Gathering.fishLanded(flags));assertEquals(2,HeroStats.get(flags,"fishbook"));
    }
    @Test void aLockedWaterStaysLockedAndTheBookStartsEmpty(){
        GameSession g=game();
        assertThrows(IllegalArgumentException.class,()->g.command("cast","FISHING:0"));
        assertEquals(0,((Map<?,?>)g.view().get("fishBook")).get("landed"));
    }
    @Test void reelingOnTheBiteInTheGameLandsIt(){
        GameSave s=game().snapshot();Set<String> cleared=new HashSet<>();for(Area a:Area.values())cleared.add(a.name());
        GameSession g=GameSession.restore(new GameSave(s.schemaVersion(),s.player(),s.mode(),s.area(),s.room(),s.kills(),s.deaths(),s.towerBest(),s.towerFloor(),
            cleared,s.claimed(),s.inventory(),s.equipped(),s.log(),s.battle()),new Random(7));
        g.useClock(()->t[0]);g.command("cast","FISHING:0");long bite=((Number)g.view().get("castBite")).longValue();t[0]+=bite+100;g.command("reel","FISHING:0");
        String log=String.valueOf(g.view().get("log"));assertTrue(log.contains("new to your fish book (1 of 12)"),log);
        assertEquals(1,((Map<?,?>)g.view().get("fishBook")).get("landed"));
        assertEquals(1,GameSession.restore(g.snapshot(),new Random(1)).snapshot().claimed().stream().filter(f->f.startsWith("fish:")).count(),"it is saved");
    }
    @Test void aFullBookReadsTwelve(){
        Set<String> flags=new HashSet<>();Player p=new Mage("Angler");
        for(Seasons s:Seasons.values())for(int i=0;i<3;i++)Gathering.FISHING.landSeasonFish(i,p,flags,s);
        assertEquals(12,Gathering.fishLanded(flags));
    }
}
