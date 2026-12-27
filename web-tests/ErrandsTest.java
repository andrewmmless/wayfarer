import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Errands: a few won fights, a tale, a small reward, and a follower who becomes what you ask of them. */
class ErrandsTest {
    private static final Gathering G=Gathering.MINING;
    private static Set<String> with(Player p){Set<String> f=new HashSet<>();Crew.recruit("MINING",p,f);return f;}
    private static void win(Set<String> f,int n){for(int i=0;i<n;i++){Crew.afterVictory(f);Errands.afterVictory(f);}}
    @Test void theyGoComeBackAndTellYou(){
        Player p=CrewTest.hero(20,1000);Set<String> f=with(p);
        assertThrows(IllegalArgumentException.class,()->Errands.send("FISHING:market",f),"not yours yet");assertThrows(IllegalArgumentException.class,()->Errands.send("MINING:steal",f));assertThrows(IllegalArgumentException.class,()->Errands.send("x",f));
        Errands.send("MINING:market",f);assertThrows(IllegalArgumentException.class,()->Errands.send("MINING:help",f),"one at a time");
        win(f,Errands.FIGHTS-1);assertThrows(IllegalArgumentException.class,()->Errands.hear("MINING",p,f),"still away");assertEquals(0,G.owned(f,0),"no fetching while away");
        assertTrue(Errands.afterVictory(f).isPresent());int coins=p.getCoins();String tale=Errands.hear("MINING",p,f);
        assertTrue(tale.contains("Tamsin")||tale.contains("Wil")||tale.contains("Odo"),tale);assertEquals(14,p.getCoins()-coins);
        assertThrows(IllegalArgumentException.class,()->Errands.hear("MINING",p,f),"told once");
    }
    @Test void theyBecomeWhatYouAskOfThem(){
        Player p=CrewTest.hero(20,1000);Set<String> f=with(p);assertEquals("New to all this.",Errands.nature(f,G));Set<String> tales=new HashSet<>();
        for(int i=0;i<15;i++){Errands.send("MINING:help",f);win(f,Errands.FIGHTS);tales.add(Errands.hear("MINING",p,f));}
        assertTrue(Errands.nature(f,G).startsWith("Your right hand: kind"),Errands.nature(f,G));assertTrue(tales.size()>=7,"six tales, then a short word");
        assertEquals(15,Errands.done(f,G,"help"));assertEquals(1,f.stream().filter(x->x.startsWith("grown:MINING:")).count());
    }
    /** All three at the market forever is a trickle beside the fights that pay for it. */
    @Test void neverAFarm(){
        for(int level:new int[]{5,20,40}){Player p=CrewTest.hero(level,5000);Set<String> f=with(p);Crew.recruit("FISHING",p,f);Crew.recruit("FORAGING",p,f);
            int start=p.getCoins();for(int i=0;i<20;i++){for(Gathering g:Gathering.values())Errands.send(g+":market",f);win(f,Errands.FIGHTS);for(Gathering g:Gathering.values())Errands.hear(g.name(),p,f);}
            double perFight=(p.getCoins()-start)/(20.0*Errands.FIGHTS);Area land=level<=5?Area.WHISPERING_WOODS:level<=20?Area.FORGOTTEN_RUINS:Area.DRAGONS_SPIRE;Random r=new Random(1);double won=0;for(int i=0;i<200;i++)won+=Campaign.encounter(land,level,false,r,0).rollCoinReward(r)/200.0;
            System.out.println("Errands at level "+level+": "+perFight+" coins a fight, the fight itself "+won);assertTrue(perFight<=won*.5,"level "+level+": "+perFight);}
    }
    @Test void throughTheGame(){
        GameSession g=NinePeaksTest.disciple(PlayerClass.ROGUE,3);g.player().setLevel(10);g.player().setCoins(500);g.command("tutorial","");
        RealTimeFightTest bot=new RealTimeFightTest();g.useClock(()->bot.now);Random r=new Random(1);bot.fight(g,.9,r);if(!g.snapshot().mode().equals("TOWN"))g.command("town","");
        g.command("recruit","FORAGING");g.command("errand","FORAGING:scout");assertThrows(IllegalArgumentException.class,()->g.command("errand_hear","FORAGING"));
        int had=Gathering.FORAGING.owned(g.snapshot().claimed(),0);
        for(int trip=0;trip<4&&g.snapshot().claimed().stream().noneMatch(f->f.equals("errand:FORAGING:scout:0"));trip++){g.command("rest","");g.command("adventure","CLOUDFOOT_VALLEY:12");
            for(int i=0;i<200;i++){String m=g.snapshot().mode();if(m.equals("COMPLETE")||m.equals("DEFEAT")||m.equals("TOWN"))break;switch(m){case "TRAIL"->g.command("continue","");case "OBJECTIVE"->g.command("objective","");case "SHRINE"->g.command("spring","");default->bot.fight(g,.9,r);}}
            g.command(g.snapshot().mode().equals("DEFEAT")?"recover":"town","");}
        g.command("errand_hear","FORAGING");assertTrue(Gathering.FORAGING.owned(g.snapshot().claimed(),0)>=had+2);
    }
}
