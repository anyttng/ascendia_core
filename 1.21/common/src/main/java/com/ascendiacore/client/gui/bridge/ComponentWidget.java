package com.ascendiacore.client.gui.bridge;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.component.ComponentHost;
import com.ascendiacore.gui.base.component.GuiComponent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ComponentWidget extends AbstractWidget implements ComponentHost {
    static final int OUTSIDE = Integer.MIN_VALUE;

    private final GuiComponent component;
    private final ComponentTooltip tooltip;
    private @Nullable Tooltip shownTooltip;

    public ComponentWidget(GuiComponent component) {
        super(component.getX(), component.getY(), component.getWidthPixels(), component.getHeightPixels(), component.getNarration());
        this.component = component;
        this.tooltip = new ComponentTooltip(this, component);
        component.attach(this);
    }

    @Override
    public void setTooltip(@Nullable Tooltip tooltip) {
        this.shownTooltip = tooltip;
        super.setTooltip(tooltip);
    }

    public boolean shouldTakeFocusAfterInteraction() {
        return component.isTakingFocusOnPress() || component.isFollowingDrag();
    }

    @Override
    public boolean isActive() {
        return component.isInteractive() && component.isVisible() && component.isEnabled();
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return component.isTakingPointerAt(mouseX, mouseY);
    }

    @Override
    public boolean isHovered() {
        return component.isHovered();
    }

    @Override
    public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent navigationEvent) {
        return component.isTabStop() ? super.nextFocusPath(navigationEvent) : null;
    }

    @Override
    public NarratableEntry.NarrationPriority narrationPriority() {
        return isActive() ? super.narrationPriority() : NarratableEntry.NarrationPriority.NONE;
    }

    @Override
    public void clickSound() {
        playDownSound(Minecraft.getInstance().getSoundManager());
    }

    @Override
    public Component getMessage() {
        return component.getNarration();
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        component.setFocused(focused);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        placeComponent();
        return component.tryPressPointer(GameInput.toPointerInput(mouseX, mouseY, button, GameInput.heldModifiers()));
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        placeComponent();
        return component.tryDragPointer(GameInput.toPointerInput(mouseX, mouseY, button, GameInput.heldModifiers()));
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        placeComponent();
        boolean isTaken = component.tryReleasePointer(GameInput.toPointerInput(mouseX, mouseY, button, GameInput.heldModifiers()));
        if (!component.isTakingFocusOnPress()) {
            dropScreenFocus();
        }
        return isTaken;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        placeComponent();
        return component.tryScrollWheel(GameInput.toWheelInput(x, y, scrollY));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return component.tryPressKey(GameInput.toKeyInput(keyCode, modifiers));
    }

    @Override
    public boolean charTyped(char character, int modifiers) {
        return component.tryTypeText(GameInput.toTextInput(character));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        placeComponent();
        boolean isPointerShown = graphics.containsPointInScissor(mouseX, mouseY);
        component.draw(new GameCanvas(graphics, Minecraft.getInstance().font),
                isPointerShown ? mouseX : OUTSIDE, isPointerShown ? mouseY : OUTSIDE);
        if (component.isVisible() && (isHovered() || isFocused())) {
            tooltip.follow(mouseX, mouseY);
        }
        super.setTooltip(component.isVisible() ? shownTooltip : null);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, component.getNarration());
    }

    void followComponent() {
        setRectangle(component.getWidthPixels(), component.getHeightPixels(), component.getX(), component.getY());
    }

    private static void dropScreenFocus() {
        Screen screen = Minecraft.getInstance().screen;
        if (screen != null) {
            screen.clearFocus();
        }
    }

    private void placeComponent() {
        component.setPosition(getX(), getY());
        component.setSize(getWidth(), getHeight());
    }
}
