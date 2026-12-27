import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Fights met on the open map (src/WildFight.java): fought on the spot, mild to lose, and never better pay than a road. */
class WildFightTest {
    private static GameSession hero(PlayerClass t,boolean peaks,int level,RealTimeFightTest bot,int seed){GameSession g=SideContentTest.hero(t,peaks,level,seed);g.useClock(()->bot.now);return g;}
    private static Set<String> flags(GameSession g){return g.snapshot().claimed();}
    private static void clean(GameSession g){assertEquals("TOWN",g.snapshot().mode());assertNull(g.view().get("wild"));assertTrue(flags(g).stream().noneMatch(f->f.startsWith("wf:run:")||f.equals("elite:active")));}

    @Test void aWonFightLeavesYouWhereYouStoodAndPaysNoInsight(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,true,12,bot,3);int insight=Ascension.insight(flags(g)),xp=g.snapshot().player().xp(),kills=g.snapshot().kills();
        g.command("wild","foe:cloudfoot:0");assertEquals("COMBAT",g.snapshot().mode());assertNull(g.view().get("route"));assertEquals("foe",((Map<?,?>)g.view().get("wild")).get("kind"));
        bot.fight(g,.97,new Random(1));clean(g);assertEquals(kills+3,g.snapshot().kills());assertTrue(g.snapshot().player().xp()>xp);assertEquals(insight,Ascension.insight(flags(g)));
        assertTrue(Balance.enemyXp(12)>WildFight.pay(12));
    }
    @Test void losingIsMildAndRunningIsFree(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.MAGE,false,2,bot,3);int level=2,xp=g.snapshot().player().xp(),coins=g.snapshot().player().coins();
        g.command("wild","foe:ash:0");for(int i=0;i<4000&&g.snapshot().mode().equals("COMBAT");i++){bot.now+=100;RealTimeFightTest.tryAct(g,"tick");}
        clean(g);GameSave.PlayerData p=g.snapshot().player();assertEquals(level,p.level());assertEquals(xp,p.xp());assertTrue(p.health()>=g.player().getMaxHealth()/2);assertTrue(p.coins()>=coins*(100-WildFight.COIN_LOSS)/100);
        int health=p.health();g.command("wild","foe:forest:1");g.command("act","flee");for(int i=0;i<50&&g.snapshot().mode().equals("COMBAT");i++){bot.now+=500;RealTimeFightTest.tryAct(g,"flee");}clean(g);
    }
    @Test void aDarkShrineIsWonOnceThenPrayedAt(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.CLERIC,false,12,bot,3);
        assertThrows(IllegalArgumentException.class,()->g.command("practice","edda"));int faith=Ranks.faith(flags(g));
        g.command("wild","shrine:edda");String first=g.snapshot().battle().name();bot.fight(g,.97,new Random(1));clean(g);assertEquals("Bandit Scout",first);
        assertTrue(flags(g).contains("pp:lit:edda"));assertTrue(Ranks.faith(flags(g))>=faith+WildFight.SHRINE_FAITH);assertThrows(IllegalArgumentException.class,()->g.command("wild","shrine:edda"));
        g.command("practice","edda");bot.now+=12000;g.command("practice_done","100");assertTrue(flags(g).contains("pp:been:edda"));
    }
    @Test void aSavedFightGoesOnWithTheSamePay(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.ROGUE,false,12,bot,3);g.command("wild","shrine:edda");
        GameSession h=GameSession.restore(g.snapshot(),new Random(2));h.useClock(()->bot.now);bot.fight(h,.97,new Random(1));clean(h);assertTrue(flags(h).contains("pp:lit:edda"));
    }
    @Test void flowCarriesOverToTheNextFoeOfTheSameFight(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,false,8,bot,3);g.command("wild","shrine:edda");boolean seen=false;
        String first=((Map<?,?>)g.view().get("wild")).get("step").toString();
        for(int i=0;i<4000&&g.snapshot().mode().equals("COMBAT");i++){int flow=RealTime.flow(flags(g));RealTimeFightTest.tryAct(g,"swing");bot.now+=50;
            if(g.snapshot().mode().equals("COMBAT")&&!((Map<?,?>)g.view().get("wild")).get("step").toString().equals(first)){assertTrue(RealTime.flow(flags(g))>=Math.max(RealTime.OPENING_FLOW,flow));assertTrue(flow>RealTime.OPENING_FLOW);seen=true;break;}}
        assertTrue(seen,"the second foe came");
    }
    @Test void flowIsKeptForTheNextFightIfYouKeepMoving(){
        for(long wait:new long[]{5_000,31_000}){
            RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,false,8,bot,3);g.command("wild","foe:forest:0");
            int flow=0;for(int i=0;i<4000&&g.snapshot().mode().equals("COMBAT");i++){flow=RealTime.flow(flags(g));RealTimeFightTest.tryAct(g,"swing");bot.now+=50;}
            assertTrue(flow>=2,"flow "+flow);bot.now+=wait;g.command("wild","foe:forest:0");
            int now=RealTime.flow(flags(g));assertTrue(wait<RealTime.MOMENTUM?now>=flow:now==RealTime.OPENING_FLOW,wait+": "+now);
        }
    }
    @Test void aSceneIsFoughtThroughGivesALittleAndThenTheRoadIsQuiet(){
        for(KingdomData.Kingdom k:KingdomData.ALL)if(k.scenes()!=null)for(KingdomData.Scene s:k.scenes())for(String at:s.where())for(PlayerClass t:PlayerClass.values()){
            KingdomData.Habitat h=WildFight.habitats().stream().filter(x->x.id().equals(at)).findFirst().orElseThrow();boolean peaks=k.id().equals("ninepeaks");
            RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(t,peaks,Math.max(3,(h.min()+h.max())/2),bot,3);assertFalse(((List<?>)g.view().get("scenes")).isEmpty());
            int had=peaks?Ascension.insight(flags(g)):Ranks.faith(flags(g));String go="scene:"+s.id()+":"+at+(s.pick()?":"+t.ordinal()%2:"");g.command("wild",go);bot.fight(g,.9,new Random(1));clean(g);
            assertEquals(WildFight.SCENE_WINS,WildFight.calm(flags(g)),s.id()+" "+at+" "+t);assertTrue((peaks?Ascension.insight(flags(g)):Ranks.faith(flags(g)))>=had+WildFight.SCENE_GIFT);
            assertTrue(((List<?>)g.view().get("scenes")).isEmpty());assertThrows(IllegalArgumentException.class,()->g.command("wild",go));
        }
    }
    @Test void nonsenseIsRefused(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,true,12,bot,3);
        for(String bad:List.of("","foe","foe:cloudfoot","foe:cloudfoot:99","foe:nowhere:0","foe:mossfall:0","scene:wagon","scene:wagon:cloudfoot","scene:none:forest","shrine:edda","shrine:old-pine","shrine:","x:y:z"))assertThrows(IllegalArgumentException.class,()->g.command("wild",bad),bad);
        g.command("adventure","CLOUDFOOT_VALLEY:12");assertThrows(IllegalArgumentException.class,()->g.command("wild","foe:cloudfoot:0"),"not from a road");
    }
    /** Eight foes on end in country of your own level, with no rest: steady play gets through, standing still and mashing does worse. */
    @Test void aStretchOfCountryIsFairForEveryClass(){
        List<String> all=new ArrayList<>(),bad=Collections.synchronizedList(new ArrayList<>());for(KingdomData.Habitat h:WildFight.habitats())for(PlayerClass t:PlayerClass.values())all.add(h.id()+":"+t);
        all.parallelStream().forEach(k->{
            KingdomData.Habitat h=WildFight.habitats().stream().filter(x->x.id().equals(k.split(":")[0])).findFirst().orElseThrow();PlayerClass t=PlayerClass.valueOf(k.split(":")[1]);
            if(KingdomData.of(h.area()).hidden())return;boolean peaks=KingdomData.of(h.area()).id().equals("ninepeaks");
            int[] won=new int[2];long ms=0,hurt=0;int runs=4,each=8;double[] skill={0,.85};
            for(int s=0;s<2;s++)for(int i=0;i<runs;i++){RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(t,peaks,Math.max(3,(h.min()+h.max())/2),bot,i);
                for(int f=0;f<each;f++){int kills=g.snapshot().kills();long from=bot.now;long before=HeroStats.get(flags(g),"taken");g.command("wild","foe:"+h.id()+":"+f%h.foes().size());bot.fight(g,skill[s],new Random(i*31L+f));clean(g);if(g.snapshot().kills()==kills)break;won[s]++;if(s==1)ms+=bot.now-from;else hurt+=100L*(HeroStats.get(flags(g),"taken")-before)/g.player().getMaxHealth();}}
            System.out.printf("wild %-10s %-7s mash %d steady %d of %d, %d s a fight, mashing costs %d%% health a fight%n",h.id(),t,won[0],won[1],runs*each,ms/1000/Math.max(1,won[1]),hurt/Math.max(1,won[0]));
            if(won[1]<runs*each*3/4)bad.add(k+Arrays.toString(won));
        });
        assertTrue(bad.isEmpty(),bad.toString());
    }
    /** Every dark shrine at the level its country opens (and the first ones at level 2): fair with steady play, a real risk without. */
    @Test void shrinesAreFairForEveryClass(){
        List<String> bad=Collections.synchronizedList(new ArrayList<>());List<String> all=new ArrayList<>();
        for(KingdomData.Place s:KingdomData.kingdom("cindergard").practice().places())for(PlayerClass t:PlayerClass.values())all.add(s.id()+":"+t);
        all.parallelStream().forEach(k->{String id=k.split(":")[0];PlayerClass t=PlayerClass.valueOf(k.split(":")[1]);
            KingdomData.Place s=KingdomData.kingdom("cindergard").practice().places().stream().filter(x->x.id().equals(id)).findFirst().orElseThrow();
            int[] won=new int[3];double[] skill={0,.6,.85};int runs=10,level=Math.max(2,s.area().getMinLevel()+1);
            for(int q=0;q<3;q++)for(int i=0;i<runs;i++){RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(t,false,level,bot,i);g.command("wild","shrine:"+id);bot.fight(g,skill[q],new Random(i));if(flags(g).contains("pp:lit:"+id))won[q]++;}
            System.out.printf("shrine %-13s %-7s lv %d: careless %d, learning %d, steady %d of %d%n",id,t,level,won[0],won[1],won[2],runs);
            if(won[2]<8)bad.add(k+Arrays.toString(won));});
        assertTrue(bad.isEmpty(),bad.toString());
    }
    /** The first shrines must forgive a newcomer who only swings and drinks, never dodging and with no techniques. */
    @Test void theFirstShrinesForgiveANewcomer(){
        StringBuilder bad=new StringBuilder();
        for(String id:List.of("edda","woodcutters","ploughman"))for(PlayerClass t:PlayerClass.values()){int won=0;
            for(int i=0;i<10;i++){RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(t,false,1,bot,i);g.command("wild","shrine:"+id);
                for(int n=0;n<6000&&g.snapshot().mode().equals("COMBAT");n++){Map<String,Object> a=RealTimeFightTest.act(g);Player p=g.player();boolean drink=p.getHealth()<p.getMaxHealth()*.4&&p.getPotions()>0&&RealTimeFightTest.ms(a,"potionIn")==0;
                    if(!(drink&&RealTimeFightTest.tryAct(g,"potion"))&&!(RealTimeFightTest.ms(a,"swingIn")==0&&RealTimeFightTest.tryAct(g,"swing")))RealTimeFightTest.tryAct(g,"tick");bot.now+=50;}
                if(flags(g).contains("pp:lit:"+id))won++;}
            System.out.println("newcomer "+id+" "+t+" "+won+" of 10");if(won<8)bad.append(id).append(' ').append(t).append(' ').append(won).append(", ");}
        assertEquals("",bad.toString());
    }
}
