import java.util.Set;

/** Moves a dish between a hero's pack and the guild's long table. The guild's own rules are in GuildHouse. */
public final class Feast {
    private Feast(){}
    public static void bring(GuildHouse g,String id,Set<String> flags,String actor){
        Cooking c=Cooking.parse(id);CoopDungeon.require(Cooking.dishes(flags,c)>0,"You have no "+c.name(flags)+" to bring.");
        g.bring(c.name(),c.name(flags),actor);Cooking.take(flags,c);
    }
    public static void sit(GuildHouse g,String id,Set<String> flags,String actor){
        Cooking c=Cooking.parse(id);g.sit(c.name(),actor);Cooking.serve(c,flags);
    }
}
