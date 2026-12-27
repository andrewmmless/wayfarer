import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** The guest at a road's middle stop: a trade for the spring or cache, settled when you set out. */
class WaystopTest {
    private static GameSession at(int route,int seed,int health){
        SubArea a=SubArea.get(route);Player p=PlayerClass.WARRIOR.create("W");p.setLevel(a.minLevel());p.setHealth(health>0?health:p.getMaxHealth());p.setResource(5);
        GameSave s=new GameSession(p,new Random(1)).snapshot();
        return GameSession.restore(new GameSave(1,s.player(),"SHRINE",a.area(),2,0,0,0,0,Set.of(),Set.of("route:active:"+route,"mission:enabled","foe:seed:"+seed,Kingdoms.ORIGIN+a.area().getKingdom()),List.of(),Map.of(),List.of(),null),new Random(1));
    }
    private static int seedFor(String id,int route){for(int s=0;s<500;s++)if(Waystop.guest(Set.of("foe:seed:"+s),SubArea.get(route)).equals(id))return s;throw new AssertionError(id+" never comes");}
    @Test void everyGuestComesAndUsesUpTheStop(){
        for(int route:new int[]{0,7,12,20,24})for(String id:Waystop.ids()){
            GameSession g=at(route,seedFor(id,route),20);@SuppressWarnings("unchecked") Map<String,Object> v=(Map<String,Object>)g.view().get("guest");assertEquals(id,v.get("id"));
            int hp=g.player().getHealth(),xp=g.player().getXp(),pot=g.player().getPotions(),res=g.player().getResource();Set<String> before=new HashSet<>(g.snapshot().claimed());
            g.command("guest","");assertEquals("TRAIL",g.snapshot().mode());assertFalse(g.view().containsKey("guest"));
            boolean changed=g.player().getHealth()>hp||g.player().getXp()>xp||g.player().getPotions()>pot||g.player().getResource()>res||g.snapshot().claimed().contains(Waystop.EDGE)||!before.containsAll(g.snapshot().claimed());
            assertTrue(changed,id+" gives something");
            assertThrows(IllegalArgumentException.class,()->g.command("guest",""),"once only");assertThrows(IllegalArgumentException.class,()->g.command("spring",""),"instead of the spring");
        }
    }
    @Test void theGuestDoesNotChangeOnReloadButDoesFromWalkToWalk(){
        GameSession g=at(12,77,0);Object first=g.view().get("guest");assertEquals(first,GameSession.restore(g.snapshot(),new Random(9)).view().get("guest"));
        Set<String> seen=new HashSet<>();for(int s=0;s<40;s++)seen.add(Waystop.guest(Set.of("foe:seed:"+s),SubArea.get(12)));assertEquals(Waystop.ids(),seen);
    }
    @Test void helpEndsWithTheRoad(){
        GameSession g=at(0,seedFor("smith",0),0);g.command("guest","");assertEquals(Waystop.EDGE_SCALE,Waystop.strikeScale(g.snapshot().claimed()));
        g.command("town","");g.command("adventure","WHISPERING_WOODS:0");assertEquals(1,Waystop.strikeScale(g.snapshot().claimed()));
    }
    @Test void everyGuestHasAPicture()throws Exception{
        String art=Files.readString(Path.of("resources/static/play/art-manifest.js"));
        for(int route:new int[]{0,12,24})for(String id:Waystop.ids())assertTrue(art.contains("\""+Waystop.view(Set.of("foe:seed:"+seedFor(id,route)),SubArea.get(route)).get("art")+"\""),id);
    }
    /** No guest makes the rest of a road clearly easier or harder than the spring does, for a hurt hero of any class. */
    @Test void noGuestIsTheOnlyRightAnswer(){
        Map<String,Integer> wins=new TreeMap<>();int n=0;
        for(int route:new int[]{4,8,16,20})for(PlayerClass type:PlayerClass.values())for(int seed=0;seed<3;seed++){n++;
            for(String choice:List.of("spring","cache","healer","smith","cook","trainer","teller","forager")){
                boolean guest=Waystop.ids().contains(choice);SubArea a=SubArea.get(route);Player p=type.create("B");p.setLevel(a.minLevel()+1);p.setHealth(p.getMaxHealth()*6/10);p.setResource(p.getMaxResource()/3);p.setPotions(1);
                GameSave s=new GameSession(p,new Random(1)).snapshot();int lv=a.minLevel();Equipment w=new Equipment("w","w",Equipment.Slot.WEAPON,Equipment.Rarity.COMMON,lv,2+lv/3,0),c=new Equipment("c","c",Equipment.Slot.ARMOUR,Equipment.Rarity.COMMON,lv,2+lv/3,0);
                GameSession g=GameSession.restore(new GameSave(1,s.player(),"SHRINE",a.area(),2,0,0,0,0,Set.of(),Set.of("route:active:"+route,"mission:enabled","foe:seed:"+(guest?seedFor(choice,route):seed),Kingdoms.ORIGIN+a.area().getKingdom()),List.of(w,c),Map.of(Equipment.Slot.WEAPON,"w",Equipment.Slot.ARMOUR,"c"),List.of(),null),new Random(seed));
                RealTimeFightTest bot=new RealTimeFightTest();g.useClock(()->bot.now);Random r=new Random(seed*31L+route);
                g.command(guest?"guest":choice,"");
                for(int i=0;i<200;i++){String m=g.snapshot().mode();if(m.equals("COMPLETE")){wins.merge(choice,1,Integer::sum);break;}if(m.equals("DEFEAT")||m.equals("TOWN"))break;
                    switch(m){case "TRAIL"->g.command("continue","");case "OBJECTIVE"->g.command("objective","");default->bot.fight(g,.6,r);}}
            }}
        System.out.println("Waystop wins of "+n+": "+wins);
        int spring=wins.getOrDefault("spring",0);for(String id:Waystop.ids())assertTrue(wins.getOrDefault(id,0)<=spring+n/8,id+" beats the spring: "+wins);
        assertTrue(spring>=n*6/10,"the plain choice is enough: "+wins);
    }
}
