package com.ascendiacore.gui.widget.choice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.ascendiacore.gui.base.component.GuiComponent;
import com.ascendiacore.gui.base.draw.RecordingCanvas;
import com.ascendiacore.gui.base.draw.TextMetrics;
import com.ascendiacore.gui.base.geometry.Rect;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.base.input.KeyInput;
import com.ascendiacore.gui.base.input.PointerInput;
import com.ascendiacore.gui.base.input.model.Key;
import com.ascendiacore.gui.base.input.model.Modifiers;
import com.ascendiacore.gui.base.input.model.PointerButton;
import com.ascendiacore.gui.layout.model.Axis;
import com.ascendiacore.gui.theme.TestThemes;

import net.minecraft.network.chat.Component;

class ChoiceBoxTest {
    private static final TextMetrics NO_TEXT = text -> 0;
    private static final int LEFT = 10;
    private static final int TOP = 20;
    private static final int WIDTH_PIXELS = 110;
    private static final int HEIGHT_PIXELS = 58;
    private static final int ENTRY_HEIGHT_PIXELS = 28;
    private static final int LINE_GAP_PIXELS = 2;
    private static final int COLUMN_GAP_PIXELS = 4;
    private static final int LINE_STEP_PIXELS = ENTRY_HEIGHT_PIXELS + LINE_GAP_PIXELS;

    private final List<Integer> reported = new ArrayList<>();
    private final List<Entry> entries = new ArrayList<>();

    @Test
    void theFirstEntryIsChosenAndAnArrowChoosesTheNextAtOnce() {
        ChoiceBox box = box(1, 5);
        assertEquals(0, box.getChosenIndex());
        assertTrue(press(box, Key.DOWN));
        assertEquals(List.of(1), reported);
        assertTrue(entries.get(1).isChosen());
        assertFalse(entries.get(0).isChosen());
    }

    @Test
    void theArrowsGoOnFromTheEntryThatWasClicked() {
        ChoiceBox box = box(1, 5);
        GuiComponent grid = grid(box);
        assertTrue(grid.isTakingFocusOnPress());
        assertTrue(grid.tryPressPointer(new PointerInput(LEFT + 5, TOP + LINE_STEP_PIXELS + 5, PointerButton.LEFT, Modifiers.NONE)));
        press(box, Key.DOWN);
        assertEquals(List.of(1, 2), reported);
    }

    @Test
    void theListScrollsToTheChosenEntry() {
        ChoiceBox box = box(1, 5);
        press(box, Key.DOWN);
        press(box, Key.DOWN);
        settle(box);
        Entry chosen = entries.get(2);
        assertTrue(chosen.getY() >= TOP && chosen.getY() + ENTRY_HEIGHT_PIXELS <= TOP + HEIGHT_PIXELS);
        box.setChosenIndex(0);
        settle(box);
        assertEquals(TOP, entries.get(0).getY());
    }

    @Test
    void gainingTheFocusShowsTheChosenEntryAndNotTheTopOfTheList() {
        ChoiceBox box = box(1, 5);
        box.setChosenIndex(4);
        settle(box);
        int shownY = entries.get(4).getY();
        grid(box).setFocused(true);
        settle(box);
        assertEquals(shownY, entries.get(4).getY());
    }

    @Test
    void upOnTheFirstLineIsLeftToTheScreenAndDownOnTheLastIsNot() {
        ChoiceBox box = box(1, 2);
        assertFalse(press(box, Key.UP));
        press(box, Key.DOWN);
        assertTrue(press(box, Key.DOWN));
        assertEquals(1, box.getChosenIndex());
    }

    @Test
    void hiddenEntriesTakeNoRoomAndArePassedOver() {
        ChoiceBox box = box(1, 4);
        entries.get(1).setVisible(false);
        settle(box);
        assertEquals(TOP + LINE_STEP_PIXELS, entries.get(2).getY());
        press(box, Key.DOWN);
        assertEquals(2, box.getChosenIndex());
    }

    @Test
    void anArrowTakesTheFirstShownEntryWhenTheChosenOneIsHidden() {
        ChoiceBox box = box(1, 4);
        entries.get(0).setVisible(false);
        entries.get(1).setVisible(false);
        press(box, Key.DOWN);
        assertEquals(2, box.getChosenIndex());
    }

    @Test
    void withEveryEntryHiddenNoKeyIsTakenAndTabPassesTheList() {
        ChoiceBox box = box(1, 2);
        entries.forEach(entry -> entry.setVisible(false));
        assertFalse(press(box, Key.DOWN));
        assertFalse(grid(box).isTabStop());
        assertEquals(Optional.empty(), box.findTabStop());
    }

    @Test
    void theTabStopOfTheBoxIsItsListAndNotTheScrollAreaOrAnEntry() {
        ChoiceBox box = box(1, 5);
        assertEquals(Optional.of(grid(box)), box.findTabStop());
    }

    @Test
    void twoColumnsShareTheWidthAndTheArrowsMoveOverBothAxes() {
        ChoiceBox box = box(2, 4);
        Entry second = entries.get(1);
        assertEquals((WIDTH_PIXELS - COLUMN_GAP_PIXELS) / 2, second.getWidthPixels());
        assertEquals(LEFT + (WIDTH_PIXELS + COLUMN_GAP_PIXELS) / 2, second.getX());
        assertEquals(TOP, second.getY());
        press(box, Key.RIGHT);
        press(box, Key.DOWN);
        press(box, Key.LEFT);
        assertEquals(List.of(1, 3, 2), reported);
        assertFalse(press(box, Key.LEFT));
        assertEquals(2, box.getChosenIndex());
    }

    @Test
    void downOverAShortLastLineTakesItsLastEntry() {
        ChoiceBox box = box(2, 3);
        press(box, Key.RIGHT);
        press(box, Key.DOWN);
        assertEquals(2, box.getChosenIndex());
        assertFalse(press(box, Key.RIGHT));
    }

    @Test
    void theKeysOfTheScreenSeeTheVisiblePartOfTheListAlone() {
        ChoiceBox box = box(1, 5);
        box.setChosenIndex(4);
        settle(box);
        Rect window = grid(box).getNavigationWindow();
        assertEquals(TOP, window.y());
        assertEquals(HEIGHT_PIXELS, window.heightPixels());
    }

    @Test
    void anEntryKnowsThePointerIsOverIt() {
        box(1, 2);
        Entry entry = entries.get(1);
        entry.draw(new RecordingCanvas(), LEFT + 5, TOP + LINE_STEP_PIXELS + 5);
        assertTrue(entry.isHovered());
        entry.draw(new RecordingCanvas(), LEFT + 5, TOP + 5);
        assertFalse(entry.isHovered());
    }

    private ChoiceBox box(int columnCount, int entryCount) {
        ChoiceBox box = new ChoiceBox(TestThemes.BOOK.scrollbar(), columnCount, reported::add);
        box.setGapsPixels(COLUMN_GAP_PIXELS, LINE_GAP_PIXELS);
        for (int index = 0; index < entryCount; index++) {
            Entry entry = new Entry(index);
            entries.add(entry);
            box.addEntry(entry);
        }
        box.setPosition(LEFT, TOP);
        box.setSize(WIDTH_PIXELS, HEIGHT_PIXELS);
        settle(box);
        return box;
    }

    private static void settle(ChoiceBox box) {
        box.layout(NO_TEXT);
        box.layout(NO_TEXT);
    }

    private static boolean press(ChoiceBox box, Key key) {
        return grid(box).tryPressKey(new KeyInput(key, Modifiers.NONE));
    }

    private static GuiComponent grid(ChoiceBox box) {
        return box.getMountedComponents().stream().filter(ChoiceGrid.class::isInstance).findFirst().orElseThrow();
    }

    private static final class Entry extends ChoiceEntry {
        private Entry(int index) {
            super(Axis.HORIZONTAL, Component.literal("Entry " + index));
        }

        @Override
        public Size naturalSize(TextMetrics metrics) {
            return new Size(0, ENTRY_HEIGHT_PIXELS);
        }

        @Override
        public Size naturalSizeIn(TextMetrics metrics, int roomWidthPixels) {
            return naturalSize(metrics);
        }
    }
}
