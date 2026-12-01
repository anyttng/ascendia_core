package com.ascendiacore.client.gui.bridge;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.base.geometry.Rect;

import net.minecraft.client.Minecraft;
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
        boolean isPointerShown = graphics.containsPointInScissor(mouseX, mouseY);
        if (tryDrawField(new GameCanvas(graphics, Minecraft.getInstance().font),
                isPointerShown ? mouseX : GameWidget.OUTSIDE, isPointerShown ? mouseY : GameWidget.OUTSIDE)) {
            drawTextInWindow(graphics, mouseX, mouseY, partialTick);
        }
        boolean isShowing = isShowingTooltip();
        if (isShowing && (isHovered() || isFocused())) {
            beforeShowTooltip(mouseX, mouseY);
        }
        super.setTooltip(isShowing ? shownTooltip : null);
    }

    protected abstract boolean tryDrawField(Canvas canvas, int pointerX, int pointerY);

    protected abstract @Nullable Rect getTextWindow();

    protected abstract boolean isShowingTooltip();

    protected abstract void beforeShowTooltip(int mouseX, int mouseY);

    protected final void showTextShadow(boolean isShown) {
        setTextShadow(isShown);
    }

    private void drawTextInWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Rect window = getTextWindow();
        if (window == null) {
            super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
            return;
        }
        graphics.enableScissor(window.x(), window.y(), window.getRight(), window.getBottom());
        super.extractWidgetRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.disableScissor();
    }
}
