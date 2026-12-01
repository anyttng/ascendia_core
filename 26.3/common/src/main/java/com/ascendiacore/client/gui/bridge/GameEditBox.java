package com.ascendiacore.client.gui.bridge;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public abstract class GameEditBox extends EditBox {
    protected GameEditBox(Font font, int x, int y, int widthPixels, int heightPixels, Component message) {
        super(font, x, y, widthPixels, heightPixels, message);
    }

    @Override
    public final void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        drawWidget(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (!isShowingTooltip()) {
            return;
        }
        if (isHovered() || isFocused()) {
            beforeShowTooltip(mouseX, mouseY);
        }
        super.extractTooltipForNextRenderPass(graphics, mouseX, mouseY);
    }

    protected final void drawEditBox(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
    }

    protected abstract void drawWidget(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick);

    protected abstract boolean isShowingTooltip();

    protected abstract void beforeShowTooltip(int mouseX, int mouseY);
}
