import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.*;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.transaction.support.TransactionTemplate;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import static org.junit.jupiter.api.Assertions.*;
/** Solo commands run side by side, yet no save is lost or counted twice, and co-op or guild work still has everything to itself. */
class SaveLockTest {
    @Test void onTheLocalDatabase()throws Exception{all(new DriverManagerDataSource("jdbc:h2:mem:"+UUID.randomUUID()+";DB_CLOSE_DELAY=-1","sa",""));}
    @Test @EnabledIfEnvironmentVariable(named="BACKUP_TEST_POSTGRES",matches="jdbc:postgresql://localhost:.*/") void onRealPostgres()throws Exception{
        String url=System.getenv("BACKUP_TEST_POSTGRES");try(Connection c=DriverManager.getConnection(url+"postgres","postgres","postgres");Statement s=c.createStatement()){s.execute("CREATE DATABASE locks");}
        all(new DriverManagerDataSource(url+"locks","postgres","postgres"));
    }
    private JdbcTemplate jdbc;private TransactionTemplate tx;private GameRepository games;
    private void all(DriverManagerDataSource db)throws Exception{
        try(Connection c=db.getConnection()){ScriptUtils.executeSqlScript(c,new ClassPathResource("schema.sql"));}
        jdbc=new JdbcTemplate(db);var manager=new DataSourceTransactionManager(db);tx=new TransactionTemplate(manager);games=new GameRepository(jdbc,manager);
        for(int i=0;i<6;i++){String u="u"+i;jdbc.update("INSERT INTO hearthglen.rpg_users VALUES(?,?)",u,"x");games.create(u,"Hero "+i,"WARRIOR",0);
            String p=jdbc.queryForObject("SELECT payload FROM hearthglen.rpg_saves WHERE username=?",String.class,u);jdbc.update("UPDATE hearthglen.rpg_saves SET payload=? WHERE username=?",p.replaceFirst("\"coins\":\\d+","\"coins\":100000"),u);}
        playersDoNotWaitForEachOther();nothingIsLostOrDoubled();sharedWorkStandsAlone();aCoopMoveGetsItsTurn();aSharedLockCannotGrow();
    }
    private int number(String user,String what){Map<String,Object> g=games.load(user);return what.equals("version")?((Number)g.get("version")).intValue():((Number)((Map<?,?>)g.get("player")).get(what)).intValue();}
    private static void together(List<Callable<Void>> work)throws Exception{ExecutorService pool=Executors.newFixedThreadPool(work.size());try{for(Future<Void> f:pool.invokeAll(work,40,TimeUnit.SECONDS))f.get();}finally{pool.shutdownNow();}}
    private void playersDoNotWaitForEachOther()throws Exception{
        CyclicBarrier both=new CyclicBarrier(2);Callable<Void> one=()->tx.execute(s->{SocialStore.share(jdbc);try{both.await(10,TimeUnit.SECONDS);}catch(Exception e){throw new IllegalStateException("one waited for the other",e);}return null;});
        together(List.of(one,one));
    }
    /** Three tabs of each hero press at once, a playtime beat runs between: every accepted press counts once, the rest are told to reload. */
    private void nothingIsLostOrDoubled()throws Exception{
        Map<String,int[]> before=new HashMap<>();for(int i=0;i<6;i++)before.put("u"+i,new int[]{number("u"+i,"version"),number("u"+i,"coins"),number("u"+i,"potions")});
        Map<String,AtomicInteger> took=new ConcurrentHashMap<>();AtomicInteger stale=new AtomicInteger();List<Callable<Void>> work=new ArrayList<>();
        for(int i=0;i<6;i++){String u="u"+i;took.put(u,new AtomicInteger());for(int tab=0;tab<3;tab++)work.add(()->{for(int n=0;n<8;n++){int v=number(u,"version");try{games.command(u,v,"buy_potion","",0);took.get(u).incrementAndGet();}catch(GameRepository.StaleGameException e){stale.incrementAndGet();}games.beat(u,0);}return null;});}
        together(work);int price=0;
        for(int i=0;i<6;i++){String u="u"+i;int n=took.get(u).get();int[] b=before.get(u);assertTrue(n>0);assertEquals(b[0]+n,number(u,"version"));assertEquals(b[2]+n,number(u,"potions"),"each accepted press is one potion");
            int paid=b[1]-number(u,"coins");assertEquals(0,paid%n);if(price==0)price=paid/n;assertEquals(price*n,paid,"and paid for once");}
        assertTrue(stale.get()>0,"some presses did collide, so this tested something");
    }
    private void sharedWorkStandsAlone()throws Exception{
        AtomicInteger solo=new AtomicInteger(),alone=new AtomicInteger();AtomicBoolean mixed=new AtomicBoolean();List<Callable<Void>> work=new ArrayList<>();
        for(int i=0;i<6;i++){boolean big=i<2;work.add(()->{for(int n=0;n<15;n++)tx.execute(s->{if(big)SocialStore.lock(jdbc);else SocialStore.share(jdbc);AtomicInteger mine=big?alone:solo;mine.incrementAndGet();
            if(big&&(solo.get()>0||alone.get()>1)||!big&&alone.get()>0)mixed.set(true);try{Thread.sleep(2);}catch(InterruptedException e){Thread.currentThread().interrupt();}
            if(big&&(solo.get()>0||alone.get()>1)||!big&&alone.get()>0)mixed.set(true);mine.decrementAndGet();return null;});return null;});}
        together(work);assertFalse(mixed.get());
    }
    private void aCoopMoveGetsItsTurn()throws Exception{
        AtomicBoolean done=new AtomicBoolean();List<Callable<Void>> work=new ArrayList<>();
        for(int i=0;i<4;i++)work.add(()->{long stop=System.nanoTime()+8_000_000_000L;while(!done.get()&&System.nanoTime()<stop)tx.execute(s->{SocialStore.share(jdbc);try{Thread.sleep(15);}catch(InterruptedException e){Thread.currentThread().interrupt();}return null;});return null;});
        long[] waited={0};work.add(()->{Thread.sleep(150);long t=System.nanoTime();tx.execute(s->{SocialStore.lock(jdbc);return null;});waited[0]=(System.nanoTime()-t)/1_000_000;done.set(true);return null;});
        together(work);assertTrue(waited[0]<2000,"waited "+waited[0]+" ms");
    }
    private void aSharedLockCannotGrow(){
        assertThrows(IllegalStateException.class,()->tx.execute(s->{SocialStore.share(jdbc);SocialStore.lock(jdbc);return null;}));
        assertThrows(IllegalStateException.class,()->SocialStore.lock(jdbc),"never outside a transaction");
        tx.execute(s->{SocialStore.lock(jdbc);SocialStore.share(jdbc);return null;});tx.execute(s->{SocialStore.lock(jdbc);return null;}); // everything was let go
    }
}
