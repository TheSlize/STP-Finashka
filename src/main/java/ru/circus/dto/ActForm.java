package ru.circus.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

public class ActForm {

    private Long id;

    @NotBlank(message = "Введите название")
    @Size(max = 255, message = "Не более 255 символов")
    private String title;

    @NotBlank(message = "Введите жанр")
    @Size(max = 100, message = "Не более 100 символов")
    private String genre;

    @NotNull(message = "Укажите длительность")
    @Min(value = 1, message = "Не меньше 1 минуты")
    @Max(value = 120, message = "Не больше 120 минут")
    private Integer duration;

    @Size(max = 1000, message = "Не более 1000 символов")
    private String description;

    @NotEmpty(message = "Выберите хотя бы одного артиста")
    private List<Long> artistIds = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Long> getArtistIds() {
        return artistIds;
    }

    public void setArtistIds(List<Long> artistIds) {
        this.artistIds = artistIds;
    }
}
