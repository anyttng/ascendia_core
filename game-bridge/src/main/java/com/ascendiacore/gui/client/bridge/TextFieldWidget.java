package com.ascendiacore.gui.client.bridge;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.base.geometry.Rect;
import com.ascendiacore.gui.widget.textfield.TextField;
import com.ascendiacore.gui.widget.textfield.model.TextFieldStyle;

import net.minecraft.client.Minecraft;

public final class TextFieldWidget extends GameEditBox {
    private final TextField field;
    private final ComponentTooltip tooltip;
    private int maxCharacterCount;
    private boolean isEditable = true;
    private boolean isFollowingField;

    public TextFieldWidget(TextField field) {
        super(Minecraft.getInstance().font, field.getTextLeft(), field.getTextTop(), field.getTextRoomPixels(),
                field.getTextHeightPixels(), field.getNarration());
        this.field = field;
        this.tooltip = new ComponentTooltip(this, field);
        TextFieldStyle style = field.getStyle();
        setBordered(false);
        setTextColor(style.textColor());
        setTextColorUneditable(style.disabledTextColor());
        showTextShadow(style.hasTextShadow());
        followField();
        setResponder(this::reportPlayerEdit);
    }

    @Override
    public boolean isActive() {
        return field.isInteractive() && field.isVisible() && field.isEnabled();
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return field.isTakingPointerAt(mouseX, mouseY);
    }

    @Override
    public boolean isHovered() {
        return field.isHovered();
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        field.setFocused(isFocused());
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return field.tryScrollWheel(GameInput.toWheelInput(x, y, scrollY));
    }

    @Override
    public void insertText(String input) {
        String kept = field.filterAccepted(input);
        if (!kept.isEmpty() || input.isEmpty()) {
            super.insertText(kept);
        }
    }

    @Override
    protected boolean tryDrawField(Canvas canvas, int pointerX, int pointerY) {
        followField();
        if (!field.isVisible()) {
            return false;
        }
        field.draw(canvas, pointerX, pointerY);
        return true;
    }

    @Override
    protected @Nullable Rect getTextWindow() {
        return field.getWindow();
    }

    @Override
    protected boolean isShowingTooltip() {
        return field.isVisible() && !field.isCovered();
    }

    @Override
    protected void beforeShowTooltip(int mouseX, int mouseY) {
        tooltip.follow(mouseX, mouseY);
    }

    void followComponent() {
        follow(this::fitToField);
    }

    private void followField() {
        follow(() -> {
            fitToField();
            takeFieldState();
        });
    }

    private void follow(Runnable change) {
        isFollowingField = true;
        try {
            change.run();
        } finally {
            isFollowingField = false;
        }
    }

    private void reportPlayerEdit(String value) {
        if (!isFollowingField) {
            field.edited(value);
        }
    }

    private void fitToField() {
        int widthBeforePixels = getWidth();
        setRectangle(field.getTextRoomPixels(), field.getTextHeightPixels(), field.getTextLeft(), field.getTextTop());
        if (getWidth() != widthBeforePixels) {
            scrollToCursor();
        }
    }

    private void scrollToCursor() {
        moveCursorTo(getCursorPosition(), true);
    }

    private void takeFieldState() {
        if (maxCharacterCount != field.getMaxCharacterCount()) {
            maxCharacterCount = field.getMaxCharacterCount();
            setMaxLength(maxCharacterCount);
        }
        String shown = field.getShownValue();
        if (!getValue().equals(shown)) {
            setValue(shown);
        }
        boolean isEnabled = field.isEnabled();
        if (isEditable != isEnabled) {
            isEditable = isEnabled;
            setEditable(isEnabled);
        }
    }
}
