package com.school.mgmt.dto.teacher;

import java.util.ArrayList;
import java.util.List;

/**
 * tea-3 批量录成绩响应。
 * fails 永远非 null(空也是空数组),与前端约定 data 字段始终存在的合同一致。
 *
 * 数值字段 int 默认 0,不做包装类 —— 前端永远拿到具体数字。
 */
public class GradeBatchResult {

    private int successCount;
    private int failCount;
    private List<FailDetail> fails = new ArrayList<>();

    public int getSuccessCount() { return successCount; }
    public void setSuccessCount(int successCount) { this.successCount = successCount; }

    public int getFailCount() { return failCount; }
    public void setFailCount(int failCount) { this.failCount = failCount; }

    public List<FailDetail> getFails() { return fails; }
    public void setFails(List<FailDetail> fails) { this.fails = fails; }

    /** 单条失败详情。msg 直接给前端展示,不做错误码翻译(已经在 Service 拼好) */
    public static class FailDetail {
        private Integer enrollmentId;
        private String msg;

        public Integer getEnrollmentId() { return enrollmentId; }
        public void setEnrollmentId(Integer enrollmentId) { this.enrollmentId = enrollmentId; }

        public String getMsg() { return msg; }
        public void setMsg(String msg) { this.msg = msg; }
    }
}
