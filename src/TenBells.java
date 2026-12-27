import java.util.*;

/**
 * Ten Bells: one optional climb a week, the same ten foes in the same order for everyone. They come one after another with only
 * a breath between, and the score is how many you put down. Foes match your own level, so the score measures play, not grinding.
 * Nothing is lost by failing or skipping it, and it can be tried as often as you like; coins come once a week at each mark.
 * Flags: "bells:run:week:rung" during a run, "bells:best:week:rung:seconds" and "bells:paid:week:mark" for the week's record.
 */
final class TenBells {
    private TenBells(){}
    static final int LEVEL=10,ROUNDS=10,DRAUGHTS=2;
    /** Practice-fight ids 250 to 259, one for each bell. */
    static final int ID=250;
    static final int[] MARKS={3,6,10},COINS={40,70,120};
    private static final double BREATH=.1;
    static boolean is(int practice){return practice>=ID&&practice<ID+ROUNDS;}
    private static boolean captain(int round){return round==4||round==9;}

    /** The week's ten names, drawn from every land a hero can see; the fifth and tenth are great foes. */
    static List<String> foes(long week){
        Random r=new Random(week*7919+17);List<String> common=new ArrayList<>(),great=new ArrayList<>();
        for(Campaign.Region g:Campaign.REGIONS){if(KingdomData.kingdom(g.area().getKingdom()).hidden())continue;great.add(g.boss());for(String n:g.enemies())if(!common.contains(n))common.add(n);}
        Collections.shuffle(common,r);Collections.shuffle(great,r);List<String> out=new ArrayList<>();
        for(int i=0;i<ROUNDS;i++)out.add(captain(i)?great.remove(0):common.remove(0));
        return out;
    }
    static Enemy foe(long week,int round,int level){
        double health=(1.4+.4*round)*(captain(round)?1.35:1),attack=1.15+.33*round;
        Enemy e=new Enemy(foes(week).get(round),level,(int)(Balance.enemyHealth(level)*health),(int)((9+2*(level-1))*attack),4+level,0,0,0,0);
        Weakness.apply(e);return captain(round)?e.asBoss():e;
    }
    private static Optional<long[]> read(Set<String> flags,String prefix){
        return flags.stream().filter(f->f.startsWith(prefix)).findFirst().map(f->Arrays.stream(f.substring(prefix.length()).split(":")).mapToLong(Long::parseLong).toArray());
    }
    static boolean running(Set<String> flags){return flags.stream().anyMatch(f->f.startsWith("bells:run:"));}
    /** Sets the hero at the gate, fresh, with two draughts. The caller has already noted what to give back. */
    static Enemy start(Player p,Set<String> flags,long now){
        CoopDungeon.require(p.getLevel()>=LEVEL,"The bell-keeper takes fighters from level "+LEVEL+".");
        long week=Festivals.week(now);flags.removeIf(f->f.startsWith("bells:run:"));flags.add("bells:run:"+week+":0");
        p.clearStatuses();p.setHealth(p.getMaxHealth());p.setResource(p.getMaxResource());p.setPotions(DRAUGHTS);
        return foe(week,0,p.getLevel());
    }
    /** After a win: the next foe, or null once the tenth is down. */
    static Enemy next(Player p,Set<String> flags){
        long[] run=read(flags,"bells:run:").orElseThrow();int rung=(int)run[1]+1;
        flags.removeIf(f->f.startsWith("bells:run:"));flags.add("bells:run:"+run[0]+":"+rung);
        if(rung>=ROUNDS)return null;
        p.clearStatuses();
        p.setHealth(Math.min(p.getMaxHealth(),p.getHealth()+(int)Math.round(p.getMaxHealth()*BREATH)));
        p.setResource(Math.min(p.getMaxResource(),p.getResource()+p.getMaxResource()/4));
        return foe(run[0],rung,p.getLevel());
    }
    /** Ends a run and keeps the week's best: more bells, then less time. The first line is the tally. */
    static List<String> finish(Player p,Set<String> flags,long seconds){
        long[] run=read(flags,"bells:run:").orElseThrow();long week=run[0];int rung=(int)run[1];
        flags.removeIf(f->f.startsWith("bells:run:")||(f.startsWith("bells:best:")||f.startsWith("bells:paid:"))&&!f.split(":")[2].equals(""+week));
        String key="bells:best:"+week+":";long[] best=read(flags,key).orElse(new long[]{0,0});
        boolean better=rung>best[0]||rung>0&&rung==best[0]&&seconds<best[1];
        if(better){flags.removeIf(f->f.startsWith(key));flags.add(key+rung+":"+seconds);}
        HeroStats.max(flags,"bells",rung);
        int coins=0;for(int i=0;i<MARKS.length;i++)if(rung>=MARKS[i]&&flags.add("bells:paid:"+week+":"+MARKS[i]))coins+=COINS[i];
        if(coins>0)p.addCoins(coins);
        List<String> out=new ArrayList<>();
        out.add((rung==0?"No bell rung this time.":rung==ROUNDS?"All ten bells rung, in "+clock(seconds)+".":rung+(rung==1?" bell":" bells")+" rung, in "+clock(seconds)+".")+(better?" Your best this week.":"")+(coins>0?" +"+coins+" coins.":""));
        return out;
    }
    static String clock(long seconds){return seconds/60+":"+String.format("%02d",seconds%60);}
    static Map<String,Object> view(Player p,Set<String> flags,long now){
        long week=Festivals.week(now);Map<String,Object> m=new LinkedHashMap<>();
        long[] run=read(flags,"bells:run:").orElse(null),best=read(flags,"bells:best:"+week+":").orElse(new long[]{0,0});
        m.put("on",run!=null);m.put("round",run==null?0:run[1]+1);m.put("rounds",ROUNDS);m.put("open",p.getLevel()>=LEVEL);m.put("level",LEVEL);
        m.put("best",best[0]);m.put("time",best[0]==0?"":clock(best[1]));m.put("ever",HeroStats.get(flags,"bells"));
        m.put("foes",foes(week));m.put("days",Math.max(1,((week+1)*7+1)-now/86_400_000L)); // the order changes each Friday
        List<Map<String,Object>> marks=new ArrayList<>();for(int i=0;i<MARKS.length;i++)marks.add(Map.of("at",MARKS[i],"coins",COINS[i],"paid",flags.contains("bells:paid:"+week+":"+MARKS[i])));
        m.put("marks",marks);return m;
    }
}
