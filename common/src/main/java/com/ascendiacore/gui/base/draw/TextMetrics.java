package com.ascendiacore.gui.base.draw;

import java.util.List;

import net.minecraft.network.chat.Component;

@FunctionalInterface
public interface TextMetrics {
    int textWidthPixels(Component text);

    default List<Component> wrapLines(Component text, int roomPixels) {
        throw new UnsupportedOperationException("These metrics measure a width alone and cannot wrap a text");
    }
}
