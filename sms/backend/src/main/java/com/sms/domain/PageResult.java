package com.sms.domain;

import java.util.List;

/**
 * Generic paginated response container.
 */
public class PageResult<T> {

    private final List<T> items;
    private final int page;
    private final int size;
    private final int total;
    private final int totalPages;

    public PageResult(List<T> items, int page, int size, int total) {
        this.items = List.copyOf(items);
        this.page = Math.max(1, page);
        this.size = Math.max(1, size);
        this.total = Math.max(0, total);
        this.totalPages = this.total == 0 ? 1 : (int) Math.ceil((double) this.total / this.size);
    }

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public int getTotal() {
        return total;
    }

    public int getTotalPages() {
        return totalPages;
    }
}
