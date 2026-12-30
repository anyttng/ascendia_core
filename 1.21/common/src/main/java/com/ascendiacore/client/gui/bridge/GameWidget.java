package com.ascendiacore.client.gui.bridge;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.base.input.KeyInput;
import com.ascendiacore.gui.base.input.PointerInput;
import com.ascendiacore.gui.base.input.TextInput;
import com.ascendiacore.gui.base.input.WheelInput;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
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
    protected final void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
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
    public final NarratableEntry.NarrationPriority narrationPriority() {
        return isNarrated() ? super.narrationPriority() : NarratableEntry.NarrationPriority.NONE;
    }

    @Override
    public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent navigationEvent) {
        return isActive() ? super.nextFocusPath(navigationEvent) : null;
    }

    @Override
    public final boolean mouseClicked(double mouseX, double mouseY, int button) {
        return tryPressPointer(GameInput.toPointerInput(mouseX, mouseY, button, GameInput.heldModifiers()));
    }

    @Override
    public final boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return tryDragPointer(GameInput.toPointerInput(mouseX, mouseY, button, GameInput.heldModifiers()));
    }

    @Override
    public final boolean mouseReleased(double mouseX, double mouseY, int button) {
        return tryReleasePointer(GameInput.toPointerInput(mouseX, mouseY, button, GameInput.heldModifiers()));
    }

    @Override
    public final boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return tryScrollWheel(GameInput.toWheelInput(x, y, scrollY));
    }

    @Override
    public final boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return tryPressKey(GameInput.toKeyInput(keyCode, modifiers));
    }

    @Override
    public final boolean charTyped(char character, int modifiers) {
        return tryTypeText(GameInput.toTextInput(character));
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

    protected final void playClickSound() {
        playDownSound(Minecraft.getInstance().getSoundManager());
    }

    protected static void clearScreenFocus() {
        GameScreen.clearCurrentScreenFocus();
    }
}
