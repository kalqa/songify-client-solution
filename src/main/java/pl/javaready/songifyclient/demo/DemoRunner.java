package pl.javaready.songifyclient.demo;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import pl.javaready.songifyclient.SongifyClient;
import pl.javaready.songifyclient.dto.request.CreateSongRequest;
import pl.javaready.songifyclient.dto.request.PartiallyUpdateSongRequest;
import pl.javaready.songifyclient.dto.request.UpdateSongRequest;

/**
 * Po starcie przechodzi przez wszystkie endpointy Songify (GET, POST, PUT, PATCH, DELETE)
 * - najpierw klientem na RestTemplate, potem klientem na Feign.
 */
@Component
@ConditionalOnProperty(name = "songify.demo.enabled", havingValue = "true", matchIfMissing = true)
class DemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoRunner.class);

    private final List<SongifyClient> clients;

    DemoRunner(List<SongifyClient> clients) {
        this.clients = clients;
    }

    @Override
    public void run(String... args) {
        clients.forEach(this::runScenario);
    }

    private void runScenario(SongifyClient client) {
        String who = "[" + client.name() + "] ";
        log.info("{}=== start scenariusza ===", who);

        var allSongs = client.getAllSongs(null);
        log.info("{}GET /songs            -> {}", who, allSongs);
        log.info("{}GET /songs?limit=2    -> {}", who, client.getAllSongs(2));

        // Serwer trzyma dane w pamięci, więc id istniejącej piosenki bierzemy z odpowiedzi,
        // zamiast zakładać na sztywno, że piosenka nr 1 jeszcze istnieje.
        var created = client.createSong(new CreateSongRequest("Stitches", "Shawn Mendes"));
        log.info("{}POST /songs           -> {}", who, created);

        int id = client.getAllSongs(null).songs().keySet().stream().min(Integer::compare).orElseThrow();

        log.info("{}GET /songs/{}          -> {}", who, id, client.getSongById(id));

        log.info("{}PUT /songs/{}          -> {}", who, id,
                client.updateSong(id, new UpdateSongRequest("Treat You Better", "Shawn Mendes")));

        log.info("{}PATCH /songs/{}        -> {}", who, id,
                client.partiallyUpdateSong(id, new PartiallyUpdateSongRequest("In My Blood", null)));

        log.info("{}DELETE /songs/{}       -> {}", who, id, client.deleteSong(id));

        try {
            client.getSongById(id);
        } catch (RuntimeException e) {
            // RestTemplate: HttpClientErrorException.NotFound, Feign: FeignException.NotFound
            log.info("{}GET /songs/{} po usunięciu -> błąd: {}", who, id, e.getClass().getSimpleName());
        }

        log.info("{}=== koniec scenariusza ===", who);
    }
}
