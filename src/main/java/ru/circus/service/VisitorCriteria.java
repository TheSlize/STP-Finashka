package ru.circus.service;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class VisitorCriteria extends SearchCriteria {

    private String fullName;
    private String phone;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate bornFrom;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate bornTo;

    public VisitorCriteria() {
        super("/visitors", Set.of("fullName", "birthDate", "phone", "email", "registeredAt"),
                "fullName", "asc");
    }

    @Override
    protected Map<String, Object> filters() {
        Map<String, Object> filters = new LinkedHashMap<>();
        filters.put("fullName", fullName);
        filters.put("phone", phone);
        filters.put("bornFrom", bornFrom);
        filters.put("bornTo", bornTo);
        return filters;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getBornFrom() {
        return bornFrom;
    }

    public void setBornFrom(LocalDate bornFrom) {
        this.bornFrom = bornFrom;
    }

    public LocalDate getBornTo() {
        return bornTo;
    }

    public void setBornTo(LocalDate bornTo) {
        this.bornTo = bornTo;
    }

    @Override
    public boolean isRangeInvalid() {
        return bornFrom != null && bornTo != null && bornFrom.isAfter(bornTo);
    }
}
