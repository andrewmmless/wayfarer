import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Ordinary foes on the early roads live long enough to strike back, and their guardian still lasts longer than they do. */
class RoadPaceTest {
    @Test void earlyFoesGetTheirStrikeIn(){
        List<String> bad=new ArrayList<>();
        for(int index:new int[]{0,1,2,3,12,13,14,15,16}){SubArea road=SubArea.get(index);int level=(road.minLevel()+road.maxLevel())/2,n=0,quick=0,bosses=0;long ms=0,boss=0;
            for(PlayerClass t:PlayerClass.values())for(int s=0;s<4;s++){
                RealTimeFightTest bot=new RealTimeFightTest();GameSession g=SideContentTest.hero(t,index>=12,level,s);g.useClock(()->bot.now);g.command("adventure",road.area().name()+":"+road.index());
                for(int i=0;i<40&&!List.of("COMPLETE","DEFEAT","TOWN").contains(g.snapshot().mode());i++){String m=g.snapshot().mode();
                    if(m.equals("TRAIL")){bot.now+=6000;g.command("continue","");}else if(m.equals("SHRINE"))g.command("spring","");else if(m.equals("OBJECTIVE"))g.command("objective","");
                    else{boolean b=g.view().get("enemy").toString().contains("boss=true");long from=bot.now;bot.fight(g,.9,new Random(s*7+i));long took=bot.now-from;
                        if(b){boss+=took;bosses++;}else{n++;ms+=took;if(took<RealTime.FIRST)quick++;}}}
                assertEquals("COMPLETE",g.snapshot().mode(),road.name()+" "+t);}
            if(quick*100/n>30)bad.add(road.name()+": "+quick*100/n+"% never struck");
            if(boss/bosses<ms/n*1.3)bad.add(road.name()+": the guardian falls as fast as its men");}
        assertTrue(bad.isEmpty(),bad.toString());
    }
}
