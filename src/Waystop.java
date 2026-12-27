import java.util.*;

/**
 * Who else is resting at the middle stop of a road. The spring and the cache are always there and always enough; one guest,
 * different from walk to walk and at home in that kingdom, offers something else in their place. A trade, never an extra:
 * taking it uses up the stop. The guest is settled when you set out, so reloading changes nothing.
 */
final class Waystop {
    private Waystop(){}
    static final String EDGE="mission:edge",BROTH="mission:broth"; // cleared with the other mission flags on setting out
    static final double EDGE_SCALE=1.08,BROTH_HEAL=.08;
    private record Guest(String id,String offer,String effect,Map<String,String[]> who){} // kingdom -> {name, words, picture}
    private static String[] w(String name,String words,String art){return new String[]{name,words,art};}
    private static final List<Guest> GUESTS=List.of(
        new Guest("healer","Let your wounds be dressed","+30% health and a potion",Map.of(
            "cindergard",w("A field sister","\"Sit. No, sit. You are bleeding on my bandages.\"","villager-priestess"),
            "ninepeaks",w("A sweeping monk","\"The body is also a step to be swept,\" he says, and unrolls his needles.","life-peaks-monk"),
            "wilds",w("A root-wife","She chews a leaf, looks at your arm, and chews faster.","villager-old-woman"))),
        new Guest("smith","Have your weapon honed","Strikes +8% for the rest of this road",Map.of(
            "cindergard",w("A travelling smith","\"Who sold you this edge? A butter merchant?\"","life-cind-smith"),
            "ninepeaks",w("A sword-hall porter","He carries whetstones up to the sect, and knows how to use them.","life-peaks-porter"),
            "wilds",w("A bone carver","\"Iron forgets,\" he says. \"I will remind it.\"","villager-blacksmith"))),
        new Guest("cook","Eat what is in the pot","+15% health, and 8% more after each win on this road",Map.of(
            "cindergard",w("A baker with one cart","\"Yesterday's bread, today's soup. Nobody complains.\"","villager-baker"),
            "ninepeaks",w("A roadside cook","Fire, oil, a flick of the wrist. \"Eat while it is angry.\"","life-peaks-cook"),
            "wilds",w("A hunter at her fire","\"There is enough for two. There is always enough for two.\"","villager-farmer"))),
        new Guest("trainer","Go through your forms","All your resource back, and a little XP",Map.of(
            "cindergard",w("An old sergeant","\"Again. Slower. The fast part comes by itself.\"","villager-guard"),
            "ninepeaks",w("A line of outer disciples","They make room for you in the line without a word.","life-peaks-disciples"),
            "wilds",w("A one-eyed tracker","\"Show me how you stand. Hm. Show me again.\"","villager-guard"))),
        new Guest("teller","Listen to the whole story","XP, like a fight won",Map.of(
            "cindergard",w("A grandmother going home","\"I walked this road before the walls were built. Listen.\"","villager-old-woman"),
            "ninepeaks",w("A tea seller","She pours three cups and begins with the year the river stood still.","life-peaks-tea"),
            "wilds",w("A lodge singer","The song has forty verses. The useful ones are near the end.","villager-merchant"))),
        new Guest("forager","Search the bank together","Three materials for your crafts",Map.of(
            "cindergard",w("A farmer with a basket","\"Two pairs of eyes, twice the mushrooms.\"","villager-farmer"),
            "ninepeaks",w("An angler","\"The fish are asleep. The bank is not. Look there.\"","life-peaks-fisher"),
            "wilds",w("A child with muddy knees","\"I know where the good ones are. Do you want to see?\"","villager-child"))));

    static Set<String> ids(){Set<String> s=new LinkedHashSet<>();for(Guest g:GUESTS)s.add(g.id());return s;}
    private static Guest pick(Set<String> flags,SubArea route){
        String p="foe:seed:";int seed=flags.stream().filter(f->f.startsWith(p)).mapToInt(f->Integer.parseInt(f.substring(p.length()))).findFirst().orElse(0);
        return GUESTS.get(Math.floorMod(new Random(Objects.hash(seed,route.index(),"guest")).nextInt(),GUESTS.size()));
    }
    static String guest(Set<String> flags,SubArea route){return pick(flags,route).id();}
    static Map<String,Object> view(Set<String> flags,SubArea route){
        Guest g=pick(flags,route);String[] who=g.who().get(route.area().getKingdom());
        return Map.of("id",g.id(),"name",who[0],"words",who[1],"art",who[2],"offer",g.offer(),"effect",g.effect());
    }
    /** Accept what this walk's guest offers. Pay follows the road's level, so an old road is no shortcut. */
    static String accept(Player p,Set<String> flags,SubArea route,Random random){
        Guest g=pick(flags,route);int level=Math.max(route.minLevel(),Math.min(route.maxLevel(),p.getLevel()));String name=g.who().get(route.area().getKingdom())[0];
        return switch(g.id()){
            case "healer"->{p.heal(p.getMaxHealth()*30/100);p.addPotion();yield name+" sees to your wounds and leaves you a potion.";}
            case "smith"->{flags.add(EDGE);yield name+" hands your weapon back. It will bite harder until this road is done.";}
            case "cook"->{p.heal(p.getMaxHealth()*15/100);flags.add(BROTH);yield "You eat your fill. It will keep you going to the end of the road.";}
            case "trainer"->{int xp=Balance.enemyXp(level)/2;p.restoreResource(p.getMaxResource());p.gainXp(xp);yield "You go through your forms until they are quiet. Full resource, +"+xp+" XP.";}
            case "teller"->{int xp=Balance.enemyXp(level);p.gainXp(xp);yield "You stay for the end of it, and are glad you did. +"+xp+" XP.";}
            default->{Gathering[] all=Gathering.values();Gathering craft=all[random.nextInt(all.length)];int tier=level>=31?1:0;craft.gain(flags,tier,3);yield "You come away with 3 "+craft.materials[tier]+".";}
        };
    }
    static double strikeScale(Set<String> flags){return flags.contains(EDGE)?EDGE_SCALE:1;}
    static Optional<String> afterVictory(Player p,Set<String> flags){
        if(!flags.contains(BROTH)||p.isDead()||p.getHealth()>=p.getMaxHealth())return Optional.empty();
        int before=p.getHealth();p.heal(Math.max(1,(int)Math.round(p.getMaxHealth()*BROTH_HEAL)));return Optional.of("The meal still warms you: +"+(p.getHealth()-before)+" health.");
    }
}
