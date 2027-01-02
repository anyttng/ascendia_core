package com.ascendiacore.gui.widget.menu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.ascendiacore.gui.base.component.FrontLayer;
import com.ascendiacore.gui.base.component.GuiComponent;
import com.ascendiacore.gui.base.draw.RecordingCanvas;
import com.ascendiacore.gui.base.draw.TextMetrics;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.base.input.KeyInput;
import com.ascendiacore.gui.base.input.PointerInput;
import com.ascendiacore.gui.base.input.model.Key;
import com.ascendiacore.gui.base.input.model.Modifiers;
import com.ascendiacore.gui.base.input.model.PointerButton;
import com.ascendiacore.gui.layout.Column;
import com.ascendiacore.gui.theme.TestThemes;
import com.ascendiacore.gui.theme.Theme;
import com.ascendiacore.gui.widget.button.Button;
import com.ascendiacore.gui.widget.menu.model.MenuChoice;

import net.minecraft.network.chat.Component;

class MenuButtonTest {
    private static final Theme THEME = TestThemes.BOOK;
    private static final TextMetrics SIX_A_LETTER = text -> 6 * text.getString().length();
    private static final int WIDTH_PIXELS = 200;
    private static final int BUTTON_PIXELS = 20;

    private final List<String> chosen = new ArrayList<>();
    private final FrontLayer front = new FrontLayer();
    private GuiComponent button;
    private GuiComponent menu;
    private Button under;
    private String order = "low";
    private int underPresses;

    @BeforeEach
    void build() {
        MenuButton menuButton = new MenuButton(THEME, "test:sort", new Size(5, 7), () -> Component.literal(order), List.of(choice("high"), choice("low")));
        under = Button.text(THEME.button(), Component.literal("under"), () -> underPresses++);
        Column root = new Column();
        root.useFrontLayer(front);
        root.add(menuButton);
        root.add(under);
        root.setSize(WIDTH_PIXELS, 2 * BUTTON_PIXELS);
        root.layout(SIX_A_LETTER);
        button = menuButton.getMountedComponents().get(0);
        menu = menuButton.getMountedComponents().get(1);
    }

    @Test
    void theMenuHangsUnderTheRightEndOfItsButtonAndTakesNoRoom() {
        assertEquals(button.getX() + button.getWidthPixels(), menu.getX() + menu.getWidthPixels());
        assertEquals(button.getY() + BUTTON_PIXELS - 1, menu.getY());
        assertEquals(BUTTON_PIXELS, under.getY());
        assertFalse(menu.isVisible());
    }

    @Test
    void aClickOnAChoiceChoosesItAndClosesTheMenu() {
        press(button, button.getX(), button.getY());
        assertTrue(front.isOpen());
        press(menu, menu.getX() + 5, menu.getY() + MenuList.BORDER_PIXELS);
        assertEquals(List.of("high"), chosen);
        assertFalse(front.isOpen());
    }

    @Test
    void aClickOutsideOnlyClosesTheMenu() {
        press(button, button.getX(), button.getY());
        assertFalse(press(under, under.getX(), under.getY()));
        assertTrue(press(menu, under.getX(), under.getY()));
        assertFalse(front.isOpen());
        assertEquals(0, underPresses);
        assertTrue(chosen.isEmpty());
        assertTrue(press(under, under.getX(), under.getY()));
        assertEquals(1, underPresses);
    }

    @Test
    void aPartUnderTheOpenMenuIsNotHighlighted() {
        under.draw(new RecordingCanvas(), under.getX(), under.getY());
        assertTrue(under.isHovered());
        press(button, button.getX(), button.getY());
        under.draw(new RecordingCanvas(), under.getX(), under.getY());
        assertFalse(under.isHovered());
    }

    @Test
    void theArrowsStartAtTheChosenOneAndGoRound() {
        press(button, button.getX(), button.getY());
        assertEquals("low", menu.getNarration().getString());
        assertTrue(key(Key.DOWN));
        assertEquals("high", menu.getNarration().getString());
        assertTrue(key(Key.ENTER));
        assertEquals(List.of("high"), chosen);
        assertFalse(front.isOpen());
    }

    @Test
    void anOpenMenuTakesEveryKeyAndEscapeClosesIt() {
        assertFalse(key(Key.ESCAPE));
        press(button, button.getX(), button.getY());
        assertTrue(key(Key.OTHER));
        assertTrue(front.isOpen());
        assertTrue(key(Key.ESCAPE));
        assertFalse(front.isOpen());
        assertTrue(chosen.isEmpty());
    }

    private MenuChoice choice(String name) {
        return new MenuChoice(Component.literal(name), () -> order.equals(name), () -> {
            order = name;
            chosen.add(name);
        });
    }

    private boolean key(Key key) {
        return front.tryPressKey(new KeyInput(key, Modifiers.NONE));
    }

    private static boolean press(GuiComponent component, int x, int y) {
        return component.tryPressPointer(new PointerInput(x, y, PointerButton.LEFT, Modifiers.NONE));
    }
}
