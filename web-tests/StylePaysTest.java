import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/** Playing well pays, playing simply still works: four ways of fighting the same foes (StyleSurvey). The first foes are gentle with everyone. */
class StylePaysTest {
    @Test void readingAFoeBeatsHammeringTheButton(){
        List<String> jobs=new ArrayList<>();for(String b:List.of("ordinary","guardian"))for(String k:List.of("cinder","peaks"))for(int l:new int[]{6,20,35,50})jobs.add(b+" "+k+" "+l);
        List<String> bad=jobs.parallelStream().flatMap(j->{String[] w=j.split(" ");boolean boss=w[0].equals("guardian");int level=Integer.parseInt(w[2]);
            Map<StyleSurvey.Style,double[]> m=new EnumMap<>(StyleSurvey.Style.class);for(StyleSurvey.Style s:StyleSurvey.Style.values())m.put(s,StyleSurvey.run(w[1].equals("peaks"),level,boss,s,2));
            double[] mash=m.get(StyleSurvey.Style.MASH),dodge=m.get(StyleSurvey.Style.DODGE),read=m.get(StyleSurvey.Style.READ);List<String> o=new ArrayList<>();
            if(mash[2]>=100&&mash[0]<1.4*dodge[0])o.add(j+": hammering is nearly as quick"); // a hammerer who loses has a short fight, not a quick one
            if(dodge[2]<100||read[2]<100)o.add(j+": good play loses");
            if(dodge[1]>40||read[1]>40)o.add(j+": good play is still beaten up");
            if((boss||level>=20)&&mash[1]<dodge[1]+3)o.add(j+": hammering costs nothing");
            if(boss&&level>=20&&(dodge[0]<10||dodge[0]>32))o.add(j+": a guardian lasts "+dodge[0]+" s");
            if(!boss&&dodge[0]>9)o.add(j+": an ordinary foe drags on for "+dodge[0]+" s");
            return o.stream();}).toList();
        assertTrue(bad.isEmpty(),bad.toString());
    }
}
