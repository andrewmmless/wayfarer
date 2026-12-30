import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Cindergard's ranks are earned with vows (src/Vows.java, src/Ranks.java). */
class VowsTest {
    private static Player knight(int level){Player p=new Warrior("Vow");p.setLevel(level);p.setHealth(p.getMaxHealth());return p;}
    private static Set<String> lit(){Set<String> f=new HashSet<>(new GameSession(new Warrior("V"),new Random(1)).snapshot().claimed());f.add("pp:lit:edda");return f;}
    @Test void aVowNeedsALitShrineAndOnlyOneIsHeld(){
        Set<String> dark=new HashSet<>(lit());dark.remove("pp:lit:edda");assertThrows(IllegalArgumentException.class,()->Vows.swear(dark,"sober"));
        Set<String> f=lit();for(String bad:List.of("","nothing","lance","drop"))assertThrows(IllegalArgumentException.class,()->Vows.swear(f,bad),bad);
        Vows.swear(f,"sober");assertThrows(IllegalArgumentException.class,()->Vows.swear(f,"stand"));Vows.swear(f,"drop");Vows.swear(f,"stand");
    }
    @Test void eachVowIsKeptItsOwnWay(){
        Player p=knight(10);Set<String> f=lit();
        Vows.swear(f,"sober");Vows.afterVictory(p,f,false);Vows.afterVictory(p,f,false);HeroStats.add(f,"potions",1);assertTrue(Vows.afterVictory(p,f,false).get().contains("again"));
        for(int i=0;i<3;i++)Vows.afterVictory(p,f,false);assertEquals(1,Vows.kept(f));assertEquals(Vows.FAITH,Ranks.faith(f));
        Vows.swear(f,"stand");p.setHealth(1);assertTrue(Vows.afterVictory(p,f,true).isEmpty());p.setHealth(p.getMaxHealth());for(int i=0;i<3;i++)Vows.afterVictory(p,f,false);assertEquals(2,Vows.kept(f));
        Vows.swear(f,"light");Vows.step(p,f,"light",1);assertEquals(2,Vows.kept(f));Vows.step(p,f,"road",1);Vows.step(p,f,"light",1);assertEquals(3,Vows.kept(f));
        Vows.swear(f,"lance");assertTrue(Vows.afterVictory(p,f,false).isEmpty());Vows.afterVictory(p,f,true);assertEquals(4,Vows.kept(f));
    }
    @Test void aKnightingAsksForLevelVowsAndFaith(){
        Player low=knight(9),p=knight(10);Set<String> f=lit();Ranks.addFaith(f,50);
        assertThrows(IllegalArgumentException.class,()->Ranks.knight(p,f),"no vow yet");f.add("vow:kept:1");assertThrows(IllegalArgumentException.class,()->Ranks.knight(low,f));
        int coins=p.getCoins();assertTrue(Ranks.knight(p,f).contains("Knight"));assertEquals(40,Ranks.faith(f));assertTrue(p.getCoins()>coins);assertEquals(1,Ranks.view(p,f).get("index"));
        assertThrows(IllegalArgumentException.class,()->Ranks.knight(p,f));
        Player saint=knight(55);f.removeIf(x->x.startsWith("vow:kept:")||x.startsWith("rank:"));f.add("vow:kept:8");f.add("rank:3");assertThrows(IllegalArgumentException.class,()->Ranks.knight(saint,f),"no Vigil");f.add("vigil:done");Ranks.knight(saint,f);assertEquals(4,Ranks.rewarded(f));
    }
    @Test void suppliesComeWithLevelEvenWithoutARankAndOnlyOnce(){
        Player p=knight(26);Set<String> f=lit();int potions=p.getPotions();assertNotNull(Ranks.onLevel(p,f));assertEquals(potions+2,p.getPotions());assertNull(Ranks.onLevel(p,f));assertEquals(0,Ranks.rewarded(f));
        Set<String> old=lit();old.add("rank:2");assertNull(Ranks.onLevel(p,old),"already had them with the rank");
    }
    @Test void aHeroKnightedByLevelBeforeVowsKeepsTheRank(){
        Player p=knight(41);Set<String> f=lit();f.add("rank:3");assertEquals("Champion",Ranks.view(p,f).get("rank")==null?Ranks.NAMES.get((int)Ranks.view(p,f).get("index")):Ranks.view(p,f).get("rank"));assertEquals("Saint",Ranks.view(p,f).get("next"));
    }
    @Test void thePeaksSwearNoVows(){Set<String> f=lit();GameSession g=SideContentTest.hero(PlayerClass.MAGE,true,20,1);assertThrows(IllegalArgumentException.class,()->g.command("vow","sober"));assertThrows(IllegalArgumentException.class,()->g.command("knight",""));}
}
