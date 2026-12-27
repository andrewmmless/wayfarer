import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Growing without fighting: cultivation in the Nine Peaks, prayer in Cindergard (src/PathPractice.java). */
class PathPracticeTest {
    private long now=1_000_000;
    private GameSession hero(boolean peaks,int level){GameSession g=SideContentTest.hero(PlayerClass.WARRIOR,peaks,level,3);g.useClock(()->now);return g;}
    private static Map<?,?> view(GameSession g){return (Map<?,?>)g.view().get("practice");}
    private static int xp(GameSession g){int t=g.snapshot().player().xp();for(int l=1;l<g.snapshot().player().level();l++)t+=Balance.xpNeeded(l);return t;}
    private int sit(GameSession g,String place,int score){int was=xp(g);g.command("practice",place);now+=12_000;g.command("practice_done",""+score);return xp(g)-was;}
    private GameSession settled(GameSession g){GameSave s=g.snapshot();Set<String> f=new HashSet<>(s.claimed());for(int i=0;i<PathPractice.WINS;i++)PathPractice.afterVictory(f);
        GameSession n=GameSession.restore(new GameSave(s.schemaVersion(),s.player(),s.mode(),s.area(),s.room(),s.kills(),s.deaths(),s.towerBest(),s.towerFloor(),s.cleared(),f,s.inventory(),s.equipped(),s.log(),s.battle()),new Random(4));n.useClock(()->now);return n;}

    @Test void cultivationGivesMoreForACleanerRoundAndMoreAtAVein(){
        GameSession g=hero(true,12);int poor=sit(g,"",0);g=settled(g);int clear=sit(g,"",100);g=settled(g);int insight=Ascension.insight(g.snapshot().claimed());
        int vein=sit(g,"old-pine",100);
        assertTrue(poor>0,"a poor round still helps");assertTrue(clear>poor*2);assertTrue(vein>clear);
        assertEquals(insight+3+PathPractice.FIRST_GIFT,Ascension.insight(g.snapshot().claimed()),"a new vein gives a gift once");
        int fight=Balance.enemyXp(12);assertTrue(vein<=fight*3,"never worth more than the fights that settle it");
    }
    @Test void qiSettlesOnlyByWinningAndAVeinRests(){
        GameSession g=hero(true,12);sit(g,"old-pine",100);GameSession h=g;
        assertEquals(PathPractice.WINS,view(g).get("wins"));assertThrows(IllegalArgumentException.class,()->h.command("practice",""));
        GameSession s=settled(g);assertEquals(0,view(s).get("wins"));
        assertThrows(IllegalArgumentException.class,()->s.command("practice","old-pine"),"the same vein twice running");sit(s,"mist-pool",60);
        GameSession t=settled(s);sit(t,"old-pine",60);
    }
    @Test void aWonFightOnTheRoadSettlesQi(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=SideContentTest.hero(PlayerClass.WARRIOR,true,20,3);g.useClock(()->bot.now);
        g.command("practice","");bot.now+=12_000;g.command("practice_done","90");g.command("adventure","CLOUDFOOT_VALLEY:12");g.command("continue","");bot.fight(g,.97,new Random(3));
        assertTrue(PathPractice.unsettled(g.snapshot().claimed())<PathPractice.WINS);
    }
    @Test void oldVeinsAreOutgrown(){GameSession low=hero(true,15),high=hero(true,55);assertEquals(sit(low,"old-pine",100),sit(high,"old-pine",100));}
    @Test void prayerNeedsALitShrineAndBadValuesAreRefused(){
        GameSession g=hero(false,12);
        for(String bad:List.of("","edda","nowhere","old-pine"))assertThrows(IllegalArgumentException.class,()->g.command("practice",bad),bad);
        assertThrows(IllegalArgumentException.class,()->g.command("practice_done","100"),"not begun");
        GameSession p=hero(true,12);p.command("practice","");
        for(String bad:List.of("101","-1","x",""))assertThrows(IllegalArgumentException.class,()->p.command("practice_done",bad),bad);
        assertThrows(IllegalArgumentException.class,()->p.command("practice_done","100"),"too soon");
    }
    @Test void openMeridiansWearTheHeartDemonDownOnce(){
        Player p=new Warrior("M");GameSession g=new GameSession(p,new Random(1));g.chooseHomeland("ninepeaks");Set<String> f=new HashSet<>(g.snapshot().claimed());
        assertThrows(IllegalArgumentException.class,()->PathPractice.start("meridians",p,f,0),"not at a wall");
        p.setLevel(10);p.setHealth(p.getMaxHealth());Ascension.addInsight(f,99);assertTrue(Ascension.ready(p,f));f.add("pp:unsettled:3"); // stirred qi does not stop a breakthrough
        int plain=Ascension.startTrial(p,new HashSet<>(f)).getMaxHealth(),xp=p.getXp();
        PathPractice.start("meridians",p,f,0);assertThrows(IllegalArgumentException.class,()->PathPractice.finish("100",p,f,100));PathPractice.finish("100",p,f,20_000);
        assertEquals(xp,p.getXp());assertThrows(IllegalArgumentException.class,()->PathPractice.start("meridians",p,f,0),"once");
        assertEquals(plain*.8,Ascension.startTrial(p,f).getMaxHealth(),2);assertEquals(0,Ascension.weaker(f),"used up");
        PathPractice.start("meridians",p,f,0);PathPractice.finish("0",p,f,20_000);assertEquals(plain,Ascension.startTrial(p,f).getMaxHealth(),"a bad round never harms");
    }
    @Test void everyRegionOfAHomelandHasPlaces(){
        for(String k:List.of("cindergard","ninepeaks")){KingdomData.Practice pr=KingdomData.kingdom(k).practice();
            for(Area a:Area.of(k))assertEquals(3,pr.places().stream().filter(p->p.area()==a).count(),a.name());
            for(KingdomData.Place p:pr.places())if(p.foes()!=null)for(String f:p.foes())assertTrue(Arrays.asList(Campaign.region(p.area()).enemies()).contains(f),f);}
    }
}
