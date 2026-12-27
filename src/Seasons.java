import java.util.*;

/**
 * Four seasons of four weeks each, the same for everyone. Each favours one trade (one more of what you gather, or better prices),
 * and brings a wanderer to roads you have already cleared, so an old road is not quite the road you left. A first walk down a road
 * never changes, and nothing is lost by playing in any one season.
 */
enum Seasons {
    SPRING("Spring","Everything is growing. Foragers bring home one more.",Gathering.FORAGING,Map.of("cindergard","Wild Boar","ninepeaks","Venom Moth Swarm","wilds","Thorn Sprite")),
    SUMMER("Summer","The water is warm and full. Fishers bring home one more.",Gathering.FISHING,Map.of("cindergard","Storm Harpy","ninepeaks","Thunder Hawk","wilds","Grass Viper")),
    AUTUMN("Autumn","The markets are stocking up. Bundles of materials sell for more.",null,Map.of("cindergard","Bandit","ninepeaks","Fox Spirit","wilds","Bull Moose")),
    WINTER("Winter","The ground is hard and the seams show. Miners bring home one more.",Gathering.MINING,Map.of("cindergard","Frost Elemental","ninepeaks","Hungry Ghost","wilds","Snow Wolf"));
    static final int WEEKS=4,CHANCE=25;
    final String title,text;final Gathering trade;private final Map<String,String> wanderers;
    Seasons(String title,String text,Gathering trade,Map<String,String> wanderers){this.title=title;this.text=text;this.trade=trade;this.wanderers=wanderers;}
    static Seasons at(long now){return values()[(int)Math.floorMod(Math.floorDiv(Festivals.week(now),(long)WEEKS),4L)];}
    /** Whole days until the next season, at least one. */
    static long daysLeft(long now){long week=Festivals.week(now),next=(Math.floorDiv(week,(long)WEEKS)+1)*WEEKS;return Math.max(1,next*7+1-Math.floorDiv(now,86_400_000L));}
    String wanderer(String kingdom){return wanderers.get(kingdom);}
    /** Now and then, on a road walked before, the season's wanderer stands where a plain foe would. Same strength, other habits. */
    Enemy visit(Enemy foe,SubArea road,Random random){
        String name=wanderer(road.area().getKingdom());
        if(foe.isBoss()||name==null||random.nextInt(100)>=CHANCE)return foe;
        int level=foe.getLevel(),xp=Balance.enemyXp(level);
        Enemy e=new Enemy(name,level,foe.getMaxHealth(),foe.getAttackPower(),foe.getDefence(),4+level,8+level*2,xp,xp);Weakness.apply(e);return e;
    }
    /** What five of a material fetch. */
    int price(int tier){int value=10+10*tier;return this==AUTUMN?value*14/10:value;}
    static Map<String,Object> view(long now,String kingdom){
        Seasons s=at(now);return Map.of("id",s.name().toLowerCase(Locale.ROOT),"name",s.title,"text",s.text,"days",daysLeft(now),"wanderer",Objects.toString(s.wanderer(kingdom),""),
            "trade",s.trade==null?"":s.trade.name(),"prices",List.of(s.price(0),s.price(1),s.price(2)));
    }
}
