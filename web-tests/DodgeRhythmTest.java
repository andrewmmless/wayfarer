import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** A dodge tapped on a rhythm must not be a defence: one wasted dodge is forgiven, a second in a row takes longer to recover. */
class DodgeRhythmTest {
    long now=1_000_000;
    GameSession wolf(){GameSession g=NinePeaksTest.disciple(PlayerClass.WARRIOR,1);g.useClock(()->now);g.command("tutorial","");g.command("act","tick");return g;}
    static long dodgeIn(GameSession g){return ((Number)g.fightView().get("dodgeIn")).longValue();}
    static boolean dodge(GameSession g){try{g.command("act","dodge");return true;}catch(IllegalArgumentException e){return false;}}
    @Test void theSecondWastedDodgeInARowLocksLonger(){
        GameSession g=wolf(); // the first blow is FIRST ms away
        assertTrue(dodge(g));assertEquals(RealTime.DODGE_COOLDOWN,dodgeIn(g),"one mistimed press is forgiven");
        now+=RealTime.DODGE_COOLDOWN;assertTrue(dodge(g));assertEquals(RealTime.DODGE_WHIFF,dodgeIn(g));
        now+=RealTime.DODGE_COOLDOWN;assertFalse(dodge(g),"still recovering");
    }
    @Test void aDodgeThatAvoidsABlowRecoversQuickly(){
        GameSession g=wolf();dodge(g);now+=RealTime.DODGE_COOLDOWN; // waste one
        long in=((Number)g.fightView().get("strikeIn")).longValue();now+=in-200;assertTrue(dodge(g));
        assertEquals(RealTime.DODGE_COOLDOWN,dodgeIn(g),"it is about to avoid the blow");
        int hp=g.player().getHealth();now+=200+RealTime.GRACE;g.command("act","tick");assertEquals(hp,g.player().getHealth());
        assertEquals(Math.max(0,RealTime.DODGE_COOLDOWN-200-RealTime.GRACE),dodgeIn(g),"still the short recovery once the blow is past");
    }
    @Test void aRhythmGetsHit(){
        GameSession g=wolf();int hp=g.player().getHealth();
        for(int i=0;i<400&&g.snapshot().mode().equals("COMBAT")&&g.player().getHealth()==hp;i++){if(dodgeIn(g)==0)dodge(g);now+=50;g.command("act","tick");}
        assertTrue(g.player().getHealth()<hp,"tapping dodge without looking is not a defence");
    }
}
