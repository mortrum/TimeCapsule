package com.example.timecapsule.api.common;

import java.util.List;

public class PagedResponse<T> {

    private List<T> items;
    private int limit;
    private int offset;
    private long total;

    public PagedResponse(List<T> items, int limit, int offset, long total) {
        this.items = items;
        this.limit = limit;
        this.offset = offset;
        this.total = total;
    }

    public List<T> getItems() { return items; }
    public int getLimit() { return limit; }
    public int getOffset() { return offset; }
    public long getTotal() { return total; }
}