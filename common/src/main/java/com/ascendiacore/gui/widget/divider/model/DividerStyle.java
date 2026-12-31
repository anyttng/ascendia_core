package com.ascendiacore.gui.widget.divider.model;

public record DividerStyle(String plain, String capped) {
    public String getSprite(DividerMode mode) {
        return switch (mode) {
            case PLAIN -> plain;
            case CAPPED -> capped;
        };
    }
}
