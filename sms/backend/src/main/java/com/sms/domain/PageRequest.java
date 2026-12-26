package com.sms.domain;

/**
 * Normalized pagination, filter, and sort request for student search.
 */
public class PageRequest {

    public static final int DEFAULT_SIZE = 10;
    public static final int MAX_SIZE = 50;

    private final int page;
    private final int size;
    private final String q;
    private final String course;
    private final SortField sort;
    private final SortDir dir;

    public PageRequest(int page, int size, String q, String course, SortField sort, SortDir dir) {
        this.page = Math.max(1, page);
        this.size = size <= 0 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        this.q = normalize(q);
        this.course = normalize(course);
        this.sort = sort == null ? SortField.CREATED_AT : sort;
        this.dir = dir == null ? SortDir.DESC : dir;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public String getQ() {
        return q;
    }

    public String getCourse() {
        return course;
    }

    public SortField getSort() {
        return sort;
    }

    public SortDir getDir() {
        return dir;
    }

    public int getOffset() {
        return (page - 1) * size;
    }

    private String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return raw.trim();
    }
}
