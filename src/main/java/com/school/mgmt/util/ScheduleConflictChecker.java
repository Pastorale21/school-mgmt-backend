package com.school.mgmt.util;

import com.school.mgmt.entity.CourseSchedule;

import java.util.List;
import java.util.Objects;

/**
 * 课程时间冲突检测。
 *
 * 两个时间段冲突当且仅当:
 *   1) 同一周几(day_of_week 相等)
 *   2) 节次区间重叠 [a.startSection, a.endSection] ∩ [b.startSection, b.endSection] != ∅
 *   3) 周次区间重叠 [a.startWeek, a.endWeek] ∩ [b.startWeek, b.endWeek] != ∅
 *
 * 区间重叠判定:a.start <= b.end && b.start <= a.end
 *
 * stu-2 / stu-4 共用,放在 util 包以避免 Service 之间依赖。
 */
public final class ScheduleConflictChecker {

    private ScheduleConflictChecker() {
    }

    public static boolean conflicts(CourseSchedule a, CourseSchedule b) {
        if (!Objects.equals(a.getDayOfWeek(), b.getDayOfWeek())) {
            return false;
        }
        boolean sectionOverlap =
                a.getStartSection() <= b.getEndSection() && b.getStartSection() <= a.getEndSection();
        boolean weekOverlap =
                a.getStartWeek() <= b.getEndWeek() && b.getStartWeek() <= a.getEndWeek();
        return sectionOverlap && weekOverlap;
    }

    /** 任意一对冲突返回 true。candidate 与 existing 中任何一项冲突即视为整体冲突。 */
    public static boolean anyConflict(List<CourseSchedule> candidate, List<CourseSchedule> existing) {
        for (CourseSchedule a : candidate) {
            for (CourseSchedule b : existing) {
                if (conflicts(a, b)) return true;
            }
        }
        return false;
    }
}
