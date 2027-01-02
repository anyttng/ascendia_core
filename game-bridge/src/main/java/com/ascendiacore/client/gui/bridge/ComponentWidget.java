package com.ascendiacore.client.gui.bridge;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.component.ComponentHost;
import com.ascendiacore.gui.base.component.GuiComponent;
import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.base.geometry.Rect;
import com.ascendiacore.gui.base.input.KeyInput;
import com.ascendiacore.gui.base.input.PointerInput;
import com.ascendiacore.gui.base.input.TextInput;
import com.ascendiacore.gui.base.input.WheelInput;

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;

public final class ComponentWidget extends GameWidget implements ComponentHost {
    private final GuiComponent component;
    private final ComponentTooltip tooltip;

    public ComponentWidget(GuiComponent component) {
        super(component.getX(), component.getY(), component.getWidthPixels(), component.getHeightPixels(), component.getNarration());
        this.component = component;
        this.tooltip = new ComponentTooltip(this, component);
        component.attach(this);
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
    public ScreenRectangle getRectangle() {
        ScreenRectangle whole = super.getRectangle();
        Rect window = component.getNavigationWindow();
        if (window == null) {
            return whole;
        }
        ScreenRectangle shown = whole.intersection(
                new ScreenRectangle(window.x(), window.y(), window.widthPixels(), window.heightPixels()));
        return shown == null ? whole : shown;
    }

    @Override
    protected boolean isNarrated() {
        return isActive();
    }

    @Override
    public void clickSound() {
        playClickSound();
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
    protected boolean tryPressPointer(PointerInput input) {
        placeComponent();
        return component.tryPressPointer(input);
    }

    @Override
    protected boolean tryDragPointer(PointerInput input) {
        placeComponent();
        return component.tryDragPointer(input);
    }

    @Override
    protected boolean tryReleasePointer(PointerInput input) {
        placeComponent();
        boolean isTaken = component.tryReleasePointer(input);
        if (!component.isTakingFocusOnPress()) {
            clearScreenFocus();
        }
        return isTaken;
    }

    @Override
    protected boolean tryScrollWheel(WheelInput input) {
        placeComponent();
        return component.tryScrollWheel(input);
    }

    @Override
    protected boolean tryPressKey(KeyInput input) {
        return component.tryPressKey(input);
    }

    @Override
    protected boolean tryTypeText(TextInput input) {
        return component.tryTypeText(input);
    }

    @Override
    protected boolean isKeepingFocusAfterPress() {
        return component.isTakingFocusOnPress() || component.isFollowingDrag();
    }

    @Override
    protected void drawComponent(Canvas canvas, int pointerX, int pointerY) {
        placeComponent();
        component.draw(canvas, pointerX, pointerY);
    }

    @Override
    protected boolean isShowingTooltip() {
        return component.isVisible() && !component.isCovered();
    }

    @Override
    protected void beforeShowTooltip(int mouseX, int mouseY) {
        tooltip.follow(mouseX, mouseY);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, component.getNarration());
    }

    void followComponent() {
        setRectangle(component.getWidthPixels(), component.getHeightPixels(), component.getX(), component.getY());
    }

    private void placeComponent() {
        component.setPosition(getX(), getY());
        component.setSize(getWidth(), getHeight());
    }
}
