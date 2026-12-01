package com.ascendiacore.client.gui.bridge;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

public abstract class GameEditBox extends EditBox {
    private @Nullable Tooltip shownTooltip;

    protected GameEditBox(Font font, int x, int y, int widthPixels, int heightPixels, Component message) {
        super(font, x, y, widthPixels, heightPixels, message);
    }

    @Override
    public void setTooltip(@Nullable Tooltip tooltip) {
        this.shownTooltip = tooltip;
        super.setTooltip(tooltip);
    }

    @Override
    public final void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        drawWidget(graphics, mouseX, mouseY, partialTick);
        boolean isShowing = isShowingTooltip();
        if (isShowing && (isHovered() || isFocused())) {
            beforeShowTooltip(mouseX, mouseY);
        }
        super.setTooltip(isShowing ? shownTooltip : null);
    }

    protected final void drawEditBox(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
    }

    protected abstract void drawWidget(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick);

    protected abstract boolean isShowingTooltip();

    protected abstract void beforeShowTooltip(int mouseX, int mouseY);
}
