import java.util.*;
/** Optional dungeon contracts; unlocks follow story, not account level. */
public record DungeonContract(String id,String name,String boss,Area area,int minLevel,int maxLevel,int requiredRoute,String description,String guard,String hazard,String task,String taskHelp){
 public static final String BRIDGEWATCH="BRIDGEWATCH";
 public static final List<DungeonContract> ALL=List.of(
  new DungeonContract("ROOTBOUND","The Rootbound Gate","Rootbound Warden",Area.WHISPERING_WOODS,1,4,-1,"A living ward bars the woodland court. Alternate protection and attacks through its sweeping roots.","Thornback Sentinel","Grasping Briars","Sever the roots","Cut the roots to weaken its sweeps. Three cuts stun and wound it. Protect your partner while they cut to sever a second root."),
  new DungeonContract("FORGE","The Sealed Forge","Ironbound Chieftain",Area.STONEFANG_CAVES,16,25,2,"A stolen royal forge arms the mountain blockade. Break the chieftain's guard with damage and defend against heavy sweeps.","Forgebound Sentry","Molten Vents","Douse the furnace","Open the cooling sluices. Each turn at the sluice weakens the chieftain's blows; three stun it and crack its armour."),
  new DungeonContract("ARCHIVE","The Lantern Crypt","Lantern Lich",Area.FORGOTTEN_RUINS,31,40,5,"A keeper of stolen memories feeds on the buried ward. Use a damaging ability to interrupt its recovery; protect your partner from its spells.","Crypt Sentinel","Whispering Wards","Snuff the lanterns","Snuff the memory lanterns. Each one weakens the lich's spells; three stun it and shatter its focus."),
  new DungeonContract(BRIDGEWATCH,"Bridgewatch in the Mist","Bridgewatch Captain",Area.WHISPERING_WOODS,1,6,-1,
    "Two enemies hold the bridge. The Mistbinder heals the guard on alternating rounds. Win a Bridgewatch weapon that restores your partner’s resource when you Protect.",
    "Bridgewatch Sentry","Floodgate Surge","Jam the winch","Three turns at the winch stagger the Captain. Kill the Mistbinder to stop the healing."),
  // The Nine Peaks
  new DungeonContract("FOXSHRINE","The Fox Shrine","Lantern Fox",Area.CLOUDFOOT_VALLEY,1,6,-1,"Pilgrims follow a light up the hill and come down with empty purses. Bring a friend who will not follow it.","Bamboo Boar","Fox Fire","Light the shrine lamps","A fox hates honest light. Three lit lamps stun and burn it. One of you lights them while the other keeps it busy."),
  new DungeonContract("HOTSPRING","The Boiling Grotto","Grotto Salamander",Area.JADE_RIVER_GORGES,16,25,14,"Something has moved into the old bathhouse under the falls, and the river below it runs warm. Its bite is poison; share the watching and the mending.","River Pirate","Scalding Steam","Open the cold sluice","River water slows it. Three turns at the sluice stun and wound it. Protect whoever is at the wheel."),
  new DungeonContract("BELLCOURT","The Buried Bell Court","Bell Arhat",Area.SECT_PEAKS,31,40,17,"The monks buried this court with its guardian still at prayer. It raises a guard of stone, then strikes like a falling bell.","Sword Puppet","Swinging Bells","Muffle the great bell","The arhat moves to the bell. Three wraps of cloth stop it dead for a moment. Break its guard with damage while your partner works.")
 );
 /** Who stands beside the guard in the first room. Bridgewatch has its Mistbinder instead, there and beside its captain. */
 private static final Map<String,String> SECOND=Map.of("ROOTBOUND","Forest Wolf","FORGE","Orc Grunt","ARCHIVE","Skeleton Knight","FOXSHRINE","Fox Spirit","HOTSPRING","Marsh Toad","BELLCOURT","Corrupted Monk");
 public String second(){return SECOND.getOrDefault(id,"Bandit");}
 public static DungeonContract get(String id){return ALL.stream().filter(c->c.id.equals(id==null?"ROOTBOUND":id)).findFirst().orElseThrow(()->new IllegalArgumentException("Choose a dungeon contract."));}
 public boolean unlocked(GameSave save){return requiredRoute<0||SubArea.get(requiredRoute).complete(save.claimed(),save.cleared());}
 /** Your homeland's dungeons, those open to everyone, and any other you have earned. */
 public static List<Map<String,Object>> view(GameSave save){String home=Kingdoms.origin(save.claimed()).id();return ALL.stream().filter(c->c.requiredRoute<0||c.area.getKingdom().equals(home)||c.unlocked(save)).sorted(Comparator.comparing(c->!c.area.getKingdom().equals(home))).map(c->Map.<String,Object>of("id",c.id,"name",c.name,"description",c.description,"minLevel",c.minLevel,"maxLevel",c.maxLevel,"rooms",List.of("Opening fight: "+c.guard,"Crossroads: vault or rest shrine","Hazard: "+c.hazard,"Boss: "+c.boss+" ("+c.task+")"),"unlocked",c.unlocked(save),"requirement",c.requiredRoute<0?"Open to all adventurers":"Complete "+SubArea.get(c.requiredRoute).name())).toList();}
}
