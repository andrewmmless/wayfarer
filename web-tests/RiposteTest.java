import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
/** A parry is the best moment in a fight: it cuts straight back and feeds the Flow. */
class RiposteTest {
    long now=1_000_000;
    @Test void aParryStrikesBack(){
        GameSession g=NinePeaksTest.disciple(PlayerClass.WARRIOR,1);g.useClock(()->now);g.command("tutorial","");g.command("act","tick"); // the wolf's first blow is a quick one
        long in=((Number)g.fightView().get("strikeIn")).longValue();now+=in-200;
        g.command("act","swing");int hp=g.player().getHealth(),foe=g.snapshot().battle().health(),flow=((Number)g.fightView().get("flow")).intValue();
        now+=200+RealTime.GRACE;g.command("act","tick");
        assertEquals(hp,g.player().getHealth(),"parried");
        assertTrue(g.snapshot().battle().health()<foe,"the riposte lands");
        assertTrue(((Number)g.fightView().get("flow")).intValue()>flow||flow==RealTime.FLOW_MAX);
        assertTrue(String.valueOf(g.view().get("log")).contains("Riposte!"));
    }
}
