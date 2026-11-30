package ru.circus.service;

import org.springframework.data.domain.Sort;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;

public abstract class SearchCriteria {

    private final String path;
    private final Set<String> sortableFields;
    private String sortField;
    private String sortDir;

    protected SearchCriteria(String path, Set<String> sortableFields, String sortField, String sortDir) {
        this.path = path;
        this.sortableFields = sortableFields;
        this.sortField = sortField;
        this.sortDir = sortDir;
    }

    protected abstract Map<String, Object> filters();

    public boolean isFiltered() {
        return filters().values().stream().anyMatch(Objects::nonNull);
    }

    public boolean isRangeInvalid() {
        return false;
    }

    public Sort toSort() {
        Sort.Direction direction = isAscending() ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, sortField).and(Sort.by("id"));
    }

    public String getUrl() {
        return url(sortField, sortDir);
    }

    public String sortUrl(String field) {
        return url(field, field.equals(sortField) && isAscending() ? "desc" : "asc");
    }

    public String sortClass(String field) {
        if (!field.equals(sortField)) {
            return "";
        }
        return isAscending() ? "sorted-asc" : "sorted-desc";
    }

    private boolean isAscending() {
        return "asc".equals(sortDir);
    }

    private String url(String field, String dir) {
        Map<String, Object> params = new LinkedHashMap<>(filters());
        params.put("sortField", field);
        params.put("sortDir", dir);
        StringJoiner query = new StringJoiner("&", path + "?", "");
        params.forEach((name, value) -> {
            if (value != null) {
                query.add(name + "=" + URLEncoder.encode(value.toString(), StandardCharsets.UTF_8));
            }
        });
        return query.toString();
    }

    public String getSortField() {
        return sortField;
    }

    public void setSortField(String sortField) {
        if (sortField != null && sortableFields.contains(sortField)) {
            this.sortField = sortField;
        }
    }

    public String getSortDir() {
        return sortDir;
    }

    public void setSortDir(String sortDir) {
        this.sortDir = "desc".equals(sortDir) ? "desc" : "asc";
    }
}
