package com.school.mgmt.dto.admin;

/**
 * adm-U7 单条失败明细。rowIndex 是 Excel 实际行号(表头第 1 行,数据从第 2 行起)。
 */
public class ImportFailItem {

    private int rowIndex;
    private String msg;

    public ImportFailItem() {}

    public ImportFailItem(int rowIndex, String msg) {
        this.rowIndex = rowIndex;
        this.msg = msg;
    }

    public int getRowIndex() { return rowIndex; }
    public void setRowIndex(int rowIndex) { this.rowIndex = rowIndex; }

    public String getMsg() { return msg; }
    public void setMsg(String msg) { this.msg = msg; }
}
