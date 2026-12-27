import java.util.*;

/**
 * Hidden places found by exploring, one short puzzle each: bells rung in the order their clues give, lamps that flip
 * their neighbours, stepping stones crossed without treading one twice, weights that must make an exact sum, ice you
 * slide over until something stops you, and mirrors that turn a beam onto two crystals. Solved once for coins; never required.
 */
final class HiddenPlaces {
    private HiddenPlaces(){}
    static final int PRIZE=80;

    /** A clue is {kind, bell, other}: kind "first", "last", "before", "next" (right after) or "inner" (neither end). */
    record Place(String id,String name,String kind,String intro,String reward,List<String> bells,List<int[]> clues,String board){}
    static final int FIRST=0,LAST=1,BEFORE=2,NEXT=3,INNER=4;

    static final List<Place> ALL=List.of(
        new Place("chapel","The Sunken Chapel","bells","Five cracked bells still hang. A verse is cut into the step.",
            "Under the loose step, a choir purse nobody came back for.",List.of("Dawn","Noon","Dusk","Night","Feast"),
            List.of(new int[]{FIRST,3,0},new int[]{NEXT,0,3},new int[]{BEFORE,4,1},new int[]{LAST,2,0}),""),
        new Place("watchtower","The Broken Watchtower","lamps","Nine lamps on the old signal floor. Each wick is tied to the ones beside it.",
            "The beacon catches, and a strongbox clicks open below it.",List.of(),List.of(),"x.x......"),
        new Place("ford","The Drowned Ford","stones","Flat stones cross the water. Any stone you leave sinks behind you.",
            "On the far bank, a tinker’s satchel wrapped in oilcloth.",List.of(),List.of(),"S....|.#...|...#.|....."),
        new Place("shrine","The Silent Bell Shrine","bells","Five temple bells and a line of brushwork, half washed away.",
            "The last note opens a drawer in the altar.",List.of("Crane","Tiger","Tortoise","Dragon","Sparrow"),
            List.of(new int[]{FIRST,2,0},new int[]{NEXT,3,2},new int[]{BEFORE,1,4},new int[]{LAST,0,0},new int[]{INNER,1,0}),""),
        new Place("lanterns","The Lantern Terrace","lamps","Nine stone lanterns. Touch one and its neighbours stir.",
            "With every lantern lit, an elder’s forgotten offering shows itself.",List.of(),List.of(),".x.x.x.x."),
        new Place("lotus","The Lotus Steps","stones","Lotus pads over a still pool. Each one folds under after you.",
            "A jade-inlaid box rests where the last pad meets the rock.",List.of(),List.of(),".....|..#..|S...#|....."),
        // scales: bells are the weights, board is the sum. ice: S start, G goal, # rock. mirrors: > light, C crystal, / and \\ mirrors, # wall.
        new Place("toll","The Toll Cellar","scales","A brass scale hangs over an iron chest. The plate reads: the toll is 38, no more and no less.",
            "The chest drops open. Nobody has paid here in sixty years, and nobody has emptied it.",List.of("3","6","8","9","10","15"),List.of(),"38"),
        new Place("millpond","The Frozen Millpond","ice","Black ice, clear as glass. Once you move, you do not stop until something stops you.",
            "The mill door gives. The miller’s savings are still in the flour bin.",List.of(),List.of(),"......|.S.#..|..#..#|...#..|...#..|.#..#G"),
        new Place("crypt","The Mirror Crypt","mirrors","A thread of daylight comes through the wall. Old mirrors stand about on iron pins.",
            "Both crystals burn white, and a slab slides back.",List.of(),List.of(),">.\\..|.#.//|\\C..\\|.....|/.\\C."),
        new Place("apothecary","The Apothecary’s Cave","scales","A dead apothecary’s scale, still level. The last prescription calls for 34 grains.",
            "The scale settles, and a drawer of silver slides out below it.",List.of("4","5","9","10","11","12"),List.of(),"34"),
        new Place("heron","The Frozen Heron Pool","ice","The pool froze in one night, long ago, and never thawed. A stone heron stands on the far side.",
            "Under the heron’s foot, a purse wrapped in waxed silk.",List.of(),List.of(),"#..##.|.#....|..#G..|.....#|.S....|...#.."),
        new Place("grotto","The Moonstone Grotto","mirrors","Light falls through a crack in the roof. Polished bronze discs turn at a touch.",
            "The moonstones glow, and the wall behind them turns out to be a door.",List.of(),List.of(),".C...|>...\\|.//..|\\..C/|/.\\..") );

    static Place of(String id){return ALL.stream().filter(p->p.id().equals(id)).findFirst().orElse(null);}
    static boolean solved(Set<String> flags,String id){return flags.contains("place:"+id);}

    static String clueText(Place p,int[] c){
        String a=p.bells().get(c[1]),b=p.bells().get(c[2]);
        return switch(c[0]){case FIRST->a+" rings first.";case LAST->a+" rings last.";case BEFORE->a+" rings before "+b+".";
            case NEXT->a+" rings straight after "+b+".";default->a+" is neither first nor last.";};
    }
    static boolean satisfies(Place p,int[] order){
        int[] at=new int[order.length];Arrays.fill(at,-1);
        for(int i=0;i<order.length;i++){if(order[i]<0||order[i]>=order.length||at[order[i]]>=0)return false;at[order[i]]=i;}
        for(int[] c:p.clues()){int a=at[c[1]],b=at[c[2]];boolean ok=switch(c[0]){case FIRST->a==0;case LAST->a==order.length-1;case BEFORE->a<b;case NEXT->a==b+1;default->a>0&&a<order.length-1;};if(!ok)return false;}
        return true;
    }
    static boolean allLit(String start,int[] taps){
        boolean[] lit=new boolean[9];for(int i=0;i<9;i++)lit[i]=start.charAt(i)=='x';
        for(int t:taps){if(t<0||t>8)return false;int r=t/3,c=t%3;
            for(int[] d:new int[][]{{0,0},{1,0},{-1,0},{0,1},{0,-1}}){int y=r+d[0],x=c+d[1];if(y>=0&&y<3&&x>=0&&x<3)lit[y*3+x]^=true;}}
        for(boolean on:lit)if(!on)return false;return true;
    }
    /** The path lists cells (row*width+column), starting on S, one step at a time, covering every stone once. */
    static boolean crossed(String board,int[] path){
        String[] rows=board.split("\\|");int w=rows[0].length(),stones=0;
        for(String r:rows)for(char c:r.toCharArray())if(c!='#')stones++;
        if(path.length!=stones)return false;
        Set<Integer> seen=new HashSet<>();
        for(int i=0;i<path.length;i++){int n=path[i];if(n<0||n>=w*rows.length||rows[n/w].charAt(n%w)=='#'||!seen.add(n))return false;
            if(i==0){if(rows[n/w].charAt(n%w)!='S')return false;}
            else if(Math.abs(n/w-path[i-1]/w)+Math.abs(n%w-path[i-1]%w)!=1)return false;}
        return true;
    }

    /** Each weight goes on once, and together they make the sum exactly. */
    static boolean balanced(Place p,int[] picks){
        int sum=0;Set<Integer> used=new HashSet<>();
        for(int i:picks){if(i<0||i>=p.bells().size()||!used.add(i))return false;sum+=Integer.parseInt(p.bells().get(i));}
        return sum==Integer.parseInt(p.board());
    }
    private static final int[][] WAYS={{-1,0},{0,1},{1,0},{0,-1}}; // up, right, down, left
    /** Slides from S until a rock, the edge or the goal stops each move; the last move must end on G. */
    static boolean slid(String board,int[] ways){
        String[] b=board.split("\\|");int r=0,c=0;
        for(int y=0;y<b.length;y++)if(b[y].indexOf('S')>=0){r=y;c=b[y].indexOf('S');}
        for(int i=0;i<ways.length;i++){if(ways[i]<0||ways[i]>3||b[r].charAt(c)=='G')return false;
            int dy=WAYS[ways[i]][0],dx=WAYS[ways[i]][1];
            while(b[r].charAt(c)!='G'&&r+dy>=0&&r+dy<b.length&&c+dx>=0&&c+dx<b[0].length()&&b[r+dy].charAt(c+dx)!='#'){r+=dy;c+=dx;}}
        return b[r].charAt(c)=='G';
    }
    /** Each tap turns the mirror in that cell; the beam must then pass through every crystal. */
    static boolean lit(String board,int[] taps){
        String[] b=board.split("\\|");int w=b[0].length(),r=0,c=0,way=1,crystals=0;boolean[] turned=new boolean[w*b.length];
        for(int t:taps){if(t<0||t>=turned.length||"/\\".indexOf(b[t/w].charAt(t%w))<0)return false;turned[t]^=true;}
        for(int y=0;y<b.length;y++)for(int x=0;x<w;x++){if(b[y].charAt(x)=='>'){r=y;c=x;}if(b[y].charAt(x)=='C')crystals++;}
        Set<Integer> hit=new HashSet<>();
        for(int step=0;step<200;step++){r+=WAYS[way][0];c+=WAYS[way][1];
            if(r<0||c<0||r>=b.length||c>=w)break;char at=b[r].charAt(c);if(at=='#'||at=='>')break;
            if(at=='C')hit.add(r*w+c);
            if(at=='/'||at=='\\')way=(at=='/')!=turned[r*w+c]?way^1:3-way;}
        return hit.size()==crystals;
    }

    /** value is "id:1,2,3": the bells, taps, stones, weights or slides in order. */
    static String solve(String value,Player player,Set<String> flags){
        String[] parts=value.split(":",2);Place p=parts.length==2?of(parts[0]):null;
        CoopDungeon.require(p!=null,"There is nothing like that here.");
        CoopDungeon.require(!solved(flags,p.id()),p.name()+" has already given you what it had.");
        String[] bits=parts[1].split(",");CoopDungeon.require(bits.length<=40,"That is too many moves.");
        int[] moves=new int[bits.length];
        try{for(int i=0;i<bits.length;i++)moves[i]=Integer.parseInt(bits[i].trim());}catch(NumberFormatException e){throw new IllegalArgumentException("Nothing happens.");}
        boolean ok=switch(p.kind()){case "bells"->moves.length==p.bells().size()&&satisfies(p,moves);case "lamps"->allLit(p.board(),moves);
            case "scales"->balanced(p,moves);case "ice"->slid(p.board(),moves);case "mirrors"->lit(p.board(),moves);default->crossed(p.board(),moves);};
        CoopDungeon.require(ok,"Nothing happens. Try again.");
        flags.add("place:"+p.id());player.addCoins(PRIZE);
        return p.reward()+" (+"+PRIZE+" coins)";
    }
    static List<Map<String,Object>> view(Set<String> flags){
        return ALL.stream().map(p->Map.<String,Object>of("id",p.id(),"name",p.name(),"kind",p.kind(),"intro",p.intro(),"solved",solved(flags,p.id()),
            "bells",p.bells(),"clues",p.clues().stream().map(c->clueText(p,c)).toList(),"board",p.board())).toList();
    }
}
