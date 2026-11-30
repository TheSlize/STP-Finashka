package ru.circus.service;

import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class PerformanceCriteria extends SearchCriteria {

    private String title;
    private String act;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFrom;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateTo;
    private BigDecimal maxPrice;

    public PerformanceCriteria() {
        super("/performances", Set.of("title", "startsAt", "price", "freeSeats", "ageLimit"),
                "startsAt", "desc");
    }

    @Override
    protected Map<String, Object> filters() {
        Map<String, Object> filters = new LinkedHashMap<>();
        filters.put("title", title);
        filters.put("act", act);
        filters.put("dateFrom", dateFrom);
        filters.put("dateTo", dateTo);
        filters.put("maxPrice", maxPrice);
        return filters;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAct() {
        return act;
    }

    public void setAct(String act) {
        this.act = act;
    }

    public LocalDate getDateFrom() {
        return dateFrom;
    }

    public void setDateFrom(LocalDate dateFrom) {
        this.dateFrom = dateFrom;
    }

    public LocalDate getDateTo() {
        return dateTo;
    }

    public void setDateTo(LocalDate dateTo) {
        this.dateTo = dateTo;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    @Override
    public boolean isRangeInvalid() {
        return dateFrom != null && dateTo != null && dateFrom.isAfter(dateTo);
    }
}
