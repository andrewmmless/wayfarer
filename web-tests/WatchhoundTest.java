import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** The Blighted Watchhound fights its own way, and changes when hurt. */
class WatchhoundTest {
    @Test void bitesThenGathersAndDoublesItsBitesWhenHurt(){
        Enemy e=new Enemy("Blighted Watchhound",6,200,10,2,1,2,10,10).asBoss();
        List<Enemy.Move> fresh=new ArrayList<>();for(int r=1;r<=4;r++)fresh.add(e.move(r));
        assertEquals(List.of(Enemy.Move.ATTACK,Enemy.Move.ATTACK,Enemy.Move.CHARGE,Enemy.Move.HEAVY),fresh);
        e.restoreHealth(90);
        List<Enemy.Move> hurt=new ArrayList<>();for(int r=1;r<=3;r++)hurt.add(e.move(r));
        assertEquals(List.of(Enemy.Move.FRENZY,Enemy.Move.CHARGE,Enemy.Move.HEAVY),hurt);
        Enemy other=new Enemy("Timberline Packleader",4,200,10,2,1,2,10,10).asBoss();
        assertEquals(Enemy.Move.HEAVY,other.move(1),"the others are unchanged");
    }
}
