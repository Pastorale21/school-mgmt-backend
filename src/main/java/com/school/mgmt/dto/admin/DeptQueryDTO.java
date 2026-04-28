package com.school.mgmt.dto.admin;

/**
 * 院系列表查询参数。Spring 把 GET /api/admin/departments?keyword=...&page=...
 * 这种 query string 自动映射到字段(setter 形式)。
 *
 * page 默认 1, pageSize 默认 20,在 Service 做边界保护(< 1 / > 100)。
 */
public class DeptQueryDTO {

    private Integer page = 1;
    private Integer pageSize = 20;
    private String keyword;

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
}
