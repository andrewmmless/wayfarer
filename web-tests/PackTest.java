import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Several foes in one fight (src/Pack.java). */
class PackTest {
    private static GameSession hero(PlayerClass t,int level,RealTimeFightTest bot,int seed){GameSession g=SideContentTest.hero(t,true,level,seed);g.useClock(()->bot.now);return g;}
    private static Set<String> flags(GameSession g){return g.snapshot().claimed();}
    private static int total(GameSession g){return Pack.waiting(flags(g)).stream().mapToInt(Pack.Member::health).sum();}

    @Test void aNewHeroMeetsThemOneAtATimeFirst(){
        for(int[] c:new int[][]{{1,1},{3,2},{6,3},{40,3}}){GameSession g=hero(PlayerClass.WARRIOR,c[0],new RealTimeFightTest(),3);g.command("wild","foe:cloudfoot:0");assertEquals(c[1],Pack.size(flags(g)),"level "+c[0]);assertEquals(c[1]-1,Pack.waiting(flags(g)).size());}
        GameSession g=hero(PlayerClass.WARRIOR,12,new RealTimeFightTest(),3);g.command("wild","foe:cloudfoot:2");assertFalse(Pack.on(flags(g)),"a boar walks alone");
    }
    @Test void aBriefAnswerNamesWhatItLeftOutAndOnlyDuringAFight(){
        GameSession g=hero(PlayerClass.WARRIOR,12,new RealTimeFightTest(),3);assertEquals(g.view().keySet(),g.view(true).keySet(),"whole in town");
        g.command("wild","foe:cloudfoot:1");Map<String,Object> all=g.view(),brief=g.view(true);Set<String> together=new HashSet<>(brief.keySet());assertTrue(together.remove("kept"));
        for(Object k:(List<?>)brief.get("kept"))assertTrue(together.add((String)k),k+" is either sent or named");
        assertEquals(all.keySet(),together);for(String k:List.of("player","enemy","action","log","claimed","mode","kills"))assertTrue(brief.containsKey(k),k);
    }
    @Test void someBringOneOfAnotherKind(){
        GameSession g=hero(PlayerClass.WARRIOR,12,new RealTimeFightTest(),3);g.command("wild","foe:cloudfoot:1");assertEquals(List.of("Black Wind Bandit","Black Wind Archer"),Pack.waiting(flags(g)).stream().map(Pack.Member::name).toList());
        for(KingdomData.Habitat h:WildFight.habitats()){
            if(h.packs()!=null)h.packs().forEach((foe,n)->{assertTrue(h.foes().contains(foe),h.id()+" "+foe);assertTrue(n==2||n==3);});
            if(h.with()!=null)h.with().keySet().forEach(foe->assertTrue(h.together(foe)>1,h.id()+" "+foe));}
    }
    @Test void theyTakeTurnsAndKeepTheirWounds(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,12,bot,3);g.command("wild","foe:cloudfoot:0");RealTimeFightTest.tryAct(g,"swing");
        int hurt=g.snapshot().battle().health();assertTrue(hurt<g.snapshot().battle().maxHealth());Set<Integer> fronts=new HashSet<>();
        for(int i=0;i<400&&g.snapshot().mode().equals("COMBAT")&&fronts.size()<3;i++){fronts.add(Pack.front(flags(g)));bot.now+=50;RealTimeFightTest.tryAct(g,"tick");if(Pack.front(flags(g))!=0)assertTrue(Pack.waiting(flags(g)).stream().anyMatch(m->m.slot()==0&&m.health()==hurt));}
        assertEquals(Set.of(0,1,2),fronts);
    }
    @Test void aChargedStrikeSweepsThroughThem(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,12,bot,3);g.command("wild","foe:cloudfoot:0");int before=total(g);
        RealTimeFightTest.tryAct(g,"swing");assertEquals(before,total(g),"a plain strike hits only the one in front");bot.now+=500;g.command("act","charge");assertTrue(total(g)<before);
    }
    @Test void aSavedPackGoesOnAndPaysOnce(){
        for(PlayerClass c:PlayerClass.values()){
            RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(c,12,bot,3);g.command("wild","foe:cloudfoot:1");int coins=g.snapshot().player().coins(),kills=g.snapshot().kills();
            GameSession h=GameSession.restore(g.snapshot(),new Random(2));h.useClock(()->bot.now);bot.fight(h,.97,new Random(1));
            assertEquals("TOWN",h.snapshot().mode());assertTrue(flags(h).stream().noneMatch(f->f.startsWith("pk:")||f.startsWith("wf:run:")));assertEquals(kills+3,h.snapshot().kills(),c+" won");assertTrue(h.snapshot().player().coins()>coins);
        }
    }
    @Test void leavingForgetsThem(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.ROGUE,12,bot,3);g.command("wild","foe:cloudfoot:0");
        for(int i=0;i<60&&g.snapshot().mode().equals("COMBAT");i++){bot.now+=500;RealTimeFightTest.tryAct(g,"flee");}assertTrue(flags(g).stream().noneMatch(f->f.startsWith("pk:")));
    }
    /** The first road of the land where foes may come together. */
    private static String open(boolean peaks){return SubArea.ALL.stream().filter(r->r.area().name().equals(peaks?"CLOUDFOOT_VALLEY":"WHISPERING_WOODS")&&RouteHazard.of(r.index()).allowsPacks()).map(r->r.area().name()+":"+r.index()).findFirst().orElseThrow();}
    @Test void roadsHavePacksToo(){
        for(boolean peaks:new boolean[]{false,true}){
            RealTimeFightTest bot=new RealTimeFightTest();GameSession g=SideContentTest.hero(PlayerClass.WARRIOR,peaks,8,3);g.useClock(()->bot.now);int most=0,rooms=0;String road=open(peaks);
            for(int run=0;run<10;run++){
                g.command("rest","");g.command("adventure",road);
                for(int i=0;i<12&&!g.snapshot().mode().equals("TOWN");i++){
                    if(g.snapshot().mode().equals("SHRINE")){g.command("spring","");continue;}
                    if(g.snapshot().mode().equals("OBJECTIVE")){g.command("objective","");continue;}
                    if(!g.snapshot().mode().equals("TRAIL"))break;int room=g.snapshot().room();g.command("continue","");if(!g.snapshot().mode().equals("COMBAT"))continue;
                    int n=Pack.size(flags(g)),kills=g.snapshot().kills();if(!Pack.onRoad(room))assertEquals(1,n,"room "+room);most=Math.max(most,n);
                    if(n>1){rooms++;GameSession h=GameSession.restore(g.snapshot(),new Random(run));h.useClock(()->bot.now);g=h;}
                    bot.fight(g,.95,new Random(run));assertEquals(1,Pack.size(flags(g)),"forgotten afterwards");if(g.snapshot().mode().equals("DEFEAT"))break;assertEquals(kills+n,g.snapshot().kills());
                }
                if(!g.snapshot().mode().equals("TOWN"))g.command("town","");
            }
            assertTrue(most>1&&rooms>1,"peaks "+peaks+": "+rooms+" packs, most "+most);
        }
    }
    @Test void aSiegeIsThreeAtOnceAndEndsWhenTheyFall(){
        for(int route:new int[]{10,22})for(PlayerClass c:PlayerClass.values()){
            RealTimeFightTest bot=new RealTimeFightTest();GameSession g=SideContentTest.hero(c,route>=12,53,4);g.useClock(()->bot.now);g.command("rest","");g.command("adventure",SubArea.get(route).area().name()+":"+route);
            for(int i=0;i<8&&!g.snapshot().mode().equals("SHRINE");i++){g.command("continue","");if(!g.snapshot().mode().equals("COMBAT"))continue;int kills=g.snapshot().kills(),n=Pack.size(flags(g));if(g.snapshot().claimed().contains("elite:active"))n=3;else assertEquals(3,n);
                assertTrue(String.valueOf(g.view().get("log")).contains(flags(g).contains("elite:active")?"one at a time":"at once"));bot.fight(g,.95,new Random(i));assertEquals("TRAIL",g.snapshot().mode(),c+" road "+route);assertEquals(kills+n,g.snapshot().kills());}
        }
    }
    /** Fights to the end and says how low the hero's health went. */
    private static int lowest(GameSession g,RealTimeFightTest bot,int seed){
        int[] low={g.player().getHealth()};g.useClock(()->{low[0]=Math.min(low[0],g.player().getHealth());return bot.now;});bot.fight(g,.85,new Random(seed));return low[0];
    }
    @Test void aPackIsAFairFight(){
        List<String> bad=new ArrayList<>();
        for(PlayerClass c:PlayerClass.values())for(int[] l:new int[][]{{6,0},{12,1},{20,0},{36,0},{50,0}}){
            String h=l[0]<16?"cloudfoot":l[0]<31?"gorges":l[0]<46?"peaks":"ridge";int won=0;double t=0,lost=0;
            for(int k=0;k<6;k++){RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(c,l[0],bot,k);g.player().setHealth(g.player().getMaxHealth());long from=bot.now;int full=g.player().getMaxHealth(),kills=g.snapshot().kills();
                g.command("wild","foe:"+h+":"+l[1]);int n=Pack.size(flags(g));int low=lowest(g,bot,k);if(g.snapshot().kills()-kills==n)won++;t+=(bot.now-from)/1000.0;lost+=100.0*(full-low)/full;}
            System.out.printf("pack %-8s lv %2d: won %d of 6, %.1f s, health lost %.0f%%%n",c,l[0],won,t/6,lost/6);
            if(won<5||t/6>22)bad.add(c+" at "+l[0]);
        }
        assertTrue(bad.isEmpty(),bad.toString());
    }
}
