package ru.circus.service;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class ArtistCriteria extends SearchCriteria {

    private String fullName;
    private String genre;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hiredFrom;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hiredTo;

    public ArtistCriteria() {
        super("/artists", Set.of("fullName", "genre", "birthDate", "hireDate"),
                "fullName", "asc");
    }

    @Override
    protected Map<String, Object> filters() {
        Map<String, Object> filters = new LinkedHashMap<>();
        filters.put("fullName", fullName);
        filters.put("genre", genre);
        filters.put("hiredFrom", hiredFrom);
        filters.put("hiredTo", hiredTo);
        return filters;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public LocalDate getHiredFrom() {
        return hiredFrom;
    }

    public void setHiredFrom(LocalDate hiredFrom) {
        this.hiredFrom = hiredFrom;
    }

    public LocalDate getHiredTo() {
        return hiredTo;
    }

    public void setHiredTo(LocalDate hiredTo) {
        this.hiredTo = hiredTo;
    }

    @Override
    public boolean isRangeInvalid() {
        return hiredFrom != null && hiredTo != null && hiredFrom.isAfter(hiredTo);
    }
}
