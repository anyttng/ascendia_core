package com.ascendiacore.gui.widget.label;

import java.util.ArrayList;
import java.util.List;

import com.ascendiacore.gui.base.component.GuiComponent;
import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.base.draw.TextFit;
import com.ascendiacore.gui.base.draw.TextMetrics;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.base.property.Property;
import com.ascendiacore.gui.widget.label.model.LabelForm;
import com.ascendiacore.gui.widget.label.model.LabelRole;
import com.ascendiacore.gui.widget.label.model.TextAlign;
import com.ascendiacore.gui.widget.panel.model.FillStyle;

import net.minecraft.network.chat.Component;

public final class Label extends GuiComponent {
    private static final int LINE_HEIGHT_PIXELS = 9;
    private static final int LINE_GAP_PIXELS = 1;
    private static final int TITLE_SCALE = 2;

    private final Property<FillStyle> fill;
    private Property<LabelRole> role;
    private Property<Component> text;
    private TextAlign align = TextAlign.LEFT;
    private LabelForm form = LabelForm.LINE;
    private int maxLineCount = Integer.MAX_VALUE;

    public Label(FillStyle fill, LabelRole role, Component text) {
        this(Property.of(fill), role, text);
    }

    public Label(Property<FillStyle> fill, LabelRole role, Component text) {
        this.fill = fill;
        this.role = Property.of(role);
        this.text = Property.of(text);
    }

    public void setText(Property<Component> text) {
        this.text = text;
    }

    public void setRole(Property<LabelRole> role) {
        this.role = role;
    }

    public void setAlign(TextAlign align) {
        this.align = align;
    }

    public void setForm(LabelForm form) {
        this.form = form;
    }

    public void setMaxLineCount(int maxLineCount) {
        if (maxLineCount < 1) {
            throw new IllegalArgumentException("A paragraph needs at least one line: " + maxLineCount);
        }
        this.maxLineCount = maxLineCount;
    }

    @Override
    public boolean isInteractive() {
        return false;
    }

    @Override
    public Component getNarration() {
        return text.get();
    }

    @Override
    public Size naturalSize(TextMetrics metrics) {
        int scale = form == LabelForm.TITLE ? TITLE_SCALE : 1;
        return new Size(scale * metrics.textWidthPixels(text.get()), scale * LINE_HEIGHT_PIXELS);
    }

    @Override
    public Size naturalSizeIn(TextMetrics metrics, int roomWidthPixels) {
        return switch (form) {
            case LINE -> naturalSize(metrics);
            case TITLE -> {
                int scale = getTitleScale(metrics, roomWidthPixels);
                yield new Size(scale * metrics.textWidthPixels(text.get()), scale * LINE_HEIGHT_PIXELS);
            }
            case PARAGRAPH -> {
                List<Component> lines = getLines(metrics, roomWidthPixels);
                int widestPixels = lines.stream().mapToInt(metrics::textWidthPixels).max().orElse(0);
                yield new Size(widestPixels, getLinesHeightPixels(lines.size()));
            }
        };
    }

    @Override
    protected void drawContent(Canvas canvas) {
        switch (form) {
            case LINE -> drawLines(canvas, List.of(TextFit.fit(text.get(), getWidthPixels(), canvas)));
            case TITLE -> drawTitle(canvas);
            case PARAGRAPH -> drawLines(canvas, getLines(canvas, getWidthPixels()));
        }
    }

    private void drawTitle(Canvas canvas) {
        int scale = getTitleScale(canvas, getWidthPixels());
        if (scale == 1) {
            drawLines(canvas, List.of(TextFit.fit(text.get(), getWidthPixels(), canvas)));
            return;
        }
        FillStyle palette = fill.get();
        int left = getLeft(scale * canvas.textWidthPixels(text.get()));
        int top = getY() + (getHeightPixels() - scale * LINE_HEIGHT_PIXELS) / 2;
        canvas.scaledText(text.get(), left, top, scale, getColor(palette), palette.hasInkShadow());
    }

    private void drawLines(Canvas canvas, List<Component> lines) {
        FillStyle palette = fill.get();
        int top = getY() + (getHeightPixels() - getLinesHeightPixels(lines.size())) / 2;
        for (Component line : lines) {
            canvas.text(line, getLeft(canvas.textWidthPixels(line)), top, getColor(palette), palette.hasInkShadow());
            top += LINE_HEIGHT_PIXELS + LINE_GAP_PIXELS;
        }
    }

    private List<Component> getLines(TextMetrics metrics, int roomWidthPixels) {
        List<Component> lines = metrics.wrapLines(text.get(), roomWidthPixels);
        if (lines.size() <= maxLineCount) {
            return lines;
        }
        List<Component> kept = new ArrayList<>(lines.subList(0, maxLineCount));
        kept.set(maxLineCount - 1, TextFit.endWithDots(kept.getLast(), roomWidthPixels, metrics));
        return kept;
    }

    private int getTitleScale(TextMetrics metrics, int roomWidthPixels) {
        return TITLE_SCALE * metrics.textWidthPixels(text.get()) <= roomWidthPixels ? TITLE_SCALE : 1;
    }

    private static int getLinesHeightPixels(int lineCount) {
        return Math.max(0, lineCount * (LINE_HEIGHT_PIXELS + LINE_GAP_PIXELS) - LINE_GAP_PIXELS);
    }

    private int getLeft(int textWidthPixels) {
        int sparePixels = getWidthPixels() - textWidthPixels;
        return switch (align) {
            case LEFT -> getX();
            case CENTER -> getX() + sparePixels / 2;
            case RIGHT -> getX() + sparePixels;
        };
    }

    private int getColor(FillStyle palette) {
        return switch (role.get()) {
            case NORMAL -> palette.ink();
            case MUTED -> palette.mutedInk();
            case ERROR -> palette.errorInk();
        };
    }
}
