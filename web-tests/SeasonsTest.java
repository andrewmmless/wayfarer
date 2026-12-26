import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Seasons: four weeks each, one trade favoured, and wanderers only on roads already cleared. */
class SeasonsTest {
    private static final long DAY=86_400_000L;
    private static long in(Seasons s){long t=20000*DAY;while(Seasons.at(t)!=s)t+=7*DAY;return t;}
    @Test void theYearTurnsEveryFourWeeks(){
        assertEquals(Seasons.WINTER,Seasons.at(1_798_300_000_000L),"the end of December 2026");
        for(long d=20000;d<20224;d++){long t=d*DAY+5;long left=Seasons.daysLeft(t);assertTrue(left>=1&&left<=28);assertEquals(Seasons.at(t),Seasons.at(t+(left-1)*DAY));assertNotEquals(Seasons.at(t),Seasons.at(t+left*DAY));}
    }
    @Test void everyWandererIsAFoeOfItsOwnKingdom(){
        for(Seasons s:Seasons.values())for(String k:List.of("cindergard","ninepeaks","wilds")){String n=s.wanderer(k);
            assertTrue(Campaign.REGIONS.stream().filter(r->r.area().getKingdom().equals(k)).anyMatch(r->List.of(r.enemies()).contains(n)),n+" has no picture or habits in "+k);}
    }
    @Test void aTradeInSeasonBringsOneMoreAndAutumnPaysBetter(){
        for(Seasons s:Seasons.values())for(Gathering g:Gathering.values()){
            GameSession a=SideContentTest.hero(PlayerClass.WARRIOR,false,40,3);long t=in(s);a.useClock(()->t);a.command("gather",g.name()+":0");
            assertEquals(s.trade==g,a.snapshot().log().stream().anyMatch(l->l.contains("In season")),s+" "+g);
            assertEquals(s==Seasons.AUTUMN?14:10,s.price(0));
        }
    }
    /** The foe standing on the road ahead is the one you meet, in any season. */
    @Test void wanderersComeOnlyToRoadsWalkedBefore(){
        for(boolean peaks:new boolean[]{false,true})for(Seasons s:Seasons.values()){
            String name=s.wanderer(peaks?"ninepeaks":"cindergard");int first=peaks?12:0,met=0;long t=in(s);
            SubArea road=SubArea.get(first+3);boolean local=List.of(Campaign.region(road.area()).enemies()).contains(name);
            for(int seed=0;seed<60;seed++){
                GameSession g=SideContentTest.hero(PlayerClass.WARRIOR,peaks,40,seed);g.useClock(()->t);g.command("rest","");g.command("adventure",road.area().name()+":"+road.index());
                String ahead=(String)g.view().get("nextEnemy");g.command("continue","");
                if(g.snapshot().battle()==null)continue;assertEquals(ahead,g.snapshot().battle().name());if(name.equals(ahead))met++;
            }
            assertTrue(met>=4&&met<=35,name+" met "+met+" of 60");
            if(local)continue;
            for(int seed=0;seed<20;seed++){
                GameSession g=SideContentTest.hero(PlayerClass.WARRIOR,peaks,40,seed);GameSave b=g.snapshot();Set<String> flags=new HashSet<>(b.claimed()),done=new HashSet<>(b.cleared());flags.remove(road.key());done.remove(road.area().name());
                GameSession n=GameSession.restore(new GameSave(1,b.player(),"TOWN",b.area(),0,0,0,0,0,done,flags,List.of(),Map.of(),List.of(),null),new Random(seed));n.useClock(()->t);n.command("rest","");n.command("adventure",road.area().name()+":"+road.index());
                assertNotEquals(name,n.view().get("nextEnemy"),"a first walk is the road as it was written");
            }
        }
    }
}
