package com.ascendiacore.client.gui.bridge;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class GameWidget extends AbstractWidget {
    private @Nullable Tooltip shownTooltip;

    protected GameWidget(int x, int y, int widthPixels, int heightPixels, Component message) {
        super(x, y, widthPixels, heightPixels, message);
    }

    @Override
    public void setTooltip(@Nullable Tooltip tooltip) {
        this.shownTooltip = tooltip;
        super.setTooltip(tooltip);
    }

    @Override
    protected final void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        drawWidget(graphics, mouseX, mouseY, partialTick);
        boolean isShowing = isShowingTooltip();
        if (isShowing && (isHovered() || isFocused())) {
            beforeShowTooltip(mouseX, mouseY);
        }
        super.setTooltip(isShowing ? shownTooltip : null);
    }

    protected abstract void drawWidget(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick);

    protected abstract boolean isShowingTooltip();

    protected abstract void beforeShowTooltip(int mouseX, int mouseY);

    protected static void clearScreenFocus() {
        Screen screen = Minecraft.getInstance().screen;
        if (screen != null) {
            screen.clearFocus();
        }
    }
}
