import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.*;

/** A friendly duel with the hero of someone nearby. Their save is read, never changed. */
@RestController
public class DuelController {
    private final PresenceController presence;private final GameRepository games;
    public DuelController(PresenceController presence,GameRepository games){this.presence=presence;this.games=games;}
    public record Duel(String to,long version,Long generation) {}
    @PostMapping("/api/duel")
    public Map<String,Object> duel(Principal principal,@RequestBody Duel body){
        return games.duel(principal.getName(),presence.online(Objects.toString(body.to(),"")),body.version(),body.generation()==null?0:body.generation());
    }
}
