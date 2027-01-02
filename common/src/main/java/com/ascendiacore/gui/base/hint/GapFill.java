package com.ascendiacore.gui.base.hint;

public record GapFill(int narrowCount, int wideCount) {
    public static GapFill of(int gapPixels, int narrowPixels, int widePixels) {
        if (narrowPixels <= 0) {
            return new GapFill(1, 0);
        }
        for (int wideCount = 0; widePixels > narrowPixels && wideCount < narrowPixels && wideCount * widePixels <= gapPixels; wideCount++) {
            int leftPixels = gapPixels - wideCount * widePixels;
            if (leftPixels % narrowPixels == 0) {
                return new GapFill(leftPixels / narrowPixels, wideCount);
            }
        }
        return new GapFill(Math.max(0, gapPixels) / narrowPixels, 0);
    }
}
