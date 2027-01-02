package com.ascendiacore.gui.base.component;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.input.KeyInput;

public final class FrontLayer {
    private @Nullable GuiComponent shown;

    public boolean isOpen() {
        return shown != null && shown.isVisible();
    }

    public boolean tryPressKey(KeyInput input) {
        if (shown == null || !isOpen()) {
            return false;
        }
        shown.tryPressKey(input);
        return true;
    }

    void show(GuiComponent component) {
        shown = component;
    }

    void clear() {
        shown = null;
    }

    boolean isShowing(GuiComponent component) {
        return component.equals(shown);
    }

    boolean isCovering(GuiComponent component) {
        return isOpen() && !isShowing(component);
    }
}
