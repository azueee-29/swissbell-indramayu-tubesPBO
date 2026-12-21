package model;

import java.util.Collections;
import java.util.List;

public class HalamanTamu {
    private List<Tamu> items = Collections.emptyList();
    private int page = 1;
    private int pageSize = 20;
    private int totalItems;

    public List<Tamu> getItems() { return items; }
    public void setItems(List<Tamu> items) { this.items = items; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }

    public int getTotalItems() { return totalItems; }
    public void setTotalItems(int totalItems) { this.totalItems = totalItems; }
}