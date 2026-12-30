import org.junit.jupiter.api.Test;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;
/** The page's scripts share one set of names: a const, let or class declared twice stops the whole game from loading, and no per-file check sees it. */
class ScriptNamesTest {
    @Test void noTopLevelNameIsDeclaredTwice()throws Exception{
        String page=Files.readString(Path.of("resources/static/play/index.html"));
        Matcher script=Pattern.compile("<script src=\"/play/([^\"?]+\\.js)").matcher(page);
        Pattern top=Pattern.compile("(?m)^(const|let|class|async function|function)\\s+([A-Za-z_$][\\w$]*)");
        Map<String,String> seen=new HashMap<>();List<String> clashes=new ArrayList<>();int files=0;
        while(script.find()){String file=script.group(1);if(file.contains("phaser"))continue;files++;
            String code=Files.readString(Path.of("resources/static/play",file));
            if(code.lines().filter(l->!l.isBlank()&&!l.startsWith("//")).findFirst().orElse("").startsWith("(function"))continue; // wrapped whole: its names stay private
            Matcher m=top.matcher(code);
            while(m.find()){boolean fixed=!m.group(1).endsWith("function");String before=seen.put(m.group(2),(fixed?"fixed ":"function ")+file);
                if(before!=null&&(fixed||before.startsWith("fixed")))clashes.add(m.group(2)+" in "+before.substring(before.indexOf(' ')+1)+" and "+file);}
        }
        assertTrue(files>10,"found the page's scripts");assertEquals(List.of(),clashes);
    }
}
