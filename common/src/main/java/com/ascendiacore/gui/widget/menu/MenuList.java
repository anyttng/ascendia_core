package com.ascendiacore.gui.widget.menu;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.component.GuiComponent;
import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.base.draw.TextMetrics;
import com.ascendiacore.gui.base.geometry.Rect;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.base.input.KeyInput;
import com.ascendiacore.gui.base.input.PointerInput;
import com.ascendiacore.gui.theme.Theme;
import com.ascendiacore.gui.widget.menu.model.MenuChoice;
import com.ascendiacore.gui.widget.panel.model.FillStyle;

import net.minecraft.network.chat.Component;

final class MenuList extends GuiComponent {
    static final int ROW_HEIGHT_PIXELS = 12;
    static final int BORDER_PIXELS = 3;

    private static final String CHECK = "ascendia_core:menu/check";
    private static final int CHECK_WIDTH_PIXELS = 7;
    private static final int CHECK_HEIGHT_PIXELS = 6;
    private static final int CHECK_LEFT_PIXELS = 6;
    private static final int CHECK_TOP_PIXELS = 3;
    private static final int TEXT_LEFT_PIXELS = 17;
    private static final int TEXT_TOP_PIXELS = 2;
    private static final int TEXT_RIGHT_PIXELS = 7;
    private static final int ROW_INSET_PIXELS = 2;
    private static final int NONE = -1;

    private final Theme theme;
    private final List<MenuChoice> choices;
    private int highlighted;
    private int lastPointerX;
    private int lastPointerY;

    MenuList(Theme theme, List<MenuChoice> choices) {
        this.theme = theme;
        this.choices = choices;
        setVisible(this::isInFront);
    }

    void open() {
        highlighted = Math.max(0, choices.stream().map(MenuChoice::isChosen).toList().indexOf(true));
        lastPointerX = getPointerX();
        lastPointerY = getPointerY();
        showInFront();
    }

    @Override
    public Component getNarration() {
        return choices.get(highlighted).name();
    }

    @Override
    public boolean isTabStop() {
        return false;
    }

    @Override
    public boolean isDrawnInFront() {
        return true;
    }

    @Override
    public boolean isTakingPointerAt(double pointX, double pointY) {
        return isInFront() && isVisible();
    }

    @Override
    public @Nullable Rect getWindow() {
        return null;
    }

    @Override
    public Size naturalSize(TextMetrics metrics) {
        int textPixels = choices.stream().mapToInt(choice -> metrics.textWidthPixels(choice.name())).max().orElse(0);
        return new Size(TEXT_LEFT_PIXELS + textPixels + TEXT_RIGHT_PIXELS, choices.size() * ROW_HEIGHT_PIXELS + 2 * BORDER_PIXELS);
    }

    @Override
    protected void drawContent(Canvas canvas) {
        followPointer();
        canvas.raise();
        canvas.sprite(theme.button().normal(), getX(), getY(), getWidthPixels(), getHeightPixels());
        for (int index = 0; index < choices.size(); index++) {
            drawChoice(canvas, choices.get(index), index == highlighted, getY() + BORDER_PIXELS + index * ROW_HEIGHT_PIXELS);
        }
        canvas.lower();
    }

    @Override
    protected void onPress(PointerInput input) {
        int pressed = findChoice(input.x(), input.y());
        if (pressed == NONE) {
            hideFromFront();
        } else {
            choose(pressed);
        }
    }

    @Override
    protected boolean tryHandleKey(KeyInput input) {
        if (input.isSelection()) {
            choose(highlighted);
            return true;
        }
        switch (input.key()) {
            case UP -> highlighted = Math.floorMod(highlighted - 1, choices.size());
            case DOWN -> highlighted = Math.floorMod(highlighted + 1, choices.size());
            case ESCAPE -> hideFromFront();
            default -> {
                return false;
            }
        }
        return true;
    }

    private void drawChoice(Canvas canvas, MenuChoice choice, boolean isHighlighted, int top) {
        FillStyle text = isHighlighted ? theme.list().framedSelectedText() : theme.list().framedText();
        if (isHighlighted) {
            canvas.sprite(theme.list().rowSelected(), getX() + ROW_INSET_PIXELS, top, getWidthPixels() - 2 * ROW_INSET_PIXELS, ROW_HEIGHT_PIXELS);
        }
        if (choice.isChosen()) {
            canvas.sprite(CHECK, getX() + CHECK_LEFT_PIXELS, top + CHECK_TOP_PIXELS, CHECK_WIDTH_PIXELS, CHECK_HEIGHT_PIXELS, text.ink());
        }
        canvas.text(choice.name(), getX() + TEXT_LEFT_PIXELS, top + TEXT_TOP_PIXELS, text.ink(), text.hasInkShadow());
    }

    private void followPointer() {
        if (getPointerX() == lastPointerX && getPointerY() == lastPointerY) {
            return;
        }
        lastPointerX = getPointerX();
        lastPointerY = getPointerY();
        int pointed = findChoice(lastPointerX, lastPointerY);
        if (pointed != NONE) {
            highlighted = pointed;
        }
    }

    private int findChoice(double pointX, double pointY) {
        if (!isContaining(pointX, pointY)) {
            return NONE;
        }
        int index = Math.floorDiv((int) pointY - getY() - BORDER_PIXELS, ROW_HEIGHT_PIXELS);
        return index >= 0 && index < choices.size() ? index : NONE;
    }

    private void choose(int index) {
        playClick();
        hideFromFront();
        choices.get(index).choose().run();
    }
}
