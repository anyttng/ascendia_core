package com.ascendiacore.gui.base.hint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GapFillTest {
    private static final int NARROW_PIXELS = 4;
    private static final int WIDE_PIXELS = 5;

    @Test
    void everyGapOfATooltipIsFilledToThePixel() {
        for (int gapPixels = 12; gapPixels <= 170; gapPixels++) {
            assertEquals(gapPixels, widthPixels(GapFill.of(gapPixels, NARROW_PIXELS, WIDE_PIXELS), NARROW_PIXELS, WIDE_PIXELS));
        }
    }

    @Test
    void aFontWhoseSpacesDoNotFitNeverGoesPastTheGap() {
        GapFill fill = GapFill.of(23, 4, 4);
        assertEquals(20, widthPixels(fill, 4, 4));
        assertTrue(widthPixels(GapFill.of(23, 6, 8), 6, 8) <= 23);
        assertEquals(new GapFill(1, 0), GapFill.of(23, 0, 1));
    }

    private static int widthPixels(GapFill fill, int narrowPixels, int widePixels) {
        return fill.narrowCount() * narrowPixels + fill.wideCount() * widePixels;
    }
}
