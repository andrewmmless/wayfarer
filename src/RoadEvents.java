import java.util.*;

/** Small choices met while exploring the overworld. Rewards are modest and capped per day so they add variety without becoming a grind.
 *  Some can happen anywhere; the rest belong to one homeland. The client picks by where the hero stands and holds the words
 *  (ROAD_EVENTS in core.js); the choices and what they do live here. */
public final class RoadEvents {
    private RoadEvents() {}
    public static final int DAILY_CAP=15;
    private static final Map<String,Set<String>> CHOICES=Map.ofEntries(
        // anywhere
        Map.entry("merchant",Set.of("help","haggle","ignore")),
        Map.entry("pup",Set.of("follow","ignore")),
        Map.entry("fork",Set.of("safe","risky")),
        Map.entry("trap",Set.of("disarm","spring","leave")),
        // Cindergard
        Map.entry("knight",Set.of("aid","loot","leave")),
        Map.entry("shrine",Set.of("pray","offer","leave")),
        Map.entry("sweeper",Set.of("sweep","look","leave")),
        Map.entry("smith",Set.of("pump","buy","leave")),
        Map.entry("children",Set.of("teach","play","leave")),
        Map.entry("sentry",Set.of("spar","rest","leave")),
        Map.entry("cloth",Set.of("carry","guess","leave")),
        // the Nine Peaks
        Map.entry("teaseller",Set.of("sit","water","leave")),
        Map.entry("cook",Set.of("eat","chop","leave")),
        Map.entry("porter",Set.of("shoulder","race","leave")),
        Map.entry("monk",Set.of("breathe","sweep","leave")),
        Map.entry("angler",Set.of("wait","pull","leave")),
        Map.entry("disciples",Set.of("correct","spar","leave")),
        // the Wilds
        Map.entry("cairn",Set.of("stone","search","leave")),
        Map.entry("honey",Set.of("smoke","grab","leave")),
        Map.entry("calf",Set.of("free","leave")),
        Map.entry("teller",Set.of("listen","trade","leave")));
    public static Set<String> ids(){return CHOICES.keySet();}
    public static Set<String> choices(String id){return CHOICES.getOrDefault(id,Set.of());}
    public static boolean valid(String id,String choice){return choices(id).contains(choice);}
    /** Applies the outcome to the player and returns the line shown to them. Never kills the player. */
    public static String resolve(String id,String choice,Player p,Random r){
        int lv=p.getLevel(),coins=4+lv,xp=Math.max(6,Balance.enemyXp(lv)/2);
        switch(id+":"+choice){
            case "merchant:help"->{p.addCoins(coins);if(r.nextInt(100)<60){p.addPotion();return "You mend the wheel. He presses "+coins+" coins and a potion into your hands.";}return "You mend the wheel. He thanks you with "+coins+" coins.";}
            case "merchant:haggle"->{p.addCoins(coins*2);if(r.nextInt(100)<35){hurt(p,8);return "You drive a hard bargain and win "+(coins*2)+" coins, but his guard dog bites you on the way out.";}return "You drive a hard bargain and win "+(coins*2)+" coins.";}
            case "knight:aid"->{if(p.getPotions()>0){p.setPotions(p.getPotions()-1);p.gainXp(xp*2);p.heal(p.getMaxHealth()/4);return "You share a potion. The knight shares a campaign story and a blessing: +"+(xp*2)+" XP and you feel stronger.";}p.gainXp(xp);return "You bind her wounds with strips of cloth. She teaches you a trick: +"+xp+" XP.";}
            case "knight:loot"->{p.addCoins(coins*3);hurt(p,12);return "You take "+(coins*3)+" coins from her purse. Something about it feels wrong, and the road is cold for a while.";}
            case "pup:follow"->{p.gainXp(xp);p.addCoins(coins/2);return "The pup leads you to a hunter's cache. +"+xp+" XP and a few coins.";}
            case "shrine:pray"->{p.heal(p.getMaxHealth()*3/10);return "A warm light settles over you. Health restored by a third.";}
            case "shrine:offer"->{return paid(p,10,xp*2,"You leave 10 coins. The shrine remembers","You have nothing to offer. The shrine waits.");}
            case "fork:safe"->{return learn(p,xp,"The safe path is long and pleasant.");}
            case "fork:risky"->{if(r.nextInt(100)<55){p.gainXp(xp*2);p.addCoins(coins*2);return "The hard road pays: +"+(xp*2)+" XP and "+(coins*2)+" coins.";}hurt(p,p.getMaxHealth()/6);return "The shortcut collapses under you. You climb out bruised.";}
            case "trap:disarm"->{return learn(p,xp,"You disarm the trap neatly.");}
            case "trap:spring"->{hurt(p,p.getMaxHealth()/20+1);return "The trap snaps shut on a branch. You still lose some skin.";}

            case "sweeper:sweep"->{return earn(p,coins,"You clear the lane together. She pays you from the parish box.");}
            case "sweeper:look"->{if(r.nextInt(100)<50)return earn(p,coins*2,"Under the leaves lies a lost purse. She says finders keep.");return "Leaves. Only leaves. She laughs and shoos you off.";}
            case "smith:pump"->{return learn(p,xp,"You keep the coals white until the blade is done. He shows you how the edge is set.");}
            case "smith:buy"->{if(p.spendCoins(coins)){p.addPotion();return "For "+coins+" coins he digs out a flask he keeps for burns. You gain a potion.";}return "He looks at your purse and goes back to his hammer.";}
            case "children:teach"->{return learn(p,xp,"You show them how to stand. Explaining it, you understand it better yourself.");}
            case "children:play"->{p.heal(p.getMaxHealth()/5);return "You are the dragon. You lose, badly, and feel a good deal better.";}
            case "sentry:spar"->{hurt(p,p.getMaxHealth()/12+1);return learn(p,xp*3/2,"He does not go easy on you. You leave bruised and sharper.");}
            case "sentry:rest"->{p.heal(p.getMaxHealth()/4);return "He keeps watch while you sleep an hour by the wall.";}
            case "cloth:carry"->{return earn(p,coins,"You haul the bales under cover before the rain.");}
            case "cloth:guess"->{if(r.nextInt(100)<50)return earn(p,coins*2,"\"Lanternfall wool!\" You are right, and he pays up.");return "\"Emberwick,\" he sighs. \"Everybody says Lanternfall.\"";}

            case "teaseller:sit"->{if(p.spendCoins(6)){p.heal(p.getMaxHealth()/2);return "Six coins, three cups. The ache goes out of your legs.";}return "She waves you to the bench all the same, but the pot is empty.";}
            case "teaseller:water"->{return learn(p,xp,"The spring is up two hundred steps. You carry the pails without spilling a drop.");}
            case "cook:eat"->{if(r.nextInt(100)<70){p.heal(p.getMaxHealth()/3);return "Noodles, chilli, a little smoke. You feel ready for the climb.";}hurt(p,p.getMaxHealth()/20+1);return "That was the pepper he warns people about.";}
            case "cook:chop"->{return earn(p,coins,"You slice a basket of radish. He counts the pieces, nods and pays.");}
            case "porter:shoulder"->{return earn(p,coins,"You take one end of the pole to the next bend.");}
            case "porter:race"->{if(r.nextInt(100)<50)return earn(p,coins*2,"You reach the bend first, by a breath. He pays the wager.");return "He passes you with both baskets full. He does not even breathe hard.";}
            case "monk:breathe"->{p.restoreResource(p.getMaxResource());return "In with the broom, out with the broom. Your inner strength is full again.";}
            case "monk:sweep"->{return learn(p,xp,"You sweep the step. The wind covers it. You sweep it again, and see what he means.");}
            case "angler:wait"->{return learn(p,xp,"Nothing bites. After an hour you notice how the current turns, and why he sits where he sits.");}
            case "angler:pull"->{if(r.nextInt(100)<40)return earn(p,coins*3,"A carp as long as your arm! He splits the price with you.");return "The line snaps. He says nothing for a very long time.";}
            case "disciples:correct"->{return learn(p,xp,"You move an elbow, then a heel. Their next strike cracks the air.");}
            case "disciples:spar"->{hurt(p,p.getMaxHealth()/12+1);return learn(p,xp*3/2,"All of them, at once. They bow afterwards, and so do you.");}

            case "cairn:stone"->{p.heal(p.getMaxHealth()/5);return "You set a stone on top. It holds. So do you.";}
            case "cairn:search"->{if(r.nextInt(100)<50)return earn(p,coins*2,"A traveller left coins for whoever needed them.");hurt(p,p.getMaxHealth()/20+1);return "The stones slide over your hand. The cairn keeps its own.";}
            case "honey:smoke"->{p.addPotion();return "The bees grow drowsy. You take one comb and leave the rest. It is as good as a potion.";}
            case "honey:grab"->{hurt(p,p.getMaxHealth()/8+1);return earn(p,coins*2,"You get all of it, and so do the bees. It sells well, at least.");}
            case "calf:free"->{return learn(p,xp,"You cut the roots away and step back. Its mother watches you from the trees, then lets you pass.");}
            case "teller:listen"->{return learn(p,xp,"She tells of the winter the river walked. You will know the signs now.");}
            case "teller:trade"->{if(r.nextInt(100)<60)return learn(p,xp*3/2,"Your story makes her laugh until she coughs. She pays with a better one.");return "\"I have heard that one,\" she says, not unkindly.";}
            default->{return "You continue on your way.";}
        }
    }
    private static String learn(Player p,int xp,String line){p.gainXp(xp);return line+" +"+xp+" XP.";}
    private static String earn(Player p,int coins,String line){p.addCoins(coins);return line+" +"+coins+" coins.";}
    private static String paid(Player p,int price,int xp,String yes,String no){if(!p.spendCoins(price))return no;p.gainXp(xp);return yes+": +"+xp+" XP.";}
    private static void hurt(Player p,int amount){p.setHealth(Math.max(1,p.getHealth()-amount));}
}
