import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.regex.*;
import static org.junit.jupiter.api.Assertions.*;
/** Every account and save survives a trip through a backup file, and a restore can never overwrite anyone. */
class SaveBackupTest {
    @TempDir Path dir;
    private static Connection db(String mode)throws Exception{return DriverManager.getConnection("jdbc:h2:mem:"+UUID.randomUUID()+mode,"sa","");}
    private static Connection full(String mode)throws Exception{return fill(db(mode));}
    private static Connection fill(Connection c)throws Exception{
        ScriptUtils.executeSqlScript(c,new ClassPathResource("schema.sql"));
        String big="{\"name\":\"Zoë 剑 'quoted' \\\\ \\n\",\"x\":\""+"y".repeat(60000)+"\"}";
        try(Statement s=c.createStatement()){
            for(String u:List.of("one","two")){s.execute("INSERT INTO hearthglen.rpg_users VALUES('"+u+"','{bcrypt}x')");s.execute("INSERT INTO hearthglen.rpg_slot_state VALUES('"+u+"',1,9007199254740993)");s.execute("INSERT INTO hearthglen.rpg_scores VALUES('"+u+"','N','MAGE',3,4,5,6,TRUE)");}
            s.execute("INSERT INTO hearthglen.rpg_coop VALUES('p',FALSE,'{}')");s.execute("INSERT INTO hearthglen.rpg_coop_members VALUES('one','p')");
            s.execute("INSERT INTO hearthglen.rpg_guild VALUES('g','{}')");s.execute("INSERT INTO hearthglen.rpg_guild_member VALUES('two','g')");s.execute("INSERT INTO hearthglen.rpg_bond VALUES('one|two','{}')");
        }
        for(String t:List.of("INSERT INTO hearthglen.rpg_saves VALUES('one',7,?)","INSERT INTO hearthglen.rpg_developer_saves VALUES('one',1,?)","INSERT INTO hearthglen.rpg_character_slots VALUES('two',2,?,FALSE)"))try(PreparedStatement p=c.prepareStatement(t)){p.setString(1,big);p.executeUpdate();}
        return c;
    }
    private static Map<String,List<String>> all(Connection c)throws Exception{
        Map<String,List<String>> out=new TreeMap<>();
        for(String t:SaveBackup.TABLES){List<String> rows=new ArrayList<>();try(Statement s=c.createStatement();ResultSet r=s.executeQuery("SELECT * FROM hearthglen."+t)){int n=r.getMetaData().getColumnCount();while(r.next()){StringBuilder b=new StringBuilder();for(int i=1;i<=n;i++)b.append(r.getString(i)).append('|');rows.add(b.toString());}}Collections.sort(rows);out.put(t,rows);}
        return out;
    }
    @Test void everythingComesBackExactly()throws Exception{
        for(String mode:List.of("",";MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE"))try(Connection a=full(mode);Connection b=db(mode)){
            Path f=dir.resolve("b"+mode.length()+".gz");var n=SaveBackup.save(a,f);assertTrue(n.values().stream().allMatch(x->x>0),"every table is filled by this test: "+n);
            assertEquals(n,SaveBackup.check(f));assertEquals(n,SaveBackup.restore(b,f));assertEquals(all(a),all(b));
        }
    }
    /** The live game uses PostgreSQL. GitHub Actions starts an empty one for this; it is skipped anywhere else. */
    @Test @EnabledIfEnvironmentVariable(named="BACKUP_TEST_POSTGRES",matches="jdbc:postgresql://localhost:.*/") void everythingComesBackExactlyOnRealPostgres()throws Exception{
        String url=System.getenv("BACKUP_TEST_POSTGRES");
        try(Connection c=DriverManager.getConnection(url+"postgres","postgres","postgres");Statement s=c.createStatement()){s.execute("CREATE DATABASE bk_from");s.execute("CREATE DATABASE bk_to");}
        try(Connection a=fill(DriverManager.getConnection(url+"bk_from","postgres","postgres"));Connection b=DriverManager.getConnection(url+"bk_to","postgres","postgres")){
            Path f=dir.resolve("pg.gz");var n=SaveBackup.save(a,f);assertEquals(n,SaveBackup.restore(b,f));assertEquals(all(a),all(b));
            assertThrows(IllegalStateException.class,()->SaveBackup.restore(b,f));
        }
    }
    @Test void restoreRefusesADatabaseWithPlayers()throws Exception{
        try(Connection a=full("");Connection b=full("")){Path f=dir.resolve("b.gz");SaveBackup.save(a,f);
            try(Statement s=b.createStatement()){s.execute("UPDATE hearthglen.rpg_saves SET version=99");}
            var before=all(b);assertThrows(IllegalStateException.class,()->SaveBackup.restore(b,f));assertEquals(before,all(b));}
    }
    @Test void aDamagedFileIsRefusedAndNothingIsWritten()throws Exception{
        try(Connection a=full("");Connection b=db("")){Path f=dir.resolve("b.gz");SaveBackup.save(a,f);byte[] x=Files.readAllBytes(f);
            Path cut=dir.resolve("cut.gz");Files.write(cut,Arrays.copyOf(x,x.length*2/3));assertThrows(Exception.class,()->SaveBackup.restore(b,cut));
            x[x.length/2]^=0x55;Path bad=dir.resolve("bad.gz");Files.write(bad,x);assertThrows(Exception.class,()->SaveBackup.restore(b,bad));
            assertThrows(SQLException.class,()->all(b),"not even the tables were made");}
    }
    @Test void neverInsideAGitFolderNorOverAnotherBackup()throws Exception{
        Files.createDirectories(dir.resolve("repo/.git"));
        try(Connection a=full("")){assertThrows(IllegalArgumentException.class,()->SaveBackup.save(a,dir.resolve("repo/x/b.gz")));
            Path f=dir.resolve("b.gz");SaveBackup.save(a,f);assertThrows(IllegalArgumentException.class,()->SaveBackup.save(a,f));}
    }
    @Test void noTableIsForgotten()throws Exception{
        Matcher m=Pattern.compile("CREATE TABLE IF NOT EXISTS hearthglen\\.(\\w+)").matcher(Files.readString(Path.of("resources/schema.sql")));
        Set<String> t=new HashSet<>();while(m.find())t.add(m.group(1));t.remove("rpg_social_lock");assertEquals(t,new HashSet<>(SaveBackup.TABLES));
    }
}
