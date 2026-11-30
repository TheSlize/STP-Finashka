package ru.circus.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class ActCriteria extends SearchCriteria {

    private String title;
    private String genre;
    private String artist;
    private Integer maxDuration;

    public ActCriteria() {
        super("/acts", Set.of("title", "genre", "duration"),
                "title", "asc");
    }

    @Override
    protected Map<String, Object> filters() {
        Map<String, Object> filters = new LinkedHashMap<>();
        filters.put("title", title);
        filters.put("genre", genre);
        filters.put("artist", artist);
        filters.put("maxDuration", maxDuration);
        return filters;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public Integer getMaxDuration() {
        return maxDuration;
    }

    public void setMaxDuration(Integer maxDuration) {
        this.maxDuration = maxDuration;
    }
}
