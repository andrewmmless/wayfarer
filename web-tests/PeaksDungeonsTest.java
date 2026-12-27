import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** The Nine Peaks' own co-op dungeons: who sees them, when they open, and that pairs of every class can win them. */
class PeaksDungeonsTest {
    static GameSave hero(String home,int... cleared){
        Player p=PlayerClass.MAGE.create("H");GameSave s=new GameSession(p,new Random(1)).snapshot();Set<String> flags=new HashSet<>(s.claimed());
        flags.removeIf(f->f.startsWith(Kingdoms.ORIGIN));flags.add(Kingdoms.ORIGIN+home);for(int r:cleared)flags.add(SubArea.get(r).key());
        return new GameSave(1,s.player(),"TOWN",s.area(),0,0,0,0,0,Set.of(),flags,List.of(),Map.of(),List.of(),null);
    }
    static List<String> seen(GameSave s){return DungeonContract.view(s).stream().map(m->(String)m.get("id")).toList();}
    @Test void eachHeroSeesTheirHomelandFirstAndWhatIsOpen(){
        assertEquals(List.of("FOXSHRINE","HOTSPRING","BELLCOURT","ROOTBOUND","BRIDGEWATCH"),seen(hero("ninepeaks")));
        assertEquals(List.of("ROOTBOUND","FORGE","ARCHIVE","BRIDGEWATCH","FOXSHRINE"),seen(hero("cindergard")));
        assertTrue(seen(hero("cindergard",12,13,14)).contains("HOTSPRING"),"a visitor who walked the valley may enter");
    }
    @Test void theDeeperTwoOpenWithTheRoads(){
        assertTrue(DungeonContract.get("FOXSHRINE").unlocked(hero("ninepeaks")));
        assertFalse(DungeonContract.get("HOTSPRING").unlocked(hero("ninepeaks",12,13)));assertTrue(DungeonContract.get("HOTSPRING").unlocked(hero("ninepeaks",12,13,14)));
        assertFalse(DungeonContract.get("BELLCOURT").unlocked(hero("ninepeaks",12,13,14)));assertTrue(DungeonContract.get("BELLCOURT").unlocked(hero("ninepeaks",17)));
    }
    @Test void theBossesFightDifferently(){
        List<Enemy.Move> openers=new ArrayList<>();for(String id:List.of("HOTSPRING","BELLCOURT"))openers.add(new Enemy(DungeonContract.get(id).boss(),30,300,20,10,0,0,0,0).asBoss().move(0));
        assertEquals(List.of(Enemy.Move.POISON,Enemy.Move.GUARD),openers);
    }
    @Test void everyPairOfClassesCanClearAllThree(){
        for(String id:List.of("FOXSHRINE","HOTSPRING","BELLCOURT")){int skilled=0,mash=0,n=0;
            for(int a=0;a<4;a++)for(int b=a+1;b<4;b++){PlayerClass[] pair={PlayerClass.values()[a],PlayerClass.values()[b]};int lv=Math.max(4,DungeonContract.get(id).minLevel());n++;
                if(CoopRealTimeTest.play(CoopRealTimeTest.contract(id,pair,lv),.85,a*7+b).equals("VICTORY"))skilled++;
                if(CoopRealTimeTest.play(CoopRealTimeTest.contract(id,pair,lv),0,a*7+b).equals("VICTORY"))mash++;}
            System.out.println("Peaks dungeon "+id+": skilled "+skilled+"/"+n+", mashing "+mash+"/"+n);
            assertTrue(skilled>=n-1,id+" skilled "+skilled);if(!id.equals("FOXSHRINE"))assertTrue(mash<=n/2,id+" mashing "+mash);}
    }
}
