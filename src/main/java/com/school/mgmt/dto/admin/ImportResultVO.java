package com.school.mgmt.dto.admin;

import java.util.ArrayList;
import java.util.List;

/**
 * adm-U7 批量导入结果。fails 永远非 null(空也是空数组),前端拿到 data 字段始终存在。
 *
 * 决策 Y3 全或全无:successCount=0 + failCount=N(收集了所有错)
 *                  或 successCount=N + failCount=0 + fails 空
 */
public class ImportResultVO {

    private int successCount;
    private int failCount;
    private List<ImportFailItem> fails = new ArrayList<>();

    public ImportResultVO() {}

    public ImportResultVO(int successCount, int failCount, List<ImportFailItem> fails) {
        this.successCount = successCount;
        this.failCount = failCount;
        this.fails = fails != null ? fails : new ArrayList<>();
    }

    public int getSuccessCount() { return successCount; }
    public void setSuccessCount(int successCount) { this.successCount = successCount; }

    public int getFailCount() { return failCount; }
    public void setFailCount(int failCount) { this.failCount = failCount; }

    public List<ImportFailItem> getFails() { return fails; }
    public void setFails(List<ImportFailItem> fails) { this.fails = fails; }
}
