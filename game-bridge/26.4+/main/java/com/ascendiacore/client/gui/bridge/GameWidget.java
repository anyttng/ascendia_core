package com.ascendiacore.client.gui.bridge;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.base.input.KeyInput;
import com.ascendiacore.gui.base.input.PointerInput;
import com.ascendiacore.gui.base.input.TextInput;
import com.ascendiacore.gui.base.input.WheelInput;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationTrigger;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public abstract class GameWidget extends AbstractWidget {
    static final int OUTSIDE = Integer.MIN_VALUE;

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
    protected final void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        boolean isPointerShown = graphics.containsPointInScissor(mouseX, mouseY);
        drawComponent(new GameCanvas(graphics, Minecraft.getInstance().font),
                isPointerShown ? mouseX : OUTSIDE, isPointerShown ? mouseY : OUTSIDE);
        boolean isShowing = isShowingTooltip();
        if (isShowing && (isHovered() || isFocused())) {
            beforeShowTooltip(mouseX, mouseY);
        }
        super.setTooltip(isShowing ? shownTooltip : null);
    }

    @Override
    public final NarratableEntry.NarrationPriority narrationPriority(NarrationTrigger trigger) {
        return isNarrated() ? super.narrationPriority(trigger) : NarratableEntry.NarrationPriority.NONE;
    }

    @Override
    public final boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean isTaken = tryPressPointer(GameInput.toPointerInput(event));
        if (isTaken && !isKeepingFocusAfterPress()) {
            clearScreenFocus();
        }
        return isTaken;
    }

    @Override
    public final boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return tryDragPointer(GameInput.toPointerInput(event));
    }

    @Override
    public final boolean mouseReleased(MouseButtonEvent event) {
        return tryReleasePointer(GameInput.toPointerInput(event));
    }

    @Override
    public final boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return tryScrollWheel(GameInput.toWheelInput(x, y, scrollY));
    }

    @Override
    public final boolean shouldTakeFocusAfterInteraction() {
        return isKeepingFocusAfterPress();
    }

    @Override
    public final boolean keyPressed(KeyEvent event) {
        return tryPressKey(GameInput.toKeyInput(event));
    }

    @Override
    public final boolean charTyped(CharacterEvent event) {
        return tryTypeText(GameInput.toTextInput(event));
    }

    protected abstract void drawComponent(Canvas canvas, int pointerX, int pointerY);

    protected boolean tryPressPointer(PointerInput input) {
        return false;
    }

    protected boolean tryDragPointer(PointerInput input) {
        return false;
    }

    protected boolean tryReleasePointer(PointerInput input) {
        return false;
    }

    protected boolean tryScrollWheel(WheelInput input) {
        return false;
    }

    protected boolean tryPressKey(KeyInput input) {
        return false;
    }

    protected boolean tryTypeText(TextInput input) {
        return false;
    }

    protected boolean isKeepingFocusAfterPress() {
        return true;
    }

    protected boolean isShowingTooltip() {
        return false;
    }

    protected boolean isNarrated() {
        return true;
    }

    protected void beforeShowTooltip(int mouseX, int mouseY) {
    }

    protected static void playClickSound() {
        playButtonClickSound(Minecraft.getInstance().getSoundManager());
    }

    protected static void clearScreenFocus() {
        GameScreen.clearCurrentScreenFocus();
    }
}
