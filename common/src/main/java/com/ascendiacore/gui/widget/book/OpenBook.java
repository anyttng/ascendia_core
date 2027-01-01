package com.ascendiacore.gui.widget.book;

import com.ascendiacore.gui.base.draw.TextMetrics;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.layout.Container;
import com.ascendiacore.gui.layout.model.Axis;
import com.ascendiacore.gui.layout.model.Length;
import com.ascendiacore.gui.widget.book.model.BookWindowStyle;
import com.ascendiacore.gui.widget.book.model.SheetStack;

public final class OpenBook extends Container {
    private final BookPage leftPage;
    private final BookPage rightPage;

    public OpenBook(BookWindowStyle style, SheetStack leftStack, SheetStack rightStack) {
        super(Axis.HORIZONTAL);
        leftPage = BookPage.half(style.getLeftSprite(leftStack), style.page());
        rightPage = BookPage.half(style.getRightSprite(rightStack), style.page());
        add(leftPage, Length.fill());
        add(rightPage, Length.fill());
    }

    public BookPage getLeftPage() {
        return leftPage;
    }

    public BookPage getRightPage() {
        return rightPage;
    }

    @Override
    public Size naturalSize(TextMetrics metrics) {
        return toSpread(leftPage.naturalSize(metrics), rightPage.naturalSize(metrics));
    }

    @Override
    public Size naturalSizeIn(TextMetrics metrics, int roomWidthPixels) {
        int pageWidthPixels = roomWidthPixels / 2;
        return toSpread(leftPage.naturalSizeIn(metrics, pageWidthPixels), rightPage.naturalSizeIn(metrics, pageWidthPixels));
    }

    private static Size toSpread(Size left, Size right) {
        return new Size(2 * Math.max(left.widthPixels(), right.widthPixels()),
                Math.max(left.heightPixels(), right.heightPixels()));
    }
}
