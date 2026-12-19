package pl.javaready.songifyclient.feign;

import org.springframework.stereotype.Component;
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
 * Cienki adapter: dzięki niemu Feign i RestTemplate mają ten sam kontrakt (SongifyClient)
 * i scenariusz demo możemy napisać raz.
 */
@Component
class FeignSongifyClient implements SongifyClient {

    private final SongifyFeignApi api;

    FeignSongifyClient(SongifyFeignApi api) {
        this.api = api;
    }

    @Override
    public GetAllSongsResponse getAllSongs(Integer limit) {
        return api.getAllSongs(limit);
    }

    @Override
    public GetSongResponse getSongById(int id) {
        return api.getSongById(id);
    }

    @Override
    public CreateSongResponse createSong(CreateSongRequest request) {
        return api.createSong(request);
    }

    @Override
    public UpdateSongResponse updateSong(int id, UpdateSongRequest request) {
        return api.updateSong(id, request);
    }

    @Override
    public PartiallyUpdateSongResponse partiallyUpdateSong(int id, PartiallyUpdateSongRequest request) {
        return api.partiallyUpdateSong(id, request);
    }

    @Override
    public DeleteSongResponse deleteSong(int id) {
        return api.deleteSong(id);
    }

    @Override
    public String name() {
        return "Feign";
    }
}
