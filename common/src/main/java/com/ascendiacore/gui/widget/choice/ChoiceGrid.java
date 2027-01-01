package com.ascendiacore.gui.widget.choice;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.draw.TextMetrics;
import com.ascendiacore.gui.base.geometry.Rect;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.base.input.KeyInput;
import com.ascendiacore.gui.base.input.PointerInput;
import com.ascendiacore.gui.layout.Container;
import com.ascendiacore.gui.layout.model.Axis;

import net.minecraft.network.chat.Component;

final class ChoiceGrid extends Container {
    private final int columnCount;
    private final IntConsumer onChoose;
    private final List<ChoiceEntry> entries = new ArrayList<>();
    private int columnGapPixels;
    private int lineGapPixels;
    private int chosenIndex = ChoiceBox.NONE;
    private boolean isRevealPending;

    ChoiceGrid(int columnCount, IntConsumer onChoose) {
        super(Axis.VERTICAL);
        if (columnCount < 1) {
            throw new IllegalArgumentException("A choice needs at least one column: " + columnCount);
        }
        this.columnCount = columnCount;
        this.onChoose = onChoose;
    }

    void addEntry(ChoiceEntry entry) {
        int index = entries.size();
        entry.setChosen(() -> chosenIndex == index);
        entries.add(entry);
        add(entry);
        if (chosenIndex == ChoiceBox.NONE) {
            chosenIndex = index;
        }
    }

    void setGapsPixels(int columnGapPixels, int lineGapPixels) {
        this.columnGapPixels = columnGapPixels;
        this.lineGapPixels = lineGapPixels;
    }

    int getChosenIndex() {
        return chosenIndex;
    }

    void setChosenIndex(int index) {
        chosenIndex = Objects.checkIndex(index, entries.size());
        isRevealPending = true;
    }

    @Override
    public boolean isMountingItself() {
        return true;
    }

    @Override
    public boolean isInteractive() {
        return true;
    }

    @Override
    public boolean isTakingFocusOnPress() {
        return true;
    }

    @Override
    public boolean isTabStop() {
        return entries.stream().anyMatch(ChoiceEntry::isVisibleByOwnRule);
    }

    @Override
    public @Nullable Rect getNavigationWindow() {
        return getWindow();
    }

    @Override
    public Component getNarration() {
        return chosenIndex == ChoiceBox.NONE ? Component.empty() : entries.get(chosenIndex).getNarration();
    }

    @Override
    public Size naturalSize(TextMetrics metrics) {
        List<Size> naturals = getShown().stream().map(entry -> entry.naturalSize(metrics)).toList();
        int widestPixels = naturals.stream().mapToInt(Size::widthPixels).max().orElse(0);
        return new Size(columnCount * widestPixels + (columnCount - 1) * columnGapPixels, toHeightPixels(toLineHeights(naturals)));
    }

    @Override
    public Size naturalSizeIn(TextMetrics metrics, int roomWidthPixels) {
        return new Size(roomWidthPixels, toHeightPixels(toLineHeights(getNaturalsIn(getShown(), metrics, roomWidthPixels))));
    }

    @Override
    public void layout(TextMetrics metrics) {
        List<ChoiceEntry> shown = getShown();
        int[] lineHeightsPixels = toLineHeights(getNaturalsIn(shown, metrics, getWidthPixels()));
        int top = getY();
        for (int index = 0; index < shown.size(); index++) {
            int column = index % columnCount;
            int line = index / columnCount;
            if (column == 0 && line > 0) {
                top += lineHeightsPixels[line - 1] + lineGapPixels;
            }
            ChoiceEntry entry = shown.get(index);
            entry.setPosition(getX() + getColumnLeftPixels(column, getWidthPixels()), top);
            entry.setSize(getColumnWidthPixels(column, getWidthPixels()), lineHeightsPixels[line]);
            entry.layout(metrics);
        }
        revealPending();
    }

    @Override
    protected void revealFocused() {
        isRevealPending = true;
    }

    @Override
    protected void onPress(PointerInput input) {
        for (int index = 0; index < entries.size(); index++) {
            ChoiceEntry entry = entries.get(index);
            if (entry.isVisible() && entry.isContaining(input.x(), input.y())) {
                playClick();
                choose(index);
                return;
            }
        }
    }

    @Override
    protected boolean tryHandleKey(KeyInput input) {
        return switch (input.key()) {
            case UP -> tryMove(-columnCount);
            case DOWN -> tryMoveDown();
            case LEFT -> isColumnChosen(0) ? false : tryMove(-1);
            case RIGHT -> isColumnChosen(columnCount - 1) ? false : tryMove(1);
            default -> false;
        };
    }

    private boolean tryMoveDown() {
        List<ChoiceEntry> shown = getShown();
        int position = getChosenPosition(shown);
        int lastPosition = shown.size() - 1;
        boolean isLineBelow = position >= 0 && position / columnCount < lastPosition / columnCount;
        return tryMove(isLineBelow ? Math.min(columnCount, lastPosition - position) : 0);
    }

    private boolean tryMove(int step) {
        List<ChoiceEntry> shown = getShown();
        if (shown.isEmpty()) {
            return false;
        }
        int position = getChosenPosition(shown);
        int next = position < 0 ? 0 : position + step;
        if (next < 0 || next >= shown.size()) {
            return false;
        }
        choose(entries.indexOf(shown.get(next)));
        return true;
    }

    private boolean isColumnChosen(int column) {
        int position = getChosenPosition(getShown());
        return position >= 0 && position % columnCount == column;
    }

    private int getChosenPosition(List<ChoiceEntry> shown) {
        return chosenIndex == ChoiceBox.NONE ? ChoiceBox.NONE : shown.indexOf(entries.get(chosenIndex));
    }

    private void choose(int index) {
        isRevealPending = true;
        if (index == chosenIndex) {
            return;
        }
        chosenIndex = index;
        onChoose.accept(index);
    }

    private void revealPending() {
        if (!isRevealPending) {
            return;
        }
        isRevealPending = false;
        if (chosenIndex != ChoiceBox.NONE && entries.get(chosenIndex).isVisibleByOwnRule()) {
            revealToAncestors(entries.get(chosenIndex));
        }
    }

    private List<ChoiceEntry> getShown() {
        return entries.stream().filter(ChoiceEntry::isVisibleByOwnRule).toList();
    }

    private List<Size> getNaturalsIn(List<ChoiceEntry> shown, TextMetrics metrics, int roomWidthPixels) {
        List<Size> naturals = new ArrayList<>(shown.size());
        for (int index = 0; index < shown.size(); index++) {
            naturals.add(shown.get(index).naturalSizeIn(metrics, getColumnWidthPixels(index % columnCount, roomWidthPixels)));
        }
        return naturals;
    }

    private int[] toLineHeights(List<Size> naturals) {
        int[] heightsPixels = new int[Math.ceilDiv(naturals.size(), columnCount)];
        for (int index = 0; index < naturals.size(); index++) {
            int line = index / columnCount;
            heightsPixels[line] = Math.max(heightsPixels[line], naturals.get(index).heightPixels());
        }
        return heightsPixels;
    }

    private int toHeightPixels(int[] lineHeightsPixels) {
        int heightPixels = lineGapPixels * Math.max(lineHeightsPixels.length - 1, 0);
        for (int lineHeightPixels : lineHeightsPixels) {
            heightPixels += lineHeightPixels;
        }
        return heightPixels;
    }

    private int getColumnWidthPixels(int column, int roomWidthPixels) {
        return getColumnLeftPixels(column + 1, roomWidthPixels) - columnGapPixels - getColumnLeftPixels(column, roomWidthPixels);
    }

    private int getColumnLeftPixels(int column, int roomWidthPixels) {
        return column * (roomWidthPixels + columnGapPixels) / columnCount;
    }
}
