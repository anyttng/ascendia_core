package com.ascendiacore.gui.widget.slot;

import com.ascendiacore.gui.base.component.GuiComponent;
import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.base.draw.Icon;
import com.ascendiacore.gui.base.draw.TextMetrics;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.base.property.Property;
import com.ascendiacore.gui.widget.slot.model.SlotStyle;

public final class Slot extends GuiComponent {
    public static final int BORDER_PIXELS = 1;
    public static final int SIZE_PIXELS = Icon.SIZE_PIXELS + 2 * BORDER_PIXELS;

    private final SlotStyle style;
    private final Property<Icon> icon;

    public Slot(SlotStyle style, Property<Icon> icon) {
        this.style = style;
        this.icon = icon;
    }

    public static Slot of(SlotStyle style, Icon icon) {
        return new Slot(style, Property.of(icon));
    }

    public static Slot empty(SlotStyle style) {
        return of(style, Icon.EMPTY);
    }

    @Override
    public boolean isInteractive() {
        return false;
    }

    @Override
    public boolean isContaining(double pointX, double pointY) {
        int left = getLeft();
        int top = getTop();
        return pointX >= left && pointY >= top && pointX < left + SIZE_PIXELS && pointY < top + SIZE_PIXELS;
    }

    @Override
    public Size naturalSize(TextMetrics metrics) {
        return new Size(SIZE_PIXELS, SIZE_PIXELS);
    }

    @Override
    protected void drawContent(Canvas canvas) {
        int left = getLeft();
        int top = getTop();
        canvas.sprite(style.sprite(), left, top, SIZE_PIXELS, SIZE_PIXELS);
        icon.get().draw(canvas, left + BORDER_PIXELS, top + BORDER_PIXELS);
        if (isHovered()) {
            canvas.overlay(left + BORDER_PIXELS, top + BORDER_PIXELS, Icon.SIZE_PIXELS, Icon.SIZE_PIXELS, style.hoverColor());
        }
    }

    private int getLeft() {
        return getX() + (getWidthPixels() - SIZE_PIXELS) / 2;
    }

    private int getTop() {
        return getY() + (getHeightPixels() - SIZE_PIXELS) / 2;
    }
}
