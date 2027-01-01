import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.junit.jupiter.api.Assertions.*;
/** Nobody can lock everybody out, and one account cannot be guessed without limit. */
class AuthThrottleTest {
    static MockHttpServletRequest login(String name,String forwarded){MockHttpServletRequest r=new MockHttpServletRequest("POST","/api/login");r.setRemoteAddr("10.0.0.1");r.addParameter("username",name);if(forwarded!=null)r.addHeader("CF-Connecting-IP",forwarded);return r;}
    @Test void oneNoisyVisitorDoesNotLockOutTheOthersBehindTheSameProxy(){
        WebSecurity.AuthThrottle t=new WebSecurity.AuthThrottle();
        for(int i=0;i<60;i++)t.allowed(login("mallory",null),1000);
        assertFalse(t.allowed(login("mallory",null),1000));assertTrue(t.allowed(login("alice",null),1000));
        assertTrue(t.allowed(login("mallory",null),1000+700_000),"the window passes");
    }
    @Test void aForgedAddressDoesNotBuyMoreGuesses(){
        WebSecurity.AuthThrottle t=new WebSecurity.AuthThrottle();int through=0;
        for(int i=0;i<200;i++)if(t.allowed(login("alice","198.51.100."+i),1000))through++;
        assertEquals(WebSecurity.AuthThrottle.PER_NAME,through);
    }
}
