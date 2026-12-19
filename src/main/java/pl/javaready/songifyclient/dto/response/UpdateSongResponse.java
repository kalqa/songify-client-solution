package pl.javaready.songifyclient.dto.response;

/**
 * Uwaga: PUT zwraca płaską strukturę {"song": "nazwa", "artist": "..."},
 * a nie obiekt Song - inaczej niż GET, POST i PATCH.
 */
public record UpdateSongResponse(String song, String artist) {
}
