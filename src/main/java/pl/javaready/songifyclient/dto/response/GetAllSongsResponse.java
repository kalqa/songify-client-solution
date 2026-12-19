package pl.javaready.songifyclient.dto.response;

import java.util.Map;

public record GetAllSongsResponse(Map<Integer, Song> songs) {
}
