package com.ascendiacore.gui.widget.book;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.ascendiacore.gui.base.component.GuiComponent;
import com.ascendiacore.gui.base.draw.RecordingCanvas;
import com.ascendiacore.gui.base.draw.TextMetrics;
import com.ascendiacore.gui.base.geometry.Rect;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.layout.Row;
import com.ascendiacore.gui.layout.model.Length;
import com.ascendiacore.gui.widget.book.model.BookWindowStyle;
import com.ascendiacore.gui.widget.book.model.SheetStack;
import com.ascendiacore.gui.widget.panel.model.FillStyle;

class OpenBookTest {
    private static final TextMetrics NO_TEXT = text -> 0;
    private static final FillStyle PAGE = new FillStyle(FillStyle.NO_FILL, 1, 2, 3, false);
    private static final BookWindowStyle STYLE = new BookWindowStyle("left_thick", "right_thick", "left_few", "right_few",
            "left_one", "right_one", "journal", PAGE);
    private static final int LEFT = 10;
    private static final int TOP = 20;
    private static final int HEIGHT_PIXELS = 80;
    private static final int OUTSIDE = -1;

    private final RecordingCanvas canvas = new RecordingCanvas();

    @Test
    void eachHalfDrawsTheStackItWasGiven() {
        assertEquals(List.of("left_one", "right_thick"), drawnSprites(SheetStack.ONE, SheetStack.THICK));
        assertEquals(List.of("left_thick", "right_few"), drawnSprites(SheetStack.THICK, SheetStack.FEW));
        assertEquals(List.of("left_few", "right_one"), drawnSprites(SheetStack.FEW, SheetStack.ONE));
    }

    @Test
    void halvesOfAnOddWidthMeetWithNoGap() {
        OpenBook book = new OpenBook(STYLE, SheetStack.THICK, SheetStack.THICK);
        place(book, 201);
        book.layout(NO_TEXT);
        assertEquals(new Rect(LEFT, TOP, 100, HEIGHT_PIXELS), bounds(book.getLeftPage()));
        assertEquals(new Rect(LEFT + 100, TOP, 101, HEIGHT_PIXELS), bounds(book.getRightPage()));
    }

    @Test
    void naturalSizeGivesBothHalvesTheWiderPage() {
        OpenBook book = new OpenBook(STYLE, SheetStack.THICK, SheetStack.THICK);
        Row content = new Row();
        content.setPaddingPixels(20);
        book.getRightPage().add(content);
        assertEquals(new Size(2 * (40 + 28), 40 + 28), book.naturalSize(NO_TEXT));
    }

    @Test
    void journalContentStartsPastTheSpine() {
        BookPage journal = BookPage.journal(STYLE);
        place(journal, 100);
        Row content = new Row();
        journal.add(content, Length.fill());
        journal.layout(NO_TEXT);
        journal.draw(canvas, OUTSIDE, OUTSIDE);
        assertEquals(new Rect(LEFT + 17, TOP + 8, 75, HEIGHT_PIXELS - 16), bounds(content));
        assertEquals(List.of(new RecordingCanvas.Sprite("journal", LEFT, TOP, 100, HEIGHT_PIXELS)), canvas.sprites());
        assertEquals(PAGE, journal.getFill());
    }

    private static List<String> drawnSprites(SheetStack left, SheetStack right) {
        RecordingCanvas canvas = new RecordingCanvas();
        new OpenBook(STYLE, left, right).getMountedComponents().forEach(page -> page.draw(canvas, OUTSIDE, OUTSIDE));
        return canvas.sprites().stream().map(RecordingCanvas.Sprite::sprite).toList();
    }

    private static void place(GuiComponent component, int widthPixels) {
        component.setPosition(LEFT, TOP);
        component.setSize(widthPixels, HEIGHT_PIXELS);
    }

    private static Rect bounds(GuiComponent component) {
        return new Rect(component.getX(), component.getY(), component.getWidthPixels(), component.getHeightPixels());
    }
}
