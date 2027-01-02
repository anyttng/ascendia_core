package com.ascendiacore.gui.widget.menu;

import java.util.List;

import com.ascendiacore.gui.base.draw.Icon;
import com.ascendiacore.gui.base.draw.TextMetrics;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.base.property.Property;
import com.ascendiacore.gui.layout.Container;
import com.ascendiacore.gui.layout.model.Axis;
import com.ascendiacore.gui.theme.Theme;
import com.ascendiacore.gui.widget.button.Button;
import com.ascendiacore.gui.widget.button.model.ButtonStyle;
import com.ascendiacore.gui.widget.menu.model.MenuChoice;

import net.minecraft.network.chat.Component;

public final class MenuButton extends Container {
    private static final int OVERLAP_PIXELS = 1;

    private final Button button;
    private final MenuList menu;

    public MenuButton(Theme theme, String sprite, Size spriteSize, Property<Component> name, List<MenuChoice> choices) {
        super(Axis.VERTICAL);
        ButtonStyle style = theme.button();
        menu = new MenuList(theme, choices);
        button = Button.icon(style, (canvas, x, y) -> canvas.sprite(sprite, x + (Icon.SIZE_PIXELS - spriteSize.widthPixels()) / 2,
                y + (Icon.SIZE_PIXELS - spriteSize.heightPixels()) / 2, spriteSize.widthPixels(), spriteSize.heightPixels(),
                menu.isVisible() ? style.selectedLabelColor() : style.labelColor()), Component.empty(), menu::open);
        button.setLabel(name);
        button.setSelected(menu::isVisible);
        button.setTooltip(theme.tooltip(), name);
        add(button);
        add(menu);
    }

    @Override
    public Size naturalSize(TextMetrics metrics) {
        return button.naturalSize(metrics);
    }

    @Override
    public Size naturalSizeIn(TextMetrics metrics, int roomWidthPixels) {
        return naturalSize(metrics);
    }

    @Override
    public void layout(TextMetrics metrics) {
        button.setPosition(getX(), getY());
        button.setSize(getWidthPixels(), getHeightPixels());
        Size size = menu.naturalSize(metrics);
        menu.setPosition(getX() + getWidthPixels() - size.widthPixels(), getY() + getHeightPixels() - OVERLAP_PIXELS);
        menu.setSize(size.widthPixels(), size.heightPixels());
    }
}
