import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Secret realms: hidden until their road is cleared, one rule each, coins once, and nothing lost by failing. */
class SecretRealmsTest {
    private static GameSession hero(PlayerClass type,boolean peaks,int level,RealTimeFightTest bot){GameSession g=SideContentTest.hero(type,peaks,level,7);g.useClock(()->bot.now);g.command("rest","");return g;}
    private static boolean peaks(SecretRealms.Realm r){return r.route()>=12;}
    private static String go(SecretRealms.Realm r,String order){return r.id()+(r.kind()==SecretRealms.Kind.THRONES?":"+order:"");}
    private static boolean done(GameSession g,SecretRealms.Realm r){return g.snapshot().claimed().contains("realm:done:"+r.id());}
    private static Map<?,?> now(GameSession g){return (Map<?,?>)g.view().get("realm");}
    private static void clean(GameSession g){assertTrue(g.snapshot().claimed().stream().noneMatch(f->f.startsWith("rival:")||f.startsWith("realm:run:")),"nothing is left behind");}
    @Test void hiddenUntilTheRoadIsClearedAndOnlyInYourHomeland(){
        GameSession g=new GameSession(PlayerClass.WARRIOR.create("L"),new Random(1));
        for(SecretRealms.Realm r:SecretRealms.ALL)assertThrows(IllegalArgumentException.class,()->g.command("realm",go(r,"012")));clean(g);
        RealTimeFightTest bot=new RealTimeFightTest();GameSession c=hero(PlayerClass.WARRIOR,false,60,bot);
        assertEquals(3,((List<?>)c.view().get("realms")).size());assertThrows(IllegalArgumentException.class,()->c.command("realm","incense"));
        for(String bad:List.of("crowns","crowns:","crowns:001","crowns:01","nowhere",""))assertThrows(IllegalArgumentException.class,()->c.command("realm",bad),bad);clean(c);
    }
    @Test void everyFoeIsARealFoeOfItsHomeland(){
        for(SecretRealms.Realm r:SecretRealms.ALL){assertEquals(3,new HashSet<>(r.foes()).size());for(String f:r.foes())
            assertTrue(Campaign.REGIONS.stream().anyMatch(g->g.area().getKingdom().equals(SubArea.get(r.route()).area().getKingdom())&&(Arrays.asList(g.enemies()).contains(f)||g.boss().equals(f))),f);}
    }
    @Test void theCandleBurnsWhateverYouDoAndASaveKeepsIt(){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,false,60,bot);GameSave.PlayerData was=g.snapshot().player();
        g.command("realm","lamplighter");assertEquals(100000L,now(g).get("left"));bot.now+=55000;
        g=GameSession.restore(g.snapshot(),new Random(2));g.useClock(()->bot.now);assertEquals(45000L,now(g).get("left"));
        bot.now+=45000;g.command("act","swing");GameSave is=g.snapshot();assertEquals("TOWN",is.mode());assertTrue(is.log().get(is.log().size()-1).contains("candle"));
        assertEquals(was.coins(),is.player().coins());assertEquals(was.health(),is.player().health());assertEquals(was.potions(),is.player().potions());assertEquals(0,is.deaths());clean(g);assertFalse(done(g,SecretRealms.of("lamplighter")));
    }
    @Test void aTownFightDoesNotClaimToBeOnTheLastRoadWalked(){
        for(String[] c:new String[][]{{"realm","lamplighter"},{"bells",""}}){RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(PlayerClass.WARRIOR,false,60,bot);
            g.command("adventure","STONEFANG_CAVES:4");assertNotNull(g.view().get("route"));g.command("town","");g.command(c[0],c[1]);assertNull(g.view().get("route"),c[0]);}
    }
    @Test void giftsHelpOnlyTheFightsThatAreLeft(){
        Player p=PlayerClass.WARRIOR.create("T");p.setLevel(55);Set<String> f=new HashSet<>();SecretRealms.Realm r=SecretRealms.of("crowns");
        int plain=SecretRealms.start(r,"crowns:012",p,f,0).getMaxHealth();p.setHealth(1);SecretRealms.next(p,f);assertEquals(p.getMaxHealth(),p.getHealth(),"the first keeper heals");
        SecretRealms.start(r,"crowns:102",p,f,0);p.setHealth(1);Enemy e=SecretRealms.next(p,f);assertTrue(e.getMaxHealth()<plain*.7);assertTrue(p.getHealth()<p.getMaxHealth()/2);
    }
    @Test void skillWinsAndMashingDoesNot(){
        List<String> hall=new ArrayList<>();for(SecretRealms.Realm r:SecretRealms.ALL)for(PlayerClass t:PlayerClass.values())hall.add(r.id()+":"+t);
        List<String> wrong=Collections.synchronizedList(new ArrayList<>());
        hall.parallelStream().forEach(entry->{
            SecretRealms.Realm r=SecretRealms.of(entry.split(":")[0]);PlayerClass type=PlayerClass.valueOf(entry.split(":")[1]);double[] skill={0,.8,.97};int[] wins=new int[3];long[] took=new long[3];int runs=24;
            String[] orders={"012","120","201","210"};
            for(int s=0;s<3;s++)for(int i=0;i<runs;i++){RealTimeFightTest bot=new RealTimeFightTest();GameSession g=hero(type,peaks(r),r.level(),bot);int coins=g.snapshot().player().coins();
                g.command("realm",go(r,orders[i%4]));long from=bot.now;bot.fight(g,skill[s],new Random(i+s*97L));took[s]+=(bot.now-from)/1000;
                assertEquals("TOWN",g.snapshot().mode());clean(g);if(done(g,r))wins[s]++;assertEquals(coins+(done(g,r)?r.coins():0),g.snapshot().player().coins());
                if(done(g,r)&&i==0&&s==2){int c=g.snapshot().player().coins();g.command("realm",go(r,"012"));bot.fight(g,.97,new Random(5));assertEquals(c,g.snapshot().player().coins(),"coins come once");}}
            System.out.printf("realm %-11s %-7s mash %d, steady %d, sharp %d of %d, seconds %d %d %d%n",r.id(),type,wins[0],wins[1],wins[2],runs,took[0]/runs,took[1]/runs,took[2]/runs);
            if(wins[0]>runs/4||wins[1]<runs/2||wins[2]<runs*3/4)wrong.add(entry+Arrays.toString(wins));
        });
        assertTrue(wrong.isEmpty(),wrong.toString());
    }
}
