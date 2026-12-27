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
    @Test void techniquesAreReadyAtOnceAndAGuardPunishesPlainStrikes(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,false,30,bot);g.duel(hero(PlayerClass.WARRIOR,false,30,bot));
        g.command("act","tick");assertEquals(2,flow(g),"ready from the first moment");
        String id=g.player().getAvailableAbilities().stream().filter(a->Moves.flowCost(a)==1).findFirst().orElseThrow().id();
        g.command("act","ability:"+id);assertEquals(1,flow(g),"no strike was needed first");
        while(!"GUARD".equals(g.fightView().get("next"))){bot.now+=50;g.command("act","tick");}
        bot.now+=RealTimeFightTest.ms(g.fightView(),"strikeIn")-FriendlyDuel.GUARD_UP+10;g.command("act","tick");assertEquals(true,g.fightView().get("guard"));
        int foe=g.snapshot().battle().health(),me=g.player().getHealth();
        g.command("act","swing");assertEquals(foe,g.snapshot().battle().health(),"turned aside");assertTrue(g.player().getHealth()<me,"and answered");
        assertEquals(0,flow(g),"and it costs Flow");
    }
    private static int flow(GameSession g){return ((Number)g.fightView().get("flow")).intValue();}
    /** 0: strikes and nothing else. 1: every button as it comes up, never defending. 2: dodges, but strikes into guards.
     *  3: a good player: dodges, breaks guards and interrupts, with a miss now and then. 4: the same, sharp. */
    private static void play(GameSession g,RealTimeFightTest bot,int kind,Random r){
        double dodge=new double[]{0,0,.8,.8,.95}[kind];long judged=-1;boolean will=false;
        RealTimeFightTest.tryAct(g,"tick");
        for(int i=0;i<20000&&g.snapshot().mode().equals("COMBAT");i++){
            Map<String,Object> a=g.fightView();if(a==null)return;
            Player p=g.player();long in=RealTimeFightTest.ms(a,"strikeIn"),at=bot.now+in;boolean done=false,ready=RealTimeFightTest.ms(a,"swingIn")==0;
            if(Boolean.TRUE.equals(a.get("dangerous"))&&in<=250&&Math.abs(at-judged)>300){judged=at;will=r.nextDouble()<dodge;}
            if(Boolean.TRUE.equals(a.get("dangerous"))&&will&&in<=150&&in>40&&RealTimeFightTest.ms(a,"dodgeIn")==0){done=RealTimeFightTest.tryAct(g,"dodge");will=false;}
            if(!done&&kind>0&&p.getHealth()<p.getMaxHealth()*.35&&p.getPotions()>0&&RealTimeFightTest.ms(a,"potionIn")==0)done=RealTimeFightTest.tryAct(g,"potion");
            boolean guard=Boolean.TRUE.equals(a.get("guard")),gather="CHARGE".equals(a.get("next"))&&!Boolean.TRUE.equals(a.get("down")),smart=kind>=3;
            if(!done&&ready&&kind>0){
                // a good player keeps one Flow back for the next guard or gathering, and spends it there
                boolean answer=guard||gather;int spare=smart&&!answer?1:0;
                @SuppressWarnings("unchecked") Map<String,Long> cd=(Map<String,Long>)a.get("cooldowns");
                if(!(smart&&guard&&in>FriendlyDuel.GUARD_UP-100)){
                    for(Ability ab:p.getAvailableAbilities())if(!done&&cd.getOrDefault(ab.id(),0L)==0&&ab.cost()<=p.getResource()&&ab.unlockLevel()<=p.getLevel()&&!ab.id().contains("focus")&&flow(g)>=Moves.flowCost(ab)+spare)done=RealTimeFightTest.tryAct(g,"ability:"+ab.id());
                    if(!done&&smart&&answer&&flow(g)>0)done=RealTimeFightTest.tryAct(g,"charge");
                }
            }
            if(!done&&ready&&!(smart&&guard))done=RealTimeFightTest.tryAct(g,"swing");
            bot.now+=50;if(!done)RealTimeFightTest.tryAct(g,"tick");
        }
    }
    /** The same hero with a weapon worth almost as much again as all their own strength. */
    private static GameSession armed(GameSession g,RealTimeFightTest bot){
        GameSave s=g.snapshot();GameSave.PlayerData p=s.player();
        GameSession n=GameSession.restore(new GameSave(s.schemaVersion(),new GameSave.PlayerData(p.name(),p.type(),p.level(),p.xp(),p.health(),p.resource(),p.coins(),p.potions(),(int)(g.player().getAttackPower()*.8)),s.mode(),s.area(),s.room(),
            s.kills(),s.deaths(),s.towerFloor(),s.towerBest(),s.cleared(),s.claimed(),s.inventory(),s.equipped(),s.log(),null),new Random(5));
        n.useClock(()->bot.now);n.command("rest","");return n;
    }
    @Test void skillDecidesTheDuelForEveryClass(){
        List<String> hall=new ArrayList<>();for(String home:List.of("cind","peaks"))for(PlayerClass type:PlayerClass.values())for(int level:new int[]{5,35,70})hall.add(home+":"+type+":"+level);
        int[] all=new int[5];List<String> wrong=Collections.synchronizedList(new ArrayList<>());
        hall.parallelStream().forEach(entry->{
            String[] who=entry.split(":");boolean peaks=who[0].equals("peaks");PlayerClass type=PlayerClass.valueOf(who[1]);int level=Integer.parseInt(who[2]);
            int[] won=new int[5];long[] took=new long[5];
            for(PlayerClass foe:PlayerClass.values())for(int s=0;s<5;s++)for(int i=0;i<3;i++){
                RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(type,peaks,level,bot);if(i==2)g=armed(g,bot);GameSave was=g.snapshot();g.duel(hero(foe,i==1,i*40+5,bot));
                long from=bot.now;play(g,bot,s,new Random(i+s*31));took[s]+=bot.now-from;won[s]+=HeroStats.get(g.snapshot().claimed(),"duels");same(was,g);
            }
            System.out.printf("duel %s: strikes %d, buttons %d, dodges only %d, good %d, sharp %d of 12; seconds %d %d %d %d %d%n",entry,won[0],won[1],won[2],won[3],won[4],took[0]/12000,took[1]/12000,took[2]/12000,took[3]/12000,took[4]/12000);
            synchronized(all){for(int s=0;s<5;s++)all[s]+=won[s];}
            if(won[0]>0||won[1]>1||won[2]>won[4]||won[3]<5||won[4]<10)wrong.add(entry+" "+Arrays.toString(won));
        });
        assertEquals(List.of(),wrong);assertTrue(all[2]<all[3]&&all[3]<all[4],"reading the guard beats only dodging: "+Arrays.toString(all));
    }
}
