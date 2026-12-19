package pl.javaready.songifyclient.resttemplate;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import pl.javaready.songifyclient.SongifyClient;
import pl.javaready.songifyclient.dto.request.CreateSongRequest;
import pl.javaready.songifyclient.dto.request.PartiallyUpdateSongRequest;
import pl.javaready.songifyclient.dto.request.UpdateSongRequest;
import pl.javaready.songifyclient.dto.response.CreateSongResponse;
import pl.javaready.songifyclient.dto.response.DeleteSongResponse;
import pl.javaready.songifyclient.dto.response.GetAllSongsResponse;
import pl.javaready.songifyclient.dto.response.GetSongResponse;
import pl.javaready.songifyclient.dto.response.PartiallyUpdateSongResponse;
import pl.javaready.songifyclient.dto.response.UpdateSongResponse;

/**
 * Klient Songify na RestTemplate. Adres serwera (root URI) ustawiony jest w RestTemplateConfig,
 * więc tutaj podajemy tylko ścieżki.
 * Błędy HTTP (4xx/5xx) wyjdą jako HttpClientErrorException / HttpServerErrorException.
 */
@Component
public class RestTemplateSongifyClient implements SongifyClient {

    private static final String SONGS = "/songs";
    private static final String SONG_BY_ID = "/songs/{id}";

    private final RestTemplate restTemplate;

    public RestTemplateSongifyClient(RestTemplate songifyRestTemplate) {
        this.restTemplate = songifyRestTemplate;
    }

    @Override
    public GetAllSongsResponse getAllSongs(Integer limit) {
        String url = UriComponentsBuilder.fromPath(SONGS)
                .queryParamIfPresent("limit", java.util.Optional.ofNullable(limit))
                .toUriString();
        return restTemplate.getForObject(url, GetAllSongsResponse.class);
    }

    @Override
    public GetSongResponse getSongById(int id) {
        return restTemplate.getForObject(SONG_BY_ID, GetSongResponse.class, id);
    }

    @Override
    public CreateSongResponse createSong(CreateSongRequest request) {
        return restTemplate.postForObject(SONGS, request, CreateSongResponse.class);
    }

    @Override
    public UpdateSongResponse updateSong(int id, UpdateSongRequest request) {
        return restTemplate.exchange(SONG_BY_ID, HttpMethod.PUT, new HttpEntity<>(request),
                UpdateSongResponse.class, id).getBody();
    }

    @Override
    public PartiallyUpdateSongResponse partiallyUpdateSong(int id, PartiallyUpdateSongRequest request) {
        return restTemplate.patchForObject(SONG_BY_ID, request, PartiallyUpdateSongResponse.class, id);
    }

    @Override
    public DeleteSongResponse deleteSong(int id) {
        // Serwer zwraca ciało odpowiedzi także dla DELETE, dlatego exchange zamiast delete().
        return restTemplate.exchange(SONG_BY_ID, HttpMethod.DELETE, null,
                DeleteSongResponse.class, id).getBody();
    }

    @Override
    public String name() {
        return "RestTemplate";
    }
}
