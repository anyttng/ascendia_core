package com.ascendiacore.gui.widget.divider;

import com.ascendiacore.gui.base.component.GuiComponent;
import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.base.draw.TextMetrics;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.widget.divider.model.DividerMode;
import com.ascendiacore.gui.widget.divider.model.DividerStyle;

public final class Divider extends GuiComponent {
    private final DividerStyle style;
    private final DividerMode mode;

    public Divider(DividerStyle style, DividerMode mode) {
        this.style = style;
        this.mode = mode;
    }

    @Override
    public boolean isInteractive() {
        return false;
    }

    @Override
    public Size naturalSize(TextMetrics metrics) {
        return new Size(getWidthPixels(), mode.getHeightPixels());
    }

    @Override
    protected void drawContent(Canvas canvas) {
        int top = getY() + (getHeightPixels() - mode.getHeightPixels()) / 2;
        canvas.sprite(style.getSprite(mode), getX(), top, getWidthPixels(), mode.getHeightPixels());
    }
}
