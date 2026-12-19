package pl.javaready.songifyclient.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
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
 * Deklaratywny klient Songify na Feign: opisujemy interfejs, a implementację generuje Spring.
 * Błędy HTTP wyjdą jako FeignException (np. FeignException.NotFound dla 404).
 */
@FeignClient(name = "songify", url = "${songify.server.url}", path = "/songs")
public interface SongifyFeignApi {

    @GetMapping
    GetAllSongsResponse getAllSongs(@RequestParam(value = "limit", required = false) Integer limit);

    @GetMapping("/{id}")
    GetSongResponse getSongById(@PathVariable("id") int id);

    @PostMapping
    CreateSongResponse createSong(@RequestBody CreateSongRequest request);

    @PutMapping("/{id}")
    UpdateSongResponse updateSong(@PathVariable("id") int id, @RequestBody UpdateSongRequest request);

    @PatchMapping("/{id}")
    PartiallyUpdateSongResponse partiallyUpdateSong(@PathVariable("id") int id,
                                                    @RequestBody PartiallyUpdateSongRequest request);

    @DeleteMapping("/{id}")
    DeleteSongResponse deleteSong(@PathVariable("id") int id);
}
