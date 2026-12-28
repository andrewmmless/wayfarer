import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class FeastTest {
    static Set<String> pack(){Set<String> f=new HashSet<>();for(int i=0;i<4;i++){Cooking.give(f,Cooking.HEARTY);Cooking.give(f,Cooking.KEEN);}return f;}
    @Test void fourDishesOfTwoKindsMakeAFeastAndEachMemberSitsOnce(){
        GuildHouse g=new GuildHouse();Set<String> a=pack(),b=new HashSet<>();
        assertThrows(IllegalArgumentException.class,()->Feast.sit(g,"HEARTY",b,"b"),"nothing laid yet");
        for(int i=0;i<3;i++)Feast.bring(g,"HEARTY",a,"a");
        assertThrows(IllegalArgumentException.class,()->Feast.bring(g,"HEARTY",a,"a"),"a fourth of the same");
        assertEquals(1,Cooking.dishes(a,Cooking.HEARTY),"a refused dish stays in the pack");
        Feast.bring(g,"KEEN",a,"a");
        assertEquals(1,g.feasts);assertTrue(g.table.isEmpty());assertEquals(List.of("HEARTY","KEEN"),g.menu);
        assertThrows(IllegalArgumentException.class,()->Feast.sit(g,"CALM",b,"b"),"not on the table");
        Feast.sit(g,"KEEN",b,"b");assertTrue(b.contains("meal:KEEN"));
        assertThrows(IllegalArgumentException.class,()->Feast.sit(g,"HEARTY",b,"b"),"one helping");
        var mapper=tools.jackson.databind.json.JsonMapper.builder().build();
        GuildHouse again=mapper.readValue(mapper.writeValueAsString(g),GuildHouse.class);
        assertEquals(1,again.feasts);assertTrue(again.seated.contains("b"));
    }
    @Test void youCannotBringWhatYouDoNotHave(){
        assertThrows(IllegalArgumentException.class,()->Feast.bring(new GuildHouse(),"CALM",new HashSet<>(),"a"));
    }
    @Test void guildsSavedBeforeTheTableStillOpen(){
        var mapper=tools.jackson.databind.json.JsonMapper.builder().build();
        GuildHouse g=mapper.readValue("{\"name\":\"Old\",\"coins\":5}",GuildHouse.class);assertEquals(0,g.feasts);assertTrue(g.table.isEmpty());
    }
}
