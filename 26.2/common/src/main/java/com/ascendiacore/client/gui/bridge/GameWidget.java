package com.ascendiacore.client.gui.bridge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class GameWidget extends AbstractWidget {
    protected GameWidget(int x, int y, int widthPixels, int heightPixels, Component message) {
        super(x, y, widthPixels, heightPixels, message);
    }

    @Override
    protected final void extractWidgetRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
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

    protected abstract void drawWidget(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick);

    protected abstract boolean isShowingTooltip();

    protected abstract void beforeShowTooltip(int mouseX, int mouseY);

    protected static void clearScreenFocus() {
        Screen screen = Minecraft.getInstance().gui.screen();
        if (screen != null) {
            screen.clearFocus();
        }
    }
}
