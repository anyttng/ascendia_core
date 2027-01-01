package com.ascendiacore.gui.base.draw;

public record TextureRegion(int left, int top, int widthPixels, int heightPixels) {
    public static final int TEXTURE_SIZE_PIXELS = 16;
    public static final TextureRegion WHOLE = new TextureRegion(0, 0, TEXTURE_SIZE_PIXELS, TEXTURE_SIZE_PIXELS);

    public TextureRegion {
        if (left < 0 || top < 0 || widthPixels <= 0 || heightPixels <= 0
                || left + widthPixels > TEXTURE_SIZE_PIXELS || top + heightPixels > TEXTURE_SIZE_PIXELS) {
            throw new IllegalArgumentException("A region must lie inside a texture of " + TEXTURE_SIZE_PIXELS + " by "
                    + TEXTURE_SIZE_PIXELS + ": " + left + ", " + top + ", " + widthPixels + ", " + heightPixels);
        }
    }
}
