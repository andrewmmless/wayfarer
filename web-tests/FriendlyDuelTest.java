import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** A friendly duel: a fair fight with someone else's hero that costs nobody anything. */
class FriendlyDuelTest {
    private static GameSession hero(PlayerClass type,boolean peaks,int level,RealTimeFightTest bot){
        GameSession g=SideContentTest.hero(type,peaks,level,7);g.useClock(()->bot.now);g.command("rest","");return g;
    }
    private static Map<?,?> duel(GameSession g){return (Map<?,?>)g.view().get("duel");}
    @Test void theirHeroIsNeverChangedAndTheNameIsShown(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession me=hero(PlayerClass.WARRIOR,false,30,bot),them=hero(PlayerClass.MAGE,true,80,bot);
        GameSave was=them.snapshot();me.duel(them);assertEquals(was,them.snapshot());
        assertEquals(Map.of("on",true,"type","MAGE","home","ninepeaks","name","H"),duel(me));
        assertEquals("Echo of H",((Map<?,?>)me.view().get("enemy")).get("name"));assertEquals(30,me.snapshot().battle().level(),"levels are evened out");
        assertTrue(((List<?>)me.view().get("log")).stream().noneMatch(l->l.toString().contains(FriendlyDuel.FOE)));
        assertThrows(IllegalArgumentException.class,()->me.duel(them),"one fight at a time");
    }
    @Test void losingCostsNothingAndSurvivesASaveInTheMiddle(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.ROGUE,false,40,bot);GameSave was=g.snapshot();
        g.duel(hero(PlayerClass.WARRIOR,false,12,bot));g=GameSession.restore(g.snapshot(),new Random(3));g.useClock(()->bot.now);assertEquals("Echo of H",((Map<?,?>)g.view().get("enemy")).get("name"));
        for(int i=0;i<4000&&g.snapshot().mode().equals("COMBAT");i++){bot.now+=700;g.command("act","tick");}
        same(was,g);assertEquals(0,HeroStats.get(g.snapshot().claimed(),"duels"));
    }
    @Test void leavingAlwaysWorks(){
        for(int i=0;i<20;i++){RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.CLERIC,true,25,bot);GameSave was=g.snapshot();g.duel(hero(PlayerClass.ROGUE,false,25,bot));g.command("act","flee");same(was,g);}
    }
    private static void same(GameSave was,GameSession g){
        GameSave is=g.snapshot();assertEquals("TOWN",is.mode());assertEquals(was.player(),is.player());assertEquals(was.deaths(),is.deaths());assertEquals(was.kills(),is.kills());assertEquals(was.cleared(),is.cleared());assertEquals(was.inventory(),is.inventory());
        assertEquals(false,duel(g).get("on"));assertTrue(is.claimed().stream().noneMatch(f->f.startsWith("rival:")||f.startsWith("duel:")),"nothing is left behind");
    }
    @Test void skillDecidesTheDuelForEveryClass(){
        List<String> hall=new ArrayList<>();for(String home:List.of("cind","peaks"))for(PlayerClass type:PlayerClass.values())for(int level:new int[]{5,35,70})hall.add(home+":"+type+":"+level);
        hall.parallelStream().forEach(entry->{
            String[] who=entry.split(":");boolean peaks=who[0].equals("peaks");PlayerClass type=PlayerClass.valueOf(who[1]);int level=Integer.parseInt(who[2]);
            int[] won=new int[3];long[] took=new long[3];double[] skill={0,.8,.97};int n=0;
            for(PlayerClass foe:PlayerClass.values())for(int s=0;s<3;s++)for(int i=0;i<3;i++){
                RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(type,peaks,level,bot);GameSave was=g.snapshot();g.duel(hero(foe,i==1,i*40+5,bot));
                long from=bot.now;bot.fight(g,skill[s],new Random(i+s*31));took[s]+=bot.now-from;won[s]+=HeroStats.get(g.snapshot().claimed(),"duels");same(was,g);
            }
            System.out.printf("duel %s: mash %d/12, steady %d/12, sharp %d/12, seconds %d %d %d%n",entry,won[0],won[1],won[2],took[0]/12000,took[1]/12000,took[2]/12000);
            assertTrue(won[0]<=4&&won[1]>=5&&won[1]>won[0]&&won[2]>=11,entry+" "+Arrays.toString(won));
        });
    }
}
