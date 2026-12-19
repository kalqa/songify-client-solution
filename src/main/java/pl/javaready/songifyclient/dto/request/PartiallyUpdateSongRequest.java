package pl.javaready.songifyclient.dto.request;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * PATCH: wysyłamy tylko te pola, które chcemy zmienić (null-e pomijamy w JSON-ie).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PartiallyUpdateSongRequest(String songName, String artist) {
}
