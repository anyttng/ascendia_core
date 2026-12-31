package com.ascendiacore.gui.widget.book.model;

import com.ascendiacore.gui.widget.panel.model.FillStyle;

public record BookWindowStyle(
        String leftThick,
        String rightThick,
        String leftFew,
        String rightFew,
        String leftOne,
        String rightOne,
        String journal,
        FillStyle page) {
    public String getLeftSprite(SheetStack stack) {
        return switch (stack) {
            case THICK -> leftThick;
            case FEW -> leftFew;
            case ONE -> leftOne;
        };
    }

    public String getRightSprite(SheetStack stack) {
        return switch (stack) {
            case THICK -> rightThick;
            case FEW -> rightFew;
            case ONE -> rightOne;
        };
    }
}
