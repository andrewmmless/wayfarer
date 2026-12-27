import java.util.*;

/**
 * A friendly duel with someone you meet on the road: you fight their hero, played by the game, so neither side waits on the
 * other or on the connection. Levels are evened out; what their gear and training add is kept. Their own save is only read.
 * Nothing is won or lost but the count of duels won. Flag "duel:TYPE:homeland:name" while the duel lasts.
 */
final class FriendlyDuel {
    private FriendlyDuel(){}
    static final int ID=270;
    /** The name the rules see, so a hero called Old Wolf is not treated as a wolf. Players see "Echo of <name>". */
    static final String FOE="Friendly Echo";
    private static final String FLAG="duel:";
    /** Heroes grow faster than plain numbers, so the echo does too. Tuned with bots in FriendlyDuelTest. */
    private static double health(int level){return 5+.02*level;}
    private static double attack(int level){return 1.15+.016*level;}
    /** How far gear carries this number: yours sets the scale, theirs moves it by at most a fifth either way. */
    private static double match(double mine,int theirs,int plain){return mine*Math.max(.9,Math.min(1.2,theirs/(double)Math.max(1,plain)/mine));}
    /** Each class fights its own way, so each asks for something else. Six moves, begun halfway every second time round, so
     *  it cannot be learned by heart. */
    private static final Map<String,Enemy.Move[]> WAYS=Map.of(
        "WARRIOR",moves("ATTACK GUARD HEAVY ATTACK CHARGE HEAVY"),
        "MAGE",moves("CHARGE HEAVY ATTACK DRAIN GUARD HEAVY"),
        "CLERIC",moves("ATTACK GUARD HEAVY DRAIN GUARD ATTACK"),
        "ROGUE",moves("FRENZY ATTACK HEAVY FRENZY GUARD ATTACK"));
    private static Enemy.Move[] moves(String text){return Arrays.stream(text.split(" ")).map(Enemy.Move::valueOf).toArray(Enemy.Move[]::new);}
    /** Anyone who fights like a hero: a friend's echo, or a duellist met on the road. */
    static boolean echo(Enemy e){return e!=null&&e.way()!=null;}
    /** Marks a saved echo again after loading. */
    static void wake(Enemy e){if(e.getName().startsWith(FOE+" "))e.duellist(e.getName().substring(FOE.length()+1));}
    static Enemy.Move move(String name,int round){
        Enemy.Move[] way=WAYS.getOrDefault(name,WAYS.get("WARRIOR"));int n=way.length,turn=Math.floorMod(round,2*n);
        return way[turn<n?turn:(turn+n/2)%n];
    }
    /** Raised guard: from GUARD_UP ms before the end of its beat a plain strike is turned aside and answered. A charged strike
     *  or a technique breaks it. Before that the guard is still coming up, so a swing already on its way is not punished. */
    static final long GUARD_UP=1250;static final double GUARDED=.1,RIPOSTE=.45;static final int GUARD_BREAK=50;
    static boolean guarding(Set<String> flags,Enemy e,int round,long now){
        return echo(e)&&e.move(round)==Enemy.Move.GUARD&&!flags.contains("rt:grd")&&!BreakSystem.down(flags)&&!e.hasStatus(StatusEffect.Kind.STUN)
            &&RealTime.get(flags,"strike")-now<=GUARD_UP;
    }
    /** A duel opens with enough Flow for any technique but the ultimate. After that Flow is earned by fighting well: finishing a
     *  chain, countering, a perfect dodge or breaking a guard. Single strikes give none, so mashing cannot pay for big moves. */
    static final int OPENING_FLOW=2;
    static int flowFor(Enemy e,int place,int length,boolean counter){return counter?2:!echo(e)||place==length||place==3?1:0;}
    static Enemy start(Player me,Player them,String homeland,Set<String> flags){
        Player plain=them.getPlayerClass().create("x"),even=them.getPlayerClass().create("x");plain.setLevel(them.getLevel());even.setLevel(me.getLevel());
        // Your own gear is weighed too, so a duel stays close: only the difference between the two of you counts, and only a little.
        Player mine=me.getPlayerClass().create("x");mine.setLevel(me.getLevel());
        double body=me.getMaxHealth()/(double)Math.max(1,mine.getMaxHealth()),arm=me.getAttackPower()/(double)Math.max(1,mine.getAttackPower());
        int health=(int)Math.round(even.getMaxHealth()*health(me.getLevel())*match(arm,them.getMaxHealth(),plain.getMaxHealth()));
        int attack=(int)Math.round(even.getAttackPower()*attack(me.getLevel())*match(body,them.getAttackPower(),plain.getAttackPower()));
        end(flags);flags.add(FLAG+them.getPlayerClass().name()+":"+homeland+":"+them.getName());
        return new Enemy(FOE+" "+them.getPlayerClass().name(),me.getLevel(),health,attack,4+me.getLevel()/2,0,0,0,0).asBoss().duellist(them.getPlayerClass().name());
    }
    static void end(Set<String> flags){flags.removeIf(f->f.startsWith(FLAG));}
    private static Optional<String[]> now(Set<String> flags){return flags.stream().filter(f->f.startsWith(FLAG)).findFirst().map(f->f.substring(FLAG.length()).split(":",3));}
    static boolean on(Set<String> flags){return now(flags).isPresent();}
    static String shown(Set<String> flags,String text){return now(flags).map(d->text.replaceAll(FOE+"( [A-Z]{4,})?",java.util.regex.Matcher.quoteReplacement("Echo of "+d[2]))).orElse(text);}
    static String finish(Set<String> flags,boolean won){
        String name=now(flags).map(d->d[2]).orElse("your friend");end(flags);
        if(won)HeroStats.add(flags,"duels",1);
        return won?"You win the duel with "+name+"'s echo. Nothing was at stake but pride.":name+"'s echo wins this one. Nothing was lost.";
    }
    static Map<String,Object> view(Set<String> flags){return now(flags).map(d->Map.<String,Object>of("on",true,"type",d[0],"home",d[1],"name",d[2])).orElse(Map.of("on",false));}
}
