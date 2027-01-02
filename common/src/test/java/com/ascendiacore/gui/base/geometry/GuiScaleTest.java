package com.ascendiacore.gui.base.geometry;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GuiScaleTest {
    private static final Size ROOM = new Size(592, 256);
    private static final Size FULL_HD = new Size(1920, 1080);

    @ParameterizedTest
    @CsvSource({"1920, 1080, 4, 3", "2560, 1440, 6, 4", "3840, 2160, 9, 6", "1280, 720, 3, 2", "854, 480, 2, 1"})
    void largestScaleThatGivesTheRoom(int displayWidth, int displayHeight, int autoScale, int expected) {
        assertEquals(expected, GuiScale.toScaleWithRoom(new Size(displayWidth, displayHeight), ROOM, autoScale, false));
    }

    @Test
    void scaleOfThePlayerStaysWhenItGivesTheRoom() {
        assertEquals(2, GuiScale.toScaleWithRoom(FULL_HD, ROOM, 2, false));
    }

    @Test
    void displayTooSmallForAnyScaleTakesTheSmallest() {
        assertEquals(1, GuiScale.toScaleWithRoom(new Size(400, 200), ROOM, 1, false));
    }

    @Test
    void forcedUnicodeFontKeepsTheScaleEven() {
        assertEquals(2, GuiScale.toScaleWithRoom(FULL_HD, ROOM, 4, true));
        assertEquals(1, GuiScale.toScaleWithRoom(new Size(854, 480), ROOM, 2, true));
    }
}
