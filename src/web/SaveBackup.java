import tools.jackson.databind.ObjectMapper;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;

/**
 * Copies every account and save into one file, and puts such a file into an empty database. Run by scripts/backup.ps1, never by the
 * game itself. Saving only reads. Restoring refuses a database that already has anything in it, so it cannot overwrite players.
 * The file holds password hashes: it is kept out of git folders and must stay private.
 */
public final class SaveBackup {
    private SaveBackup(){}
    /** Parents before children. rpg_social_lock is left out: schema.sql fills it. */
    static final List<String> TABLES=List.of("rpg_users","rpg_saves","rpg_scores","rpg_developer_saves","rpg_coop","rpg_coop_members","rpg_guild","rpg_guild_member","rpg_bond","rpg_slot_state","rpg_character_slots");
    private static final String FORMAT="wayfarer-backup-1";
    private static final ObjectMapper JSON=new ObjectMapper();

    /** A consistent copy, taken in one read-only transaction. The file appears only once it is complete and has been read back. */
    static Map<String,Long> save(Connection db,Path file)throws Exception{
        Path full=file.toAbsolutePath().normalize();
        for(Path p=full.getParent();p!=null;p=p.getParent())if(Files.exists(p.resolve(".git")))throw new IllegalArgumentException("Keep backups out of git folders: "+p);
        if(Files.exists(full))throw new IllegalArgumentException("That file already exists: "+full);
        Files.createDirectories(full.getParent());
        Path part=full.resolveSibling(full.getFileName()+".part");Map<String,Long> counts=new LinkedHashMap<>();
        db.setReadOnly(true);db.setTransactionIsolation(Connection.TRANSACTION_REPEATABLE_READ);db.setAutoCommit(false);
        try(Writer out=new BufferedWriter(new OutputStreamWriter(new GZIPOutputStream(Files.newOutputStream(part)),StandardCharsets.UTF_8))){
            line(out,Map.of("format",FORMAT,"taken",Instant.now().toString()));
            for(String t:TABLES)try(Statement s=db.createStatement()){
                s.setFetchSize(100);long n=0;
                try(ResultSet r=s.executeQuery("SELECT * FROM hearthglen."+t)){ResultSetMetaData m=r.getMetaData();
                    while(r.next()){Map<String,Object> row=new LinkedHashMap<>();for(int i=1;i<=m.getColumnCount();i++){int type=m.getColumnType(i);row.put(m.getColumnName(i).toLowerCase(Locale.ROOT),type==Types.CLOB?r.getString(i):r.getObject(i));}line(out,Map.of("table",t,"row",row));n++;}}
                counts.put(t,n);
            }
            line(out,Map.of("counts",counts));
        }catch(Exception e){Files.deleteIfExists(part);throw e;}
        finally{db.rollback();}
        if(!check(part).equals(counts)){Files.deleteIfExists(part);throw new IOException("The backup did not read back correctly.");}
        Files.move(part,full);return counts;
    }
    private static void line(Writer out,Object o)throws IOException{out.write(JSON.writeValueAsString(o));out.write('\n');}

    private interface Row{void take(String table,Map<String,Object> row)throws Exception;}
    /** Reads a whole file; a cut-off or altered one throws. */
    @SuppressWarnings("unchecked") private static Map<String,Long> read(Path file,Row each)throws Exception{
        Map<String,Long> seen=new LinkedHashMap<>();for(String t:TABLES)seen.put(t,0L);boolean ended=false;
        try(BufferedReader in=new BufferedReader(new InputStreamReader(new GZIPInputStream(Files.newInputStream(file)),StandardCharsets.UTF_8))){
            String first=in.readLine();if(first==null||!FORMAT.equals(JSON.readValue(first,Map.class).get("format")))throw new IOException("Not a Wayfarer backup.");
            for(String l;(l=in.readLine())!=null;){Map<String,Object> o=JSON.readValue(l,Map.class);
                if(ended)throw new IOException("Unexpected lines after the end of the backup.");
                if(o.get("counts") instanceof Map<?,?> c){ended=true;for(String t:TABLES)if(!(c.get(t) instanceof Number n)||n.longValue()!=seen.get(t))throw new IOException("Rows are missing from "+t+".");continue;}
                String t=(String)o.get("table");if(!seen.containsKey(t))throw new IOException("Unknown table: "+t);
                each.take(t,(Map<String,Object>)o.get("row"));seen.merge(t,1L,Long::sum);}
        }
        if(!ended)throw new IOException("The backup is cut off.");
        return seen;
    }
    static Map<String,Long> check(Path file)throws Exception{return read(file,(t,r)->{});}

    /** All or nothing, and only into an empty database. */
    static Map<String,Long> restore(Connection db,Path file)throws Exception{
        check(file);
        ScriptUtils.executeSqlScript(db,new ClassPathResource("schema.sql"));
        db.setAutoCommit(false);
        try{
            for(String t:TABLES)try(Statement s=db.createStatement();ResultSet r=s.executeQuery("SELECT COUNT(*) FROM hearthglen."+t)){r.next();if(r.getLong(1)>0)throw new IllegalStateException("This database already has data in "+t+". Restore only into an empty one.");}
            Map<String,Long> n=read(file,(t,row)->{
                for(String c:row.keySet())if(!c.matches("[a-z_]+"))throw new IOException("Bad column name.");
                try(PreparedStatement p=db.prepareStatement("INSERT INTO hearthglen."+t+"("+String.join(",",row.keySet())+") VALUES("+String.join(",",Collections.nCopies(row.size(),"?"))+")")){int i=1;for(Object v:row.values())p.setObject(i++,v);p.executeUpdate();}
            });
            db.commit();return n;
        }catch(Exception e){db.rollback();throw e;}
    }

    public static void main(String[] a)throws Exception{
        String what=a.length>0?a[0]:"";
        if(!Set.of("save","check","restore").contains(what)||!what.equals("save")&&a.length<2){System.err.println("Use: save [file] | check <file> | restore <file>");System.exit(2);}
        try{
            Path file=a.length>1?Path.of(a[1]):Path.of(System.getProperty("user.home"),"wayfarer-backups","wayfarer-"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm"))+".jsonl.gz");
            Map<String,Long> n;
            if(what.equals("check"))n=check(file);
            else{
                String url=System.getenv("DATABASE_URL");if(url==null||url.isBlank())throw new IllegalArgumentException("Set DATABASE_URL first.");
                try(Connection db=DriverManager.getConnection(url,Objects.requireNonNullElse(System.getenv("DATABASE_USERNAME"),"sa"),Objects.requireNonNullElse(System.getenv("DATABASE_PASSWORD"),""))){n=what.equals("save")?save(db,file):restore(db,file);}
            }
            System.out.println((what.equals("save")?"Saved and checked: ":what.equals("check")?"Good backup: ":"Restored from: ")+file.toAbsolutePath());
            n.forEach((t,c)->System.out.println("  "+t+": "+c));
        }catch(Exception e){System.err.println("Stopped, no player data was changed: "+e.getMessage());System.exit(1);}
    }
}
