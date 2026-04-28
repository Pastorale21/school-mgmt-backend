package com.school.mgmt.dto.common;

import java.util.List;

/**
 * 分页响应通用包装。所有列表接口返回 Result&lt;PageResponse&lt;T&gt;&gt;。
 * 字段:total / page / page_size / list (snake_case 由全局 Jackson 策略转换)
 */
public class PageResponse<T> {

    private Long total;
    private Integer page;
    private Integer pageSize;
    private List<T> list;

    private PageResponse() {
    }

    public static <T> PageResponse<T> of(long total, int page, int pageSize, List<T> list) {
        PageResponse<T> p = new PageResponse<>();
        p.total = total;
        p.page = page;
        p.pageSize = pageSize;
        p.list = list;
        return p;
    }

    public Long getTotal() { return total; }
    public void setTotal(Long total) { this.total = total; }

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }

    public List<T> getList() { return list; }
    public void setList(List<T> list) { this.list = list; }
}
