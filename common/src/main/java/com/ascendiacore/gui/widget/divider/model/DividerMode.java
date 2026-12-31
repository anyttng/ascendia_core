package com.ascendiacore.gui.widget.divider.model;

public enum DividerMode {
    PLAIN(1),
    CAPPED(5);

    private final int heightPixels;

    DividerMode(int heightPixels) {
        this.heightPixels = heightPixels;
    }

    public int getHeightPixels() {
        return heightPixels;
    }
}
