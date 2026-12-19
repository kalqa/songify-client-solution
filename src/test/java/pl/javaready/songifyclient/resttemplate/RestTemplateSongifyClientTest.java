package pl.javaready.songifyclient.resttemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import pl.javaready.songifyclient.dto.request.CreateSongRequest;
import pl.javaready.songifyclient.dto.request.PartiallyUpdateSongRequest;

/**
 * Test kontraktu: sprawdzamy, jaki request wysyła klient (metoda, URL, ciało JSON)
 * i jak parsuje odpowiedź serwera. Bez prawdziwego serwera.
 */
class RestTemplateSongifyClientTest {

    private static final String BASE = "http://songify.test";

    private MockRestServiceServer server;
    private RestTemplateSongifyClient client;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new org.springframework.boot.web.client.RestTemplateBuilder()
                .rootUri(BASE)
                .build();
        server = MockRestServiceServer.bindTo(restTemplate).build();
        client = new RestTemplateSongifyClient(restTemplate);
    }

    @Test
    void shouldGetSongById() {
        server.expect(requestTo(BASE + "/songs/1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"song": {"name": "Stitches", "artist": "Shawn Mendes"}}
                        """, MediaType.APPLICATION_JSON));

        var response = client.getSongById(1);

        assertThat(response.song().name()).isEqualTo("Stitches");
        assertThat(response.song().artist()).isEqualTo("Shawn Mendes");
        server.verify();
    }

    @Test
    void shouldSendLimitAsQueryParam() {
        server.expect(requestTo(BASE + "/songs?limit=2"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("""
                        {"songs": {"1": {"name": "a", "artist": "b"}, "2": {"name": "c", "artist": "d"}}}
                        """, MediaType.APPLICATION_JSON));

        assertThat(client.getAllSongs(2).songs()).hasSize(2);
        server.verify();
    }

    @Test
    void shouldPostSongWithJsonBody() {
        server.expect(requestTo(BASE + "/songs"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.songName").value("Stitches"))
                .andExpect(jsonPath("$.artist").value("Shawn Mendes"))
                .andRespond(withSuccess("""
                        {"song": {"name": "Stitches", "artist": "Shawn Mendes"}}
                        """, MediaType.APPLICATION_JSON));

        var response = client.createSong(new CreateSongRequest("Stitches", "Shawn Mendes"));

        assertThat(response.song().name()).isEqualTo("Stitches");
        server.verify();
    }

    @Test
    void shouldPatchOnlyProvidedFields() {
        server.expect(requestTo(BASE + "/songs/1"))
                .andExpect(method(HttpMethod.PATCH))
                .andExpect(content().json("{\"songName\": \"In My Blood\"}", true))
                .andRespond(withSuccess("""
                        {"updatedSong": {"name": "In My Blood", "artist": "Shawn Mendes"}}
                        """, MediaType.APPLICATION_JSON));

        var response = client.partiallyUpdateSong(1, new PartiallyUpdateSongRequest("In My Blood", null));

        assertThat(response.updatedSong().name()).isEqualTo("In My Blood");
        server.verify();
    }

    @Test
    void shouldThrowOnNotFound() {
        server.expect(requestTo(BASE + "/songs/999"))
                .andRespond(withResourceNotFound());

        assertThatThrownBy(() -> client.getSongById(999))
                .isInstanceOf(HttpClientErrorException.NotFound.class);
    }
}
