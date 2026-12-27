import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
class RoadEventsTest {
    @Test void everyChoiceResolvesWithoutKillingAndInvalidOnesAreRejected(){
        for(String id:RoadEvents.ids())for(String choice:RoadEvents.choices(id))for(int seed=0;seed<12;seed++){
            Player p=new Warrior("Test");p.setHealth(3);
            String text=RoadEvents.resolve(id,choice,p,new Random(seed));
            assertFalse(text.isBlank());assertTrue(p.getHealth()>=1);
            if(!Set.of("leave","ignore").contains(choice))assertNotEquals("You continue on your way.",text,id+":"+choice+" does nothing");
        }
        assertFalse(RoadEvents.valid("merchant","aid"));assertFalse(RoadEvents.valid("nope","help"));
    }
    /** The words are in the client and the outcomes here: every event and choice must exist on both sides. */
    @Test void clientAndServerOfferTheSameChoices()throws Exception{
        String js=Files.readString(Path.of("resources/static/play/core.js"));js=js.substring(js.indexOf("const ROAD_EVENTS=["));js=js.substring(0,js.indexOf("\n];"));
        Map<String,Set<String>> client=new HashMap<>();Map<String,Integer> perLand=new HashMap<>();
        for(String line:js.split("\n")){Matcher id=Pattern.compile("\\{id:'(\\w+)',(?:land:'(\\w+)')?").matcher(line);if(!id.find())continue;
            Set<String> c=new HashSet<>();Matcher m=Pattern.compile("\\['(\\w+)','").matcher(line.substring(line.indexOf("choices:")));while(m.find())c.add(m.group(1));
            client.put(id.group(1),c);perLand.merge(String.valueOf(id.group(2)),1,Integer::sum);}
        Map<String,Set<String>> server=new HashMap<>();for(String id:RoadEvents.ids())server.put(id,new HashSet<>(RoadEvents.choices(id)));
        assertEquals(server,client);assertTrue(perLand.get("cindergard")>=6&&perLand.get("ninepeaks")>=6&&perLand.get("wilds")>=4,""+perLand);
    }
    /** No choice pays far more than the rest, at a low and a high level: on average about one fight's XP and a few coins. */
    @Test void rewardsStayModest(){
        for(int level:new int[]{5,45})for(String id:RoadEvents.ids())for(String choice:RoadEvents.choices(id)){double xp=0,coins=0;int n=200;
            for(int s=0;s<n;s++){Player p=new Warrior("T");p.setLevel(level);p.addCoins(50);int x=p.getXp(),c=p.getCoins(),l=p.getLevel();RoadEvents.resolve(id,choice,p,new Random(s*31L));if(p.getLevel()==l)xp+=p.getXp()-x;coins+=p.getCoins()-c;}
            assertTrue(xp/n<=Balance.enemyXp(level)*1.05,id+":"+choice+" xp "+xp/n);assertTrue(coins/n<=3*(4+level),id+":"+choice+" coins "+coins/n);}
    }
    @Test void dailyCapStopsFarming(){
        GameSession game=new GameSession(new Mage("Test"),new Random(1));
        for(int i=0;i<RoadEvents.DAILY_CAP;i++)game.command("event","pup:follow");
        assertThrows(IllegalArgumentException.class,()->game.command("event","pup:follow"));
        assertThrows(IllegalArgumentException.class,()->game.command("event","pup:bogus"));
    }
}
