import java.io.InputStream;
import java.util.*;
import java.util.function.Function;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Story content for every kingdom, loaded from resources/kingdoms. index.json lists the kingdoms
 * in the order the story reaches them; each id names a &lt;id&gt;.json file with that kingdom's
 * regions, routes, chapters, side stories, scenes and bounties. Rules stay in Java.
 *
 * Conventions checked at load time, so a mistake in a new file fails fast with a clear message:
 * routes are numbered across all kingdoms (0, 1, 2, ...), three per region, in the order of the
 * regions in src/Area.java; every region of a kingdom is tagged with that kingdom's id.
 */
public final class KingdomData {
    private KingdomData(){}

    /** Route fields as stored; SubArea builds itself from these so loading never initialises SubArea. */
    public record Route(int index,Area area,String name,int minLevel,int maxLevel,String captain,String mission,String opening,String ending,String guardian,String hazard,Map<String,String> hazardText){}
    public record BeatEntry(int route,String waystation,String guardian){}
    /** A homeland's power ladder: tier names every 10 levels, the trial that breaks each wall, and its lines. */
    public record Ascension(String word,List<String> tiers,String trial,String wall,String win,String loss,String resource,String gather,String foe,String step){
        /** The name of the foe you meet at the trial. */
        public String foeName(){return foe==null?trial:foe;}
        public String stepName(){return step==null?"Layer":step;}
    }
    /** A kingdom's own words for things every kingdom has, so no rule needs to ask which kingdom it is. */
    public record Person(String name,String role,List<String> lines,List<String> tales){}
    public record Village(String id,String name,List<String> works){}
    public record Words(String follower,List<String> followers,String natal,List<String> charms,String pageText,String boardTag,List<String> boardOpponents,
                        String master,Map<String,String> dishes,Map<String,Person> townsfolk,List<Village> villages,Map<String,String> moveNames){}
    public record Kingdom(String id,String kingdom,String about,boolean hidden,String hub,String unlockedBy,String harbour,Integer joinsRoute,Words words,Ascension ascension,Practice practice,List<Habitat> wild,List<Scene> scenes,List<Campaign.Region> regions,
                          List<Route> routes,List<Chapters.Chapter> chapters,List<Chapters.SideStory> sideStories,
                          List<BeatEntry> beats,List<PostGame.Bounty> bounties,List<String> bosses){
        public String name(){return kingdom;}
        /** The kingdom's home region: its first region. */
        public Area home(){return regions.get(0).area();}
    }
    /** A homeland's way to grow besides fighting (PathPractice): what it is called, its lines, and the marked places on the map. */
    public record Practice(String kind,String verb,String place,boolean anywhere,String begin,String clear,String steady,String poor,String unsettled,String spent,String ready,List<Place> places){}
    /** at: column and row on the map sketch. foes: what must be driven out before the place can be used, if anything. */
    public record Place(String id,String name,Area area,List<Integer> at,String text,List<String> foes){}
    /** What roams one kind of country on the open map (WildFight). biome is the client's name for that ground. */
    public record Habitat(String id,String biome,Area area,int min,int max,List<String> foes,Map<String,Integer> packs,Map<String,String> with){
        /** How many of a kind come together here; loners are not listed. */
        int together(String foe){return packs==null?1:packs.getOrDefault(foe,1);}
        /** The names in a pack of n: some kinds bring one of another kind along, who stands last. */
        List<String> company(String foe,int n){List<String> all=new ArrayList<>(Collections.nCopies(n,foe));if(n>1&&with!=null&&with.containsKey(foe))all.set(n-1,with.get(foe));return all;}
    }
    /** Something met on the open map that suits its land: where (habitats), what stands there, who is fought in turn. helps: it saves a stranger. */
    public record Scene(String id,String title,List<String> where,String art,List<String> foes,String text,String go,String win,boolean helps,List<String> ways,List<String> sides,List<String> wins){
        /** ways: how each foe fights when they are a duellist (a hero class, see FriendlyDuel). sides: two duellists, or without ways two
         *  bands of beasts or bandits, already at it, and the hero picks who to stand with; wins has a line for each choice. */
        boolean pick(){return sides!=null;}
    }
    private record Index(String about,List<String> kingdoms){}

    private static final JsonMapper JSON=JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build();

    /** Every kingdom, in story order. */
    public static final List<Kingdom> ALL=loadAll();
    public static final Kingdom CINDERGARD=kingdom("cindergard");

    public static Kingdom kingdom(String id){
        return ALL.stream().filter(k->k.id().equals(id)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown kingdom."));
    }
    public static Kingdom of(Area area){return kingdom(area.getKingdom());}
    /** The kingdoms players are told about. A hidden one is still being built: it can be chosen only by asking for it. */
    public static List<Kingdom> open(){return ALL.stream().filter(k->!k.hidden()).toList();}

    public static List<Route> routes(){return all(Kingdom::routes);}
    public static List<Campaign.Region> regions(){return all(Kingdom::regions);}
    public static List<Chapters.Chapter> chapters(){return all(Kingdom::chapters);}
    public static List<Chapters.SideStory> sideStories(){return all(Kingdom::sideStories);}
    public static List<BeatEntry> beats(){return all(Kingdom::beats);}
    public static List<PostGame.Bounty> bounties(){return all(Kingdom::bounties);}
    private static <T> List<T> all(Function<Kingdom,List<T>> part){
        List<T> out=new ArrayList<>();for(Kingdom k:ALL)if(part.apply(k)!=null)out.addAll(part.apply(k));return List.copyOf(out);
    }

    private static List<Kingdom> loadAll(){
        Index index=read("kingdoms/index.json",Index.class);
        List<Kingdom> out=new ArrayList<>();for(String id:index.kingdoms())out.add(load(id));
        validateTogether(out);
        return List.copyOf(out);
    }

    /** Reads and checks one kingdom file on its own. */
    public static Kingdom load(String name){
        String path="kingdoms/"+name+".json";
        Kingdom k=read(path,Kingdom.class);
        check(name.equals(k.id()),path+": id is \""+k.id()+"\", expected \""+name+"\"");
        check(k.routes()!=null&&!k.routes().isEmpty(),path+": no routes");
        Set<String> ids=new HashSet<>();
        for(Chapters.SideStory s:k.sideStories())check(ids.add(s.id()),path+": duplicate side story "+s.id());
        for(PostGame.Bounty b:k.bounties())check(ids.add(b.id()),path+": duplicate id "+b.id());
        List<Area> areas=Area.of(name);
        check(!areas.isEmpty(),path+": no regions in src/Area.java carry kingdom id \""+name+"\"");
        check(k.regions().stream().map(Campaign.Region::area).toList().equals(areas),path+": regions must be "+areas+" in that order");
        for(Campaign.Region r:k.regions())check(r.gearPrefix()!=null&&!r.gearPrefix().isBlank(),path+": region "+r.area()+" needs a gearPrefix");
        for(Campaign.Region r:k.regions())check(r.bossMaterial()!=null&&!r.bossMaterial().isBlank(),path+": region "+r.area()+" needs a bossMaterial");
        for(Route r:k.routes()){
            check(r.minLevel()>=1&&r.minLevel()<=r.maxLevel()&&r.maxLevel()<=Balance.MAX_LEVEL,path+": route "+r.index()+" levels must be 1 to "+Balance.MAX_LEVEL+", lowest first");
            check(areas.contains(r.area()),path+": route "+r.index()+" is in "+r.area()+", which belongs to another kingdom");
            check(r.hazard()!=null&&Arrays.stream(RouteHazard.values()).anyMatch(h->h.name().equals(r.hazard())),path+": route "+r.index()+" needs a hazard from src/RouteHazard.java");
        }
        checkWords(path,k.words());
        if(k.ascension()!=null)check(k.ascension().tiers()!=null&&k.ascension().tiers().size()>=6&&k.ascension().trial()!=null,path+": ascension needs six tier names and a trial");
        if(k.practice()!=null){Set<String> places=new HashSet<>();for(Place p:k.practice().places()){check(p.area()!=null&&p.name()!=null&&p.text()!=null&&p.at()!=null&&p.at().size()==2,path+": practice place "+p.id()+" needs a name, area, text and position");check(places.add(p.id()),path+": two practice places are called "+p.id());}}
        if(k.scenes()!=null)for(Scene s:k.scenes())check(s.id()!=null&&s.title()!=null&&s.text()!=null&&s.go()!=null&&s.win()!=null&&s.art()!=null&&s.foes()!=null&&!s.foes().isEmpty()&&s.where()!=null&&k.wild()!=null&&k.wild().stream().map(Habitat::id).toList().containsAll(s.where()),path+": scene "+s.id()+" needs words, foes and habitats of its own land");
        if(k.wild()!=null)for(Habitat h:k.wild())check(h.id()!=null&&h.biome()!=null&&h.area()!=null&&h.min()>=1&&h.min()<=h.max()&&h.max()<=Balance.MAX_LEVEL&&h.foes()!=null&&!h.foes().isEmpty(),path+": habitat "+h.id()+" needs a biome, an area, levels and foes");
        if(k.joinsRoute()!=null)check(k.joinsRoute()>=0,path+": joinsRoute must be a route index");
        return k;
    }

    private static void checkWords(String path,Words w){
        check(w!=null,path+": needs a words block (see the other kingdoms)");
        check(w.follower()!=null&&w.natal()!=null&&w.pageText()!=null&&w.master()!=null&&w.moveNames()!=null,path+": words needs follower, natal, pageText, master and moveNames");
        check(w.boardTag()!=null&&!w.boardTag().isBlank(),path+": words needs a boardTag");
        for(List<String> three:Arrays.asList(w.followers(),w.charms(),w.boardOpponents()))check(three!=null&&three.size()==3,path+": followers, charms and boardOpponents need three names each");
        for(Cooking c:Cooking.values())check(w.dishes()!=null&&w.dishes().get(c.name())!=null,path+": no name for dish "+c);
        for(Bonds b:Bonds.values()){Person p=w.townsfolk()==null?null:w.townsfolk().get(b.name());
            check(p!=null&&p.name()!=null&&p.role()!=null&&p.lines()!=null&&p.lines().size()==3&&p.tales()!=null&&p.tales().size()==2,path+": townsfolk "+b+" needs a name, a role, three lines and two tales");}
        check(w.villages()!=null&&!w.villages().isEmpty()&&w.villages().stream().allMatch(v->v.works()!=null&&v.works().size()==3),path+": villages need three works each");
    }

    private static void validateTogether(List<Kingdom> all){
        int next=0;
        for(Kingdom k:all)for(Route r:k.routes()){
            check(r.index()==next,"kingdoms/"+k.id()+".json: route "+r.name()+" has index "+r.index()+", expected "+next);
            check(r.area().ordinal()==next/3,"kingdoms/"+k.id()+".json: route "+next+" should be in "+Area.values()[Math.min(next/3,Area.values().length-1)]+" (three routes per region)");
            next++;
        }
        check(all.stream().map(k->k.words().boardTag()).distinct().count()==all.size(),"two kingdoms share a boardTag");
        Set<String> ids=new HashSet<>();
        for(Kingdom k:all){
            check(ids.add(k.id()),"kingdoms/index.json lists "+k.id()+" twice");
            for(Chapters.SideStory s:k.sideStories())check(ids.add("side:"+s.id()),"side story "+s.id()+" is used by two kingdoms");
            for(PostGame.Bounty b:k.bounties())check(ids.add("bounty:"+b.id()),"bounty "+b.id()+" is used by two kingdoms");
        }
    }

    private static <T> T read(String path,Class<T> type){
        try(InputStream in=KingdomData.class.getClassLoader().getResourceAsStream(path)){
            if(in==null)throw new IllegalStateException("Missing kingdom data: "+path);
            return JSON.readValue(in,type);
        }catch(java.io.IOException e){throw new IllegalStateException("Could not read "+path+": "+e.getMessage(),e);}
    }
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
}
