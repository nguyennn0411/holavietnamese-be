package com.sep490.backend.modules.learning.progress.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử tính cấp độ học viên từ điểm kinh nghiệm XP.
 * Loại kiểm thử: Unit Test. Bao gồm ngưỡng cấp 1, cấp 2
 * và cấp tối đa 10 cùng phần trăm tiến độ.
 */
class UserLevelCalculatorTests {

    // Trường hợp: Học viên có 0 hoặc 50 XP trong cấp 1 (0–99 XP).
    // Mong đợi: Cấp 1, ngưỡng kế 100 XP và tiến độ lần lượt 0%/50%.
    @Test
    @DisplayName("Level 1 for 0 - 99 XP")
    void testLevelOne() {
        var infoZero = UserLevelCalculator.calculate(0);
        assertEquals(1, infoZero.getCurrentLevel());
        assertEquals("Tập Sự Khởi Đầu", infoZero.getLevelTitle());
        assertEquals(0, infoZero.getCurrentLevelMinXp());
        assertEquals(100, infoZero.getNextLevelRequiredXp());
        assertEquals(0, infoZero.getLevelProgressPercent());

        var infoHalf = UserLevelCalculator.calculate(50);
        assertEquals(1, infoHalf.getCurrentLevel());
        assertEquals(50, infoHalf.getLevelProgressPercent());
    }

    // Trường hợp: Học viên có 100 hoặc 175 XP trong cấp 2 (100–249 XP).
    // Mong đợi: Cấp 2, ngưỡng kế 250 XP và tiến độ 0%/50%.
    @Test
    @DisplayName("Level 2 for 100 - 249 XP")
    void testLevelTwo() {
        var info = UserLevelCalculator.calculate(100);
        assertEquals(2, info.getCurrentLevel());
        assertEquals("Người Khám Phá", info.getLevelTitle());
        assertEquals(100, info.getCurrentLevelMinXp());
        assertEquals(250, info.getNextLevelRequiredXp());
        assertEquals(0, info.getLevelProgressPercent());

        var infoMid = UserLevelCalculator.calculate(175);
        assertEquals(2, infoMid.getCurrentLevel());
        assertEquals(50, infoMid.getLevelProgressPercent());
    }

    // Trường hợp: Học viên đạt 5.000 XP, vượt ngưỡng cấp 10 là 4.250 XP.
    // Mong đợi: Danh hiệu Bậc Thầy Tiếng Việt và tiến độ cấp tối đa 100%.
    @Test
    @DisplayName("Level 10 for 4250+ XP")
    void testLevelTenMaster() {
        var info = UserLevelCalculator.calculate(5000);
        assertEquals(10, info.getCurrentLevel());
        assertEquals("Bậc Thầy Tiếng Việt", info.getLevelTitle());
        assertEquals(4250, info.getCurrentLevelMinXp());
        assertEquals(100, info.getLevelProgressPercent());
    }
}
