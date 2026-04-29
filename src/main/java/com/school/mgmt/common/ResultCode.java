package com.school.mgmt.common;

/**
 * 统一错误码枚举。
 * msg 文案与 docs/api/ 接口文档 6.1 错误码表一字不差,前端按文档对接。
 * 段位约定见 CLAUDE.md §5.2:
 *   1xxx 认证 / 2xxx 用户 / 3xxx 课程 / 4xxx 选课 / 5xxx 成绩 / 9xxx 系统
 */
public enum ResultCode {

    SUCCESS(0, "ok"),

    LOGIN_FAILED(1001, "用户名或密码错误"),
    TOKEN_INVALID(1002, "未登录或 token 无效"),
    TOKEN_EXPIRED(1003, "token 已过期"),
    FORBIDDEN(1004, "无权限访问"),
    ACCOUNT_DISABLED(1005, "账号已停用"),
    OLD_PASSWORD_WRONG(1006, "原密码错误"),
    NEW_PASSWORD_INVALID(1007, "新密码格式不合法"),

    USERNAME_EXISTS(2001, "用户名已存在"),
    REF_ID_EXISTS(2002, "学号或工号已存在"),
    CANNOT_DEACTIVATE_SELF(2003, "不能停用自己"),

    OFFERING_EXISTS(3001, "开课已存在(同课程+学期+班次)"),
    TEACHER_TIME_CONFLICT(3002, "教师时间冲突"),
    CLASSROOM_TIME_CONFLICT(3003, "教室时间冲突"),

    COURSE_ID_EXISTS(3010, "课程编号已存在"),
    COURSE_WEIGHT_INVALID(3011, "平时分与考试分权重之和必须等于 1.0"),
    COURSE_REFERENCED(3012, "课程已被开课引用,不可删除"),

    OFFERING_PHASE_FORBIDDEN(3040, "当前学期阶段不允许此操作"),
    OFFERING_CAPACITY_BELOW_ENROLLED(3041, "容量不能小于已选人数"),
    OFFERING_HAS_ENROLLMENTS(3042, "开课已被学生选课,不可删除"),
    SCHEDULE_NOT_BELONG_TO_OFFERING(3043, "排课不属于该开课"),

    SEMESTER_NAME_EXISTS(3020, "学期名称已存在"),
    SEMESTER_DATE_INVALID(3021, "学期开始日期必须早于结束日期"),
    SEMESTER_FINISHED_CANNOT_CURRENT(3023, "已结束的学期不可设为当前学期"),

    SEMESTER_PHASE_TRANSITION_INVALID(3030, "学期阶段迁移非法,如需强制可加 force=true"),

    ENROLL_NOT_ENROLL_PHASE(4001, "当前不在选课阶段"),
    ENROLL_DUPLICATE(4002, "已选过该课程"),
    ENROLL_FULL(4003, "课程容量已满"),
    ENROLL_TIME_CONFLICT(4004, "与已选课程时间冲突"),
    ENROLL_OVER_CREDITS(4005, "超过本学期选课学分上限"),
    ENROLL_NOT_DROP_PHASE(4006, "当前不在退课阶段"),
    ENROLL_NOT_OWNER(4007, "选课记录不属于当前用户"),
    ENROLL_CANNOT_DROP(4008, "该课程不可退"),

    GRADE_NOT_GRADING_PHASE(5001, "当前不在成绩录入阶段"),
    GRADE_SCORE_OUT_OF_RANGE(5002, "分数超出范围"),
    GRADE_ALREADY_SUBMITTED(5003, "成绩已提交,不可修改"),
    GRADE_INCOMPLETE(5004, "存在未录入成绩的学生"),
    GRADE_ALREADY_SUBMITTED_BATCH(5005, "已提交,不可重复操作"),
    GRADE_NOT_SUBMITTED(5006, "该课程成绩未提交,不可审核"),
    GRADE_ALREADY_AUDITED(5007, "该课程成绩已审核"),
    GRADE_NOTHING_TO_REJECT(5008, "该课程没有可打回的成绩"),

    GPA_RULE_RANGE_GAP(6001, "GPA 规则区间存在缝隙,合并后未覆盖 [0, 100]"),
    GPA_RULE_RANGE_OVERLAP(6002, "GPA 规则区间存在重叠"),
    GPA_RULE_RANGE_INVALID(6003, "min_score 必须严格小于 max_score"),

    PARAM_INVALID(9001, "参数错误"),
    RESOURCE_NOT_FOUND(9002, "资源不存在"),
    OPERATION_CONFLICT(9003, "操作冲突"),
    SYSTEM_ERROR(9999, "服务器内部错误");

    private final int code;
    private final String msg;

    ResultCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    /**
     * 反查:根据 code 找对应枚举。
     * 找不到兜底返回 SYSTEM_ERROR,不抛异常,避免错误处理链自己再炸一次。
     */
    public static ResultCode fromCode(int code) {
        for (ResultCode rc : values()) {
            if (rc.code == code) {
                return rc;
            }
        }
        return SYSTEM_ERROR;
    }
}
