import java.util.*;
/** Four ways to play the same fights, to see whether playing well pays. Used by StylePaysTest. */
final class StyleSurvey {
    enum Style{MASH,TECHS,DODGE,READ}
    long now=5_000_000L;int inputs;
    private boolean go(GameSession g,String v){try{g.command("act",v);if(!v.equals("tick"))inputs++;return true;}catch(IllegalArgumentException|IllegalStateException e){return false;}}
    private static long ms(Map<String,Object> a,String k){return a.get(k) instanceof Number n?n.longValue():0;}
    @SuppressWarnings("unchecked") void fight(GameSession g,Style s,Random r){
        go(g,"tick");long lastHit=0;
        for(int i=0;i<4000&&g.snapshot().mode().equals("COMBAT");i++){
            Map<String,Object> a=g.fightView();if(a==null)return;Player p=g.player();
            long in=ms(a,"strikeIn");boolean danger=Boolean.TRUE.equals(a.get("dangerous")),heavy=Boolean.TRUE.equals(a.get("heavy")),done=false,down=Boolean.TRUE.equals(a.get("down"));
            String next=String.valueOf(a.get("next"));boolean quick=danger&&(next.equals("ATTACK")||next.equals("FRENZY")),slip=r.nextDouble()<.1; // nobody is perfect
            if(p.getHealth()<p.getMaxHealth()*.35&&p.getPotions()>0&&ms(a,"potionIn")==0)done=go(g,"potion");
            if(!done&&s==Style.DODGE&&danger&&in<=150&&in>100&&!slip)done=go(g,"dodge");
            if(!done&&s==Style.READ&&danger&&!quick&&in<=150&&in>100&&!slip)done=go(g,"dodge");
            boolean hold=s==Style.READ&&quick&&!down&&in<1350&&!Boolean.TRUE.equals(a.get("counter"));
            if(!done&&hold&&in<=250&&in>200&&now-lastHit>=1200&&!slip){done=go(g,"swing");if(done)lastHit=now;}
            if(!done&&!hold&&ms(a,"swingIn")==0){
                if(s==Style.READ&&next.equals("CHARGE")&&in<1400&&ms(a,"flow")>=1&&go(g,"charge")){done=true;lastHit=now;}
                Map<String,Long> cd=(Map<String,Long>)a.get("cooldowns");
                if(s!=Style.MASH&&!down)for(Ability ab:p.getAvailableAbilities())if(!done&&cd.getOrDefault(ab.id(),0L)==0&&ab.cost()<=p.getResource()&&ab.unlockLevel()<=p.getLevel()&&!ab.id().contains("focus")&&((Number)a.get("flow")).intValue()>=Moves.flowCost(ab)&&go(g,"ability:"+ab.id())){done=true;lastHit=now;}
                if(!done&&go(g,"swing")){done=true;lastHit=now;}
            }
            now+=50;if(!done)go(g,"tick");
        }
    }
    /** Seconds a fight, health lost a fight (percent), wins (percent), presses a second. */
    static double[] run(boolean peaks,int level,boolean boss,Style s,int seeds){
        double t=0,lost=0,won=0,press=0;int n=0;
        SubArea road=SubArea.ALL.stream().filter(x->x.area().getKingdom().equals(peaks?"ninepeaks":"cindergard")&&level>=x.minLevel()&&level<=x.maxLevel()).findFirst().orElseThrow();
        for(PlayerClass c:PlayerClass.values())for(int k=0;k<seeds;k++){
            StyleSurvey me=new StyleSurvey();GameSession g=SideContentTest.hero(c,peaks,level,k);g.useClock(()->me.now);g.command("adventure",road.area().name()+":"+road.index());Random r=new Random(k*31L+level);
            for(int i=0;i<40&&!List.of("COMPLETE","DEFEAT","TOWN").contains(g.snapshot().mode());i++){String m=g.snapshot().mode();
                if(m.equals("TRAIL")){me.now+=6000;g.command("continue","");}else if(m.equals("SHRINE"))g.command("spring","");else if(m.equals("OBJECTIVE"))g.command("objective","");
                else{boolean b=g.view().get("enemy").toString().contains("boss=true");Player p=g.player();if(b==boss)p.setHealth(p.getMaxHealth());
                    long from=me.now;int h=p.getHealth(),in=me.inputs,pots=p.getPotions();me.fight(g,b==boss?s:Style.DODGE,r);
                    if(b==boss){n++;double sec=(me.now-from)/1000.0;t+=sec;press+=(me.inputs-in)/sec;lost+=100.0*(h-g.player().getHealth())/p.getMaxHealth()+40*(pots-Math.min(pots,g.player().getPotions()));if(!g.snapshot().mode().equals("DEFEAT"))won++;}}}
        }
        return new double[]{t/n,lost/n,100*won/n,press/n};
    }
}
