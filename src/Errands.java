import java.util.*;

/**
 * Errands for your squires or disciples, and what they become. An errand takes a few won fights, never a clock; meanwhile that follower
 * fetches nothing. Back in town they tell you how it went, hand over a little, and grow: braver, sharper or kinder, by what you asked of them.
 * Flags: "errand:CRAFT:kind:left" while away (left 0 means back and waiting), "grown:CRAFT:kind:count" for what they have done.
 */
final class Errands {
    private Errands(){}
    static final int FIGHTS=5,TRAIT=5;
    private record Kind(String id,String ask,String brings,String trait,List<String> tales){}
    private static final List<Kind> KINDS=List.of(
        new Kind("scout","Scout the old road","Materials for their craft","brave",List.of(
            "{n} came back with one shoe. \"There was a dog. I was faster than the dog. The shoe was not.\"",
            "{n} slept in a hollow tree and shared it with an owl. \"We did not agree about snoring.\"",
            "{n} met two robbers at a bridge, and talked so long about the weather that they left.",
            "{n} found an old camp with the kettle still hung. \"I washed it and put it back. It felt right.\"",
            "{n} walked the whole way in the rain, there and back, and only mentions it four times.",
            "{n} carried a lost traveller's pack for a day and a night. \"You would have done it. So I did.\"")),
        new Kind("market","Sell at the market","A pouch of coins","sharp",List.of(
            "{n} was sold a jar of fog. \"It was full when I bought it.\" The rest went better.",
            "{n} let two buyers argue about the price until it was higher than either had offered.",
            "{n} noticed the scale was crooked, said nothing, and bought instead of selling.",
            "{n} traded a button for a spoon, the spoon for a hat, and the hat for more than all of it.",
            "{n} was offered a job by the biggest stall on the square. \"I said I had one.\"",
            "{n} now has a corner of the market where people wait. \"They ask for me by name.\"")),
        new Kind("help","Lend a hand in the village","A potion, in thanks","kind",List.of(
            "{n} spent the day finding a grandmother's glasses. They were on the grandmother.",
            "{n} mended a roof, fell through it, and mended it again. Nobody minded. There was cake.",
            "{n} sat up all night with a sick goat. The goat is well. {n} smells of goat.",
            "{n} taught four children to skip stones, and was beaten by the smallest.",
            "{n} carried water until dark for a house where nobody could. \"They kept saying sorry. I kept saying it was only water.\"",
            "A child in the village has started walking like {n}. Nobody has told {n} yet.")));

    private static Kind kind(String id){return KINDS.stream().filter(k->k.id().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Choose an errand."));}
    private static Gathering craft(String id){try{return Gathering.valueOf(id);}catch(IllegalArgumentException e){throw new IllegalArgumentException("Choose who to ask.");}}
    private static String at(Gathering g){return "errand:"+g.name()+":";}
    private static Optional<String[]> state(Set<String> flags,Gathering g){return flags.stream().filter(f->f.startsWith(at(g))).findFirst().map(f->f.substring(at(g).length()).split(":"));}
    private static void state(Set<String> flags,Gathering g,String kind,int left){flags.removeIf(f->f.startsWith(at(g)));flags.add(at(g)+kind+":"+left);}
    static int done(Set<String> flags,Gathering g,String kind){String p="grown:"+g.name()+":"+kind+":";return flags.stream().filter(f->f.startsWith(p)).mapToInt(f->Integer.parseInt(f.substring(p.length()))).findFirst().orElse(0);}
    private static int total(Set<String> flags,Gathering g){return KINDS.stream().mapToInt(k->done(flags,g,k.id())).sum();}
    static boolean away(Set<String> flags,Gathering g){return state(flags,g).filter(s->!s[1].equals("0")).isPresent();}

    /** What they have become: how far they have come, and what they were asked to be most often. */
    static String nature(Set<String> flags,Gathering g){
        int all=total(flags,g);if(all==0)return "New to all this.";
        Kind most=Collections.max(KINDS,Comparator.comparingInt(k->done(flags,g,k.id())));boolean even=KINDS.stream().filter(k->done(flags,g,k.id())==done(flags,g,most.id())).count()>1;
        String how=even?"a bit of everything":most.trait();
        return all>=15?"Your right hand: "+how+", and known for it.":all>=8?"Trusted, and "+how+".":all>=3?"Finding their feet: "+how+".":"Still learning.";
    }
    static String send(String value,Set<String> flags){
        String[] v=value.split(":");CoopDungeon.require(v.length==2,"Choose an errand.");Gathering g=craft(v[0]);Kind k=kind(v[1]);String name=Crew.name(flags,g);
        CoopDungeon.require(Crew.has(flags,g),name+" does not follow you yet.");
        CoopDungeon.require(state(flags,g).isEmpty(),away(flags,g)?name+" is still away.":name+" is back, and has something to tell you first.");
        state(flags,g,k.id(),FIGHTS);return name+" sets off, and should be back after you win "+FIGHTS+" fights.";
    }
    /** Count a won fight for everyone who is away. */
    static Optional<String> afterVictory(Set<String> flags){
        List<String> back=new ArrayList<>();
        for(Gathering g:Gathering.values())if(away(flags,g)){String[] s=state(flags,g).orElseThrow();int left=Integer.parseInt(s[1])-1;state(flags,g,s[0],left);if(left==0)back.add(Crew.name(flags,g)+" is back in town with a story.");}
        return back.isEmpty()?Optional.empty():Optional.of(String.join(" ",back));
    }
    /** The tale, the small thing they bring, and what it made of them. Better at it each time, up to a point; never a matter of luck. */
    static String hear(String id,Player p,Set<String> flags){
        Gathering g=craft(id);String[] s=state(flags,g).filter(x->x[1].equals("0")).orElseThrow(()->new IllegalArgumentException("Nobody is waiting to tell you anything."));
        Kind k=kind(s[0]);int before=done(flags,g,k.id()),skill=Math.min(TRAIT,before);String name=Crew.name(flags,g),got;
        switch(k.id()){
            case "scout"->{int tier=Crew.tier(flags,g),n=2+skill/2;g.gain(flags,tier,n);got=n+" "+g.materials[tier];}
            case "market"->{int n=4+p.getLevel()/2+skill;p.addCoins(n);got=n+" coins";}
            default->{int n=skill>=TRAIT?2:1;for(int i=0;i<n;i++)p.addPotion();got=n+(n==1?" potion":" potions");}
        }
        flags.removeIf(f->f.startsWith(at(g))||f.startsWith("grown:"+g.name()+":"+k.id()+":"));flags.add("grown:"+g.name()+":"+k.id()+":"+Math.min(99,before+1));
        String tale=before<k.tales().size()?k.tales().get(before).replace("{n}",name):name+" is back, dusty and pleased. \"Same as last time, only better.\"";
        return tale+" (+"+got+")";
    }
    static List<Map<String,Object>> kinds(){return KINDS.stream().map(k->Map.<String,Object>of("id",k.id(),"ask",k.ask(),"brings",k.brings(),"trait",k.trait())).toList();}
    static Map<String,Object> view(Set<String> flags,Gathering g){
        var s=state(flags,g);return Map.of("nature",nature(flags,g),"errand",s.map(x->kind(x[0]).ask()).orElse(""),"left",s.map(x->Integer.parseInt(x[1])).orElse(-1));
    }
}
