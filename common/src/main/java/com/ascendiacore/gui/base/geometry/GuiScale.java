package com.ascendiacore.gui.base.geometry;

public final class GuiScale {
    private static final int SMALLEST = 1;
    private static final int UNICODE_STEP = 2;

    public static int toScaleWithRoom(Size display, Size room, int playerScale, boolean isUnicodeForced) {
        int fitting = Math.min(display.widthPixels() / room.widthPixels(), display.heightPixels() / room.heightPixels());
        int scale = Math.clamp(fitting, SMALLEST, Math.max(SMALLEST, playerScale));
        return isUnicodeForced && scale > SMALLEST ? scale - scale % UNICODE_STEP : scale;
    }

    private GuiScale() {
    }
}
