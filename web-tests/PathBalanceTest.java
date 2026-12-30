import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
/**
 * Neither homeland is the quick one. A steady bot plays each homeland's own round for a while: three foes in the open, then its practice.
 * The Nine Peaks sit where they stand every other time and walk to a vein otherwise; Cindergard always walks to a shrine and keeps a vow.
 * Walking and the practice itself are counted in seconds, as measured on the map.
 */
class PathBalanceTest {
    static final int BETWEEN=8,WALK=28,SIT=20,PRAY=26,ROUNDS=6;
    private static double[] perMinute(boolean peaks,PlayerClass t,int level,int seed){
        RealTimeFightTest bot=new RealTimeFightTest();GameSession g=SideContentTest.hero(t,peaks,level,seed);g.useClock(()->bot.now);
        Area area=Arrays.stream(Area.values()).filter(a->a.getKingdom().equals(peaks?"ninepeaks":"cindergard")&&level>=a.getMinLevel()&&level<=a.getMaxLevel()).findFirst().orElseThrow();
        List<KingdomData.Place> places=PathPractice.of(g.snapshot().claimed()).places().stream().filter(p->p.area()==area).toList();
        KingdomData.Habitat h=WildFight.habitats().stream().filter(x->x.area()==area).findFirst().orElseThrow();
        if(!peaks)for(KingdomData.Place p:places)for(int n=0;n<8&&!g.snapshot().claimed().contains("pp:lit:"+p.id());n++){g.command("rest","");g.command("wild","shrine:"+p.id());bot.fight(g,.85,new Random(seed+n));} // won back beforehand
        long from=bot.now;int fights=0;double xp=0;int own=peaks?Ascension.insight(g.snapshot().claimed()):0;double gift=0;
        for(int r=0;r<ROUNDS;r++){
            if(!peaks&&g.view().get("ranks") instanceof Map<?,?> m&&((Map<?,?>)m.get("vows")).get("now")==null){for(String v:List.of("sober","stand","light"))try{g.command("vow",v);break;}catch(RuntimeException e){}}
            for(int i=0;i<PathPractice.WINS;i++){double b=total(g);g.command("wild","foe:"+h.id()+":"+(fights++%h.foes().size()));bot.fight(g,.85,new Random(seed*31L+fights));bot.now+=BETWEEN*1000L;xp+=total(g)-b;}
            boolean place=!peaks||r%2==1;double b=total(g);int f=res(g,peaks);
            if(PathPractice.unsettled(g.snapshot().claimed())>0)continue;
            if(place)bot.now+=WALK*1000L;g.command("practice",place?places.get(r%places.size()).id():"");bot.now+=(peaks?SIT:PRAY)*1000L;g.command("practice_done","80");xp+=total(g)-b;gift+=res(g,peaks)-f;}
        double minutes=(bot.now-from)/60000.0;return new double[]{xp/minutes/Balance.enemyXp(level),gift/minutes};
    }
    private static int res(GameSession g,boolean peaks){return peaks?Ascension.insight(g.snapshot().claimed()):Ranks.faith(g.snapshot().claimed());}
    private static double total(GameSession g){GameSave.PlayerData p=g.snapshot().player();double t=p.xp();for(int l=1;l<p.level();l++)t+=Balance.xpNeeded(l);return t;}
    @Test void bothHomelandsLevelAtAboutTheSamePace(){
        List<String> bad=new ArrayList<>();
        for(int level:new int[]{8,22,38,52}){double[] sum=new double[2];
            for(int k=0;k<2;k++)for(PlayerClass t:PlayerClass.values())for(int s=0;s<3;s++)sum[k]+=perMinute(k==1,t,level,s)[0]/12;
            System.out.printf("pace lv %d: Cindergard %.2f, Nine Peaks %.2f fights' worth of XP a minute%n",level,sum[0],sum[1]);
            if(sum[0]/sum[1]>1.25||sum[1]/sum[0]>1.25)bad.add(level+": "+Arrays.toString(sum));}
        assertTrue(bad.isEmpty(),bad.toString());
    }
    /** A finished road, walked at the same pace, pays about as well as the open country with its practice: neither is the farm. */
    @Test void theOpenCountryIsNoFarm(){
        List<String> bad=new ArrayList<>();
        for(boolean peaks:new boolean[]{false,true})for(int n:new int[]{1,4,7,10}){
            SubArea road=SubArea.get(n+(peaks?12:0));int level=(road.minLevel()+road.maxLevel())/2;double open=0,by=0;int c=0;
            for(PlayerClass t:PlayerClass.values())for(int s=0;s<2;s++){open+=perMinute(peaks,t,level,s)[0];c++;
                RealTimeFightTest bot=new RealTimeFightTest();GameSession g=SideContentTest.hero(t,peaks,level,s);g.useClock(()->bot.now);long from=bot.now;double b=total(g);
                g.command("adventure",road.area().name()+":"+road.index());
                for(int i=0;i<40&&!List.of("COMPLETE","DEFEAT","TOWN").contains(g.snapshot().mode());i++){String m=g.snapshot().mode();
                    if(m.equals("TRAIL")){bot.now+=BETWEEN*1000L;g.command("continue","");}else if(m.equals("SHRINE"))g.command("spring","");else if(m.equals("OBJECTIVE"))g.command("objective","");else bot.fight(g,.85,new Random(s));}
                bot.now+=15_000L;by+=(total(g)-b)/((bot.now-from)/60000.0)/Balance.enemyXp(level);} // reading the summary and setting out again
            System.out.printf("road %-24s lv %d: road %.2f, open country %.2f%n",road.name(),level,by/c,open/c);
            if(open/by>1.25)bad.add(road.name()+" "+open/by);}
        assertTrue(bad.isEmpty(),bad.toString());
    }
}
