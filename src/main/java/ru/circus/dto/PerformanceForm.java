package ru.circus.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PerformanceForm {

    private Long id;

    @NotBlank(message = "Введите название")
    @Size(max = 255, message = "Не более 255 символов")
    private String title;

    @NotNull(message = "Укажите дату и время")
    @Future(message = "Дата должна быть в будущем")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startsAt;

    @NotNull(message = "Укажите цену")
    @DecimalMin(value = "1", message = "Не меньше 1 рубля")
    @Digits(integer = 6, fraction = 2, message = "Не больше 999999,99")
    private BigDecimal price;

    @NotNull(message = "Укажите число мест")
    @Min(value = 1, message = "Не меньше 1 места")
    @Max(value = 5000, message = "Не больше 5000 мест")
    private Integer seats;

    @NotNull(message = "Укажите возрастное ограничение")
    @Min(value = 0, message = "Не меньше 0")
    @Max(value = 18, message = "Не больше 18")
    private Integer ageLimit;

    @NotEmpty(message = "Выберите хотя бы один номер")
    private List<Long> actIds = new ArrayList<>();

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

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(LocalDateTime startsAt) {
        this.startsAt = startsAt;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getSeats() {
        return seats;
    }

    public void setSeats(Integer seats) {
        this.seats = seats;
    }

    public Integer getAgeLimit() {
        return ageLimit;
    }

    public void setAgeLimit(Integer ageLimit) {
        this.ageLimit = ageLimit;
    }

    public List<Long> getActIds() {
        return actIds;
    }

    public void setActIds(List<Long> actIds) {
        this.actIds = actIds;
    }
}
