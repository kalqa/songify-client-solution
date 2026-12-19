package pl.javaready.songifyclient.dto.response;

/**
 * status to w JSON-ie zwykły napis (np. "OK"), dlatego String, a nie HttpStatus.
 */
public record DeleteSongResponse(String message, String status) {
}
