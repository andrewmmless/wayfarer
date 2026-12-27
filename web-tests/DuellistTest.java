import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Martial artists met on the road: they fight like a hero, and sometimes you choose whose side to take. */
class DuellistTest {
    private static GameSession hero(PlayerClass t,boolean peaks,int level,RealTimeFightTest bot,int seed){GameSession g=SideContentTest.hero(t,peaks,level,seed);g.useClock(()->bot.now);g.command("rest","");return g;}
    private static Map<?,?> wild(GameSession g){return (Map<?,?>)g.view().get("wildFight");}

    @Test void youFightTheOneYouDoNotStandWith(){
        for(int side=0;side<2;side++){
            RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,true,20,bot,3);
            assertThrows(IllegalArgumentException.class,()->g.command("wild","scene:bridge:gorges"),"say whose side");
            g.command("wild","scene:bridge:gorges:"+side);assertEquals(side==0?"Crimson Lotus Disciple":"Azure Crane Disciple",g.snapshot().battle().name());
            GameSession h=GameSession.restore(g.snapshot(),new Random(2));h.useClock(()->bot.now);assertEquals(g.fightView().get("next"),h.fightView().get("next"));assertNotNull(h.fightView().get("guardUp"),"still a duellist after loading");
            bot.fight(h,.97,new Random(1));assertEquals("TOWN",h.snapshot().mode());
            String line=WildFight.scene("bridge").wins().get(side);assertTrue(h.snapshot().log().stream().anyMatch(l->l.startsWith(line)),"the right ending");assertEquals(WildFight.SCENE_WINS,WildFight.calm(h.snapshot().claimed()));
        }
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,true,20,bot,3);
        for(String bad:List.of("scene:bridge:gorges:2","scene:monk:gorges:0","scene:bridge:gorges:"))assertThrows(IllegalArgumentException.class,()->g.command("wild",bad),bad);
    }
    @Test void whoeverYouStandWithFightsBesideYou(){
        for(String go:List.of("scene:cave:cloudfoot:0","scene:bridge:gorges:1")){
            RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,true,20,bot,3);g.command("wild",go);String ally=WildFight.ally(g.snapshot().claimed());assertEquals(go.contains("cave")?"Mountain Bear":"Crimson Lotus Disciple",ally);
            assertEquals(ally,((Map<?,?>)((Map<?,?>)g.view().get("wild")).get("ally")).get("name"));int blows=0,most=0,full=0;
            for(int i=0;i<200;i++){g.player().setHealth(g.player().getMaxHealth());bot.now+=50;full=Math.max(full,g.snapshot().battle().maxHealth());RealTimeFightTest.tryAct(g,"tick");
                for(String l:g.snapshot().log())if(l.startsWith(ally+" strikes for ")){blows++;most=Math.max(most,Integer.parseInt(l.replaceAll("\\D+","")));}}
            assertTrue(blows>0,"the ally joined in");assertTrue(most<=full/20,"company, not a rescue: "+most+" of "+full);}
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,true,20,bot,3);g.command("wild","scene:monk:gorges");assertNull(WildFight.ally(g.snapshot().claimed()));
    }
    @Test void inABrawlTheOtherSideComesTwoAtOnce(){
        for(int side=0;side<2;side++){
            RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,true,10,bot,3);String other=side==0?"Black Wind Bandit":"Mountain Bear";
            g.command("wild","scene:cave:cloudfoot:"+side);assertEquals(other,g.snapshot().battle().name());assertEquals(List.of(other),Pack.waiting(g.snapshot().claimed()).stream().map(Pack.Member::name).toList());assertNull(g.fightView().get("guardUp"));
            bot.fight(g,.95,new Random(1));assertEquals("TOWN",g.snapshot().mode());String line=WildFight.scene("cave").wins().get(side);assertTrue(g.snapshot().log().stream().anyMatch(l->l.startsWith(line)),g.snapshot().log().toString());
            assertEquals(WildFight.SCENE_WINS,WildFight.calm(g.snapshot().claimed()));assertEquals(2,g.snapshot().kills());}
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,true,1,bot,3);g.command("wild","scene:cave:cloudfoot:0");assertFalse(Pack.on(g.snapshot().claimed()),"one is enough for a new hero");
    }
    @Test void everyDuellistHasAWayAndEveryChoiceAnEnding(){
        for(KingdomData.Kingdom k:KingdomData.ALL)if(k.scenes()!=null)for(KingdomData.Scene s:k.scenes()){
            if(s.ways()!=null){assertEquals(s.foes().size(),s.ways().size(),s.id());s.ways().forEach(PlayerClass::valueOf);}
            if(s.pick()){assertEquals(2,s.foes().size());assertEquals(2,s.sides().size());assertEquals(2,s.wins().size());assertNotEquals(s.foes().get(0),s.foes().get(1));s.sides().forEach(x->assertTrue(x.startsWith("Stand with "),x));}
        }
    }
    @Test void aNewHeroMeetsThemAsPlainFoes(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.MAGE,true,2,bot,3);g.command("wild","scene:challenger:cloudfoot");assertNull(g.fightView().get("guardUp"));
        g=hero(PlayerClass.MAGE,true,WildFight.DUELS_FROM,bot,3);g.command("wild","scene:challenger:cloudfoot");assertNotNull(g.fightView().get("guardUp"));
    }
    /** Standing still and taking it: no single blow may take more than 45% of a full health bar. */
    @Test void noBlowIsAnAmbush(){
        List<String> bad=new ArrayList<>();
        for(PlayerClass t:PlayerClass.values())for(String at:List.of("4 challenger:cloudfoot","6 bridge:cloudfoot:0","12 bridge:cloudfoot:1","24 bridge:gorges:0","38 monk:peaks","54 bridge:ridge:0")){
            int level=Integer.parseInt(at.split(" ")[0]);RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(t,true,level,bot,2);int full=g.player().getMaxHealth(),worst=0,blows=0;g.command("wild","scene:"+at.split(" ")[1]);
            Set<String> by=new TreeSet<>();
            for(int i=0;i<900;i++){g.player().setHealth(full);String move=String.valueOf(g.fightView().get("next"));bot.now+=50;RealTimeFightTest.tryAct(g,"tick");int d=full-g.player().getHealth();if(d>0)blows++;if(d>worst){worst=d;by.clear();by.add(move);}}
            System.out.printf("blow %-22s %-7s lv %2d: worst %d%% of health, %d blows, by %s%n",at.split(" ")[1],t,level,100*worst/full,blows,by);
            if(worst>full*45/100)bad.add(t+" "+at+": "+worst+" of "+full);
        }
        assertTrue(bad.isEmpty(),bad.toString());
    }
    /** Longer than a wild foe, and only skill wins it well: but plain strike and dodge must still do. */
    @Test void aDuelIsFairForEveryClass(){
        List<String> bad=new ArrayList<>();
        for(PlayerClass t:PlayerClass.values())for(String at:List.of("4 challenger:cloudfoot","12 bridge:cloudfoot:0","24 bridge:gorges:1","38 monk:peaks","54 bridge:ridge:0")){
            int level=Integer.parseInt(at.split(" ")[0]);int[] won=new int[2];double secs=0,low=0;int runs=6;
            for(int s=0;s<2;s++)for(int i=0;i<runs;i++){RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(t,true,level,bot,i);int kills=g.snapshot().kills(),full=g.player().getMaxHealth();int[] least={full};
                g.command("wild","scene:"+at.split(" ")[1]);long from=bot.now;g.useClock(()->{least[0]=Math.min(least[0],g.player().getHealth());return bot.now;});bot.fight(g,s==0?0:.85,new Random(i));
                if(g.snapshot().kills()>kills)won[s]++;if(s==1){secs+=(bot.now-from)/1000.0/runs;low+=100.0*least[0]/full/runs;}}
            System.out.printf("duel %-22s %-7s lv %2d: no dodging %d, steady %d of %d, %.0f s, lowest health %.0f%%%n",at.split(" ")[1],t,level,won[0],won[1],runs,secs,low);
            if(won[1]<5||secs>45)bad.add(t+" "+at);
        }
        assertTrue(bad.isEmpty(),bad.toString());
    }
}
