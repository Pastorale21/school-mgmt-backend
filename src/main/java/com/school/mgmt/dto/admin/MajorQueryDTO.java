package com.school.mgmt.dto.admin;

/**
 * 专业列表查询参数。
 * deptId 可选 —— 按院系筛选。
 * keyword 可选 —— 模糊搜 major_name。
 */
public class MajorQueryDTO {

    private Integer page = 1;
    private Integer pageSize = 20;
    private Integer deptId;
    private String keyword;

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }

    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }

    public Integer getDeptId() { return deptId; }
    public void setDeptId(Integer deptId) { this.deptId = deptId; }

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
}
