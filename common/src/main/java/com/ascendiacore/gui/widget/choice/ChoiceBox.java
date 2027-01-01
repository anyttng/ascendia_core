package com.ascendiacore.gui.widget.choice;

import java.util.function.IntConsumer;

import com.ascendiacore.gui.layout.Container;
import com.ascendiacore.gui.layout.model.Axis;
import com.ascendiacore.gui.layout.model.Length;
import com.ascendiacore.gui.widget.scrollarea.ScrollArea;
import com.ascendiacore.gui.widget.scrollbar.model.ScrollbarStyle;

public final class ChoiceBox extends Container {
    public static final int NONE = -1;

    private final ChoiceGrid grid;

    public ChoiceBox(ScrollbarStyle scrollbar, int columnCount, IntConsumer onChoose) {
        super(Axis.VERTICAL);
        this.grid = new ChoiceGrid(columnCount, onChoose);
        add(new ScrollArea(scrollbar, grid), Length.fill());
    }

    public void addEntry(ChoiceEntry entry) {
        grid.addEntry(entry);
    }

    public void setGapsPixels(int columnGapPixels, int lineGapPixels) {
        grid.setGapsPixels(columnGapPixels, lineGapPixels);
    }

    public int getChosenIndex() {
        return grid.getChosenIndex();
    }

    public void setChosenIndex(int index) {
        grid.setChosenIndex(index);
    }
}
