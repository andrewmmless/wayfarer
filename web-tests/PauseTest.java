import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Opening a menu in a fight stops its clock: nothing lands meanwhile, and nothing is dodged by it either. */
class PauseTest {
    long now=5_000_000;
    private GameSession fight(){GameSession g=NinePeaksTest.disciple(PlayerClass.WARRIOR,3);g.useClock(()->now);g.command("tutorial","");g.command("act","tick");return g;}
    private static long in(GameSession g,String key){return ((Number)FlowTest.act(g).get(key)).longValue();}

    @Test void aPausedFightWaitsHoweverLongTheMenuIsOpen(){
        for(long away:new long[]{3000,RealTime.STALE-1000,RealTime.STALE+60_000,3_600_000}){
            GameSession g=fight();now+=500;g.command("act","dodge");now+=100;
            long strike=in(g,"strikeIn"),dodge=in(g,"dodgeIn");int health=g.snapshot().player().health();assertTrue(strike>0&&dodge>0);
            g.command("act","pause");now+=away;g.command("act","tick");
            assertEquals(health,g.snapshot().player().health(),"no blow lands on a menu, away "+away);
            assertEquals(strike,in(g,"strikeIn"),"the blow is exactly as near as it was, away "+away);assertEquals(dodge,in(g,"dodgeIn"));
        }
    }
    @Test void pausingDoesNotSaveYouFromABlowAlreadyDue(){
        int hit=0;
        for(int i=0;i<12;i++){GameSession g=fight();int before=g.snapshot().player().health();now+=in(g,"strikeIn")+RealTime.GRACE+50;g.command("act","pause");if(g.snapshot().player().health()<before)hit++;}
        assertTrue(hit>0,"a blow that was due lands before the pause");
    }
    @Test void earningsSurviveAndASecondPauseChangesNothing(){
        GameSession g=fight();now+=RealTime.SWING;g.command("act","swing");long flow=in(g,"flow"),strike=in(g,"strikeIn");
        g.command("act","pause");now+=4000;g.command("act","pause");now+=9000;g.command("act","tick");
        assertEquals(flow,in(g,"flow"));assertEquals(strike,in(g,"strikeIn"));
        assertTrue(g.snapshot().claimed().stream().noneMatch(f->f.startsWith("rt:paused:")));
    }
    @Test void onlyAFightCanBePaused(){assertThrows(IllegalArgumentException.class,()->NinePeaksTest.disciple(PlayerClass.MAGE,3).command("act","pause"));}
}
