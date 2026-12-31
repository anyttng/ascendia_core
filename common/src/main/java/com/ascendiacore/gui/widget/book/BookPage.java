package com.ascendiacore.gui.widget.book;

import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.layout.OpenContainer;
import com.ascendiacore.gui.layout.model.Axis;
import com.ascendiacore.gui.layout.model.Padding;
import com.ascendiacore.gui.widget.book.model.BookWindowStyle;
import com.ascendiacore.gui.widget.panel.model.FillStyle;

public final class BookPage extends OpenContainer {
    private static final Padding OPEN_BOOK_PADDING = Padding.all(14);
    private static final Padding JOURNAL_PADDING = new Padding(17, 8, 8, 8);

    private final String sprite;
    private final FillStyle fill;

    private BookPage(String sprite, Padding padding, FillStyle fill) {
        super(Axis.VERTICAL);
        this.sprite = sprite;
        this.fill = fill;
        setPadding(padding);
    }

    public static BookPage journal(BookWindowStyle style) {
        return new BookPage(style.journal(), JOURNAL_PADDING, style.page());
    }

    static BookPage half(String sprite, FillStyle fill) {
        return new BookPage(sprite, OPEN_BOOK_PADDING, fill);
    }

    public FillStyle getFill() {
        return fill;
    }

    @Override
    public boolean isMountingItself() {
        return true;
    }

    @Override
    protected void drawContent(Canvas canvas) {
        canvas.sprite(sprite, getX(), getY(), getWidthPixels(), getHeightPixels());
    }
}
