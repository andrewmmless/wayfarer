import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Beating a guardian is graded, and the journal keeps the best time. */
class BossGradeTest {
    long now=1_000_000;
    @Test void aGuardianWinIsGradedAndKept(){
        GameSession g=SideContentTest.hero(PlayerClass.WARRIOR,false,20,1);g.useClock(()->now);g.command("adventure","WHISPERING_WOODS:0");
        boolean boss=false;
        for(int i=0;i<4000&&!List.of("COMPLETE","DEFEAT","TOWN").contains(g.snapshot().mode());i++){String m=g.snapshot().mode();
            if(m.equals("TRAIL"))g.command("continue","");else if(m.equals("SHRINE"))g.command("spring","");else if(m.equals("OBJECTIVE"))g.command("objective","");
            else{boss|=g.view().get("enemy").toString().contains("boss=true");g.player().setHealth(g.player().getMaxHealth());now+=500;try{g.command("act","swing");}catch(IllegalArgumentException e){}}}
        assertTrue(boss,"met the guardian");
        String log=String.valueOf(g.view().get("log"));assertTrue(log.contains("Grade: "),log);
        var flags=g.snapshot().claimed();
        assertTrue(flags.stream().anyMatch(f->f.startsWith("best:Timberline Packleader:")),flags.toString());
        assertTrue(g.journal().toString().contains("best="),"the journal shows it");
        assertEquals(0,flags.stream().filter(f->f.startsWith("rt:")).count(),"nothing of the fight is left behind");
    }
    @Test void onlyAFasterWinIsANewBest(){
        Set<String> f=new HashSet<>();
        assertFalse(Journal.record(f,"Alpha Wolf",30,false),"a first win is not a record");
        assertFalse(Journal.record(f,"Alpha Wolf",40,true));assertTrue(f.contains("best:Alpha Wolf:30")&&f.contains("clean:Alpha Wolf"));
        assertTrue(Journal.record(f,"Alpha Wolf",20,false));assertTrue(f.contains("best:Alpha Wolf:20"));
    }
}
