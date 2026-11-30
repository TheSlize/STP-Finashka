package ru.circus.service;

import ru.circus.model.BookingStatus;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class BookingCriteria extends SearchCriteria {

    private String performance;
    private String visitor;
    private BookingStatus status;

    public BookingCriteria() {
        super("/bookings", Set.of("id", "performance.title", "performance.startsAt", "visitor.fullName", "seats", "total", "status", "createdAt"),
                "createdAt", "desc");
    }

    @Override
    protected Map<String, Object> filters() {
        Map<String, Object> filters = new LinkedHashMap<>();
        filters.put("performance", performance);
        filters.put("visitor", visitor);
        filters.put("status", status);
        return filters;
    }

    public String getPerformance() {
        return performance;
    }

    public void setPerformance(String performance) {
        this.performance = performance;
    }

    public String getVisitor() {
        return visitor;
    }

    public void setVisitor(String visitor) {
        this.visitor = visitor;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }
}
