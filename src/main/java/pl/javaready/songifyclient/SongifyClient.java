package pl.javaready.songifyclient;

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
 * Wspólny kontrakt klienta API Songify. Mamy dwie implementacje: RestTemplate i Feign.
 */
public interface SongifyClient {

    /** @param limit opcjonalny limit piosenek (null = wszystkie) */
    GetAllSongsResponse getAllSongs(Integer limit);

    GetSongResponse getSongById(int id);

    CreateSongResponse createSong(CreateSongRequest request);

    UpdateSongResponse updateSong(int id, UpdateSongRequest request);

    PartiallyUpdateSongResponse partiallyUpdateSong(int id, PartiallyUpdateSongRequest request);

    DeleteSongResponse deleteSong(int id);

    /** Nazwa do logów, żeby było widać, który klient odpowiada. */
    String name();
}
