import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Ten Bells: the same foes for everyone in a week, a score that follows skill, and nothing lost by falling. */
class TenBellsTest {
    private static final long DAY=86_400_000L;
    private static GameSession hero(PlayerClass type,boolean peaks,int level,RealTimeFightTest bot){
        GameSession g=SideContentTest.hero(type,peaks,level,7);g.useClock(()->bot.now);g.command("rest","");return g;
    }
    private static long best(GameSession g){return ((Number)((Map<?,?>)g.view().get("bells")).get("best")).longValue();}
    @Test void theOrderIsSharedForAWeekAndThenChanges(){
        assertEquals(TenBells.foes(3000),TenBells.foes(3000));assertNotEquals(TenBells.foes(3000),TenBells.foes(3001));
        for(long w=2900;w<3100;w++)assertEquals(10,new HashSet<>(TenBells.foes(w)).size(),"ten different foes");
        assertEquals(Festivals.week(1*DAY),Festivals.week(7*DAY+DAY-1));
        for(long d=20000;d<20014;d++){GameSession g=SideContentTest.hero(PlayerClass.MAGE,false,20,1);long t=d*DAY;g.useClock(()->t);long left=((Number)((Map<?,?>)g.view().get("bells")).get("days")).longValue();
            assertTrue(left>=1&&left<=7);assertEquals(Festivals.week(t)+1,Festivals.week(t+left*DAY),"the order changes when the count runs out");}
    }
    @Test void lockedBelowLevelTenAndNothingIsNoted(){
        GameSession g=new GameSession(PlayerClass.WARRIOR.create("L"),new Random(1));
        assertThrows(IllegalArgumentException.class,()->g.command("bells",""));assertTrue(g.snapshot().claimed().stream().noneMatch(f->f.startsWith("rival:")||f.startsWith("bells:")));
    }
    @Test void fallingCostsNothingAndSurvivesASaveInTheMiddle(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,false,40,bot);int mine=g.snapshot().player().potions();g.command("bells","");
        GameSave.PlayerData was=g.snapshot().player();int deaths=g.snapshot().deaths();
        g=GameSession.restore(g.snapshot(),new Random(3));g.useClock(()->bot.now);assertTrue(TenBells.running(g.snapshot().claimed()));assertEquals(0,g.snapshot().battle().boss()?1:0);
        for(int i=0;i<4000&&g.snapshot().mode().equals("COMBAT");i++){bot.now+=700;g.command("act","tick");}
        GameSave is=g.snapshot();assertEquals("TOWN",is.mode());assertEquals(deaths,is.deaths());assertEquals(was.coins(),is.player().coins());assertEquals(was.xp(),is.player().xp());assertEquals(mine,is.player().potions(),"your own potions come back");
        assertEquals(0,best(g));assertFalse(TenBells.running(is.claimed()));assertTrue(is.claimed().stream().noneMatch(f->f.startsWith("rival:")),"nothing is left behind");
    }
    @Test void coinsComeOnceAWeekAndLeavingKeepsTheScore(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,false,60,bot);Set<String> f=new HashSet<>();Player p=PlayerClass.WARRIOR.create("C");p.setLevel(60);int coins=p.getCoins();
        TenBells.start(p,f,DAY*20000);for(int i=0;i<6;i++)assertNotNull(TenBells.next(p,f));TenBells.finish(p,f,90);assertEquals(coins+110,p.getCoins());
        TenBells.start(p,f,DAY*20000);for(int i=0;i<9;i++)assertNotNull(TenBells.next(p,f));assertNull(TenBells.next(p,f));TenBells.finish(p,f,90);assertEquals(coins+230,p.getCoins());
        TenBells.start(p,f,DAY*20000);TenBells.finish(p,f,5);assertEquals(coins+230,p.getCoins());assertEquals(10L,TenBells.view(p,f,DAY*20000).get("best"));
        TenBells.start(p,f,DAY*20007);TenBells.finish(p,f,5);assertEquals(0L,TenBells.view(p,f,DAY*20007).get("best"));assertTrue(f.stream().noneMatch(x->x.startsWith("bells:")),"last week is forgotten");assertEquals(10,HeroStats.get(f,"bells"));
        g.command("bells","");g.command("act","flee");assertEquals("TOWN",g.snapshot().mode());
    }
    @Test void skillRingsMoreBellsAtEveryLevel(){
        List<String> hall=new ArrayList<>();for(String home:List.of("cind","peaks"))for(PlayerClass type:PlayerClass.values())for(int level:new int[]{12,35,70})hall.add(home+":"+type+":"+level);
        hall.parallelStream().forEach(entry->{
            String[] who=entry.split(":");boolean peaks=who[0].equals("peaks");PlayerClass type=PlayerClass.valueOf(who[1]);int level=Integer.parseInt(who[2]);
            double[] sum=new double[3];long[] took=new long[3];double[] skill={0,.8,.97};
            for(int s=0;s<3;s++)for(int week=0;week<4;week++){
                RealTimeFightTest bot=new RealTimeFightTest();bot.now=(20000L+week*7)*DAY;GameSession g=hero(type,peaks,level,bot);
                g.command("bells","");long from=bot.now;bot.fight(g,skill[s],new Random(week+s*31));took[s]+=(bot.now-from)/4000;assertEquals("TOWN",g.snapshot().mode());sum[s]+=best(g)/4.0;
            }
            System.out.printf("bells %s %s lv%d: mash %.1f, steady %.1f, sharp %.1f, seconds %d %d %d%n",peaks?"peaks":"cind",type,level,sum[0],sum[1],sum[2],took[0],took[1],took[2]);
            assertTrue(sum[0]<=6.5&&sum[0]+1<=sum[1]&&sum[1]>=4.5&&sum[2]>=7&&sum[2]>=sum[1],entry+" "+Arrays.toString(sum));
        });
    }
}
