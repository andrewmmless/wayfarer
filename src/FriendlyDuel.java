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
    private static double edge(int theirs,int plain){return Math.max(.85,Math.min(1.5,theirs/(double)Math.max(1,plain)));}
    static Enemy start(Player me,Player them,String homeland,Set<String> flags){
        Player plain=them.getPlayerClass().create("x"),even=them.getPlayerClass().create("x");plain.setLevel(them.getLevel());even.setLevel(me.getLevel());
        int health=(int)Math.round(even.getMaxHealth()*health(me.getLevel())*edge(them.getMaxHealth(),plain.getMaxHealth()));
        int attack=(int)Math.round(even.getAttackPower()*attack(me.getLevel())*edge(them.getAttackPower(),plain.getAttackPower()));
        end(flags);flags.add(FLAG+them.getPlayerClass().name()+":"+homeland+":"+them.getName());
        return new Enemy(FOE,me.getLevel(),health,attack,4+me.getLevel()/2,0,0,0,0).asBoss();
    }
    static void end(Set<String> flags){flags.removeIf(f->f.startsWith(FLAG));}
    private static Optional<String[]> now(Set<String> flags){return flags.stream().filter(f->f.startsWith(FLAG)).findFirst().map(f->f.substring(FLAG.length()).split(":",3));}
    static boolean on(Set<String> flags){return now(flags).isPresent();}
    static String shown(Set<String> flags,String text){return now(flags).map(d->text.replace(FOE,"Echo of "+d[2])).orElse(text);}
    static String finish(Set<String> flags,boolean won){
        String name=now(flags).map(d->d[2]).orElse("your friend");end(flags);
        if(won)HeroStats.add(flags,"duels",1);
        return won?"You win the duel with "+name+"'s echo. Nothing was at stake but pride.":name+"'s echo wins this one. Nothing was lost.";
    }
    static Map<String,Object> view(Set<String> flags){return now(flags).map(d->Map.<String,Object>of("on",true,"type",d[0],"home",d[1],"name",d[2])).orElse(Map.of("on",false));}
}
