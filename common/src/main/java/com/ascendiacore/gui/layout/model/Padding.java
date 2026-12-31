package com.ascendiacore.gui.layout.model;

public record Padding(int leftPixels, int topPixels, int rightPixels, int bottomPixels) {
    public static final Padding NONE = all(0);

    public static Padding all(int pixels) {
        return new Padding(pixels, pixels, pixels, pixels);
    }

    public int widthPixels() {
        return leftPixels + rightPixels;
    }

    public int heightPixels() {
        return topPixels + bottomPixels;
    }
}
