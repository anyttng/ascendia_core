package com.ascendiacore.client.gui.bridge;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.ascendiacore.gui.base.draw.TextMetrics;

import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

public final class GameTextMetrics implements TextMetrics {
    private final Font font;

    public GameTextMetrics(Font font) {
        this.font = font;
    }

    @Override
    public int textWidthPixels(Component text) {
        return font.width(text);
    }

    @Override
    public List<Component> wrapLines(Component text, int roomPixels) {
        return wrapLines(font.getSplitter(), text, roomPixels);
    }

    static List<Component> wrapLines(StringSplitter splitter, Component text, int roomPixels) {
        return splitter.splitLines(text, roomPixels, Style.EMPTY).stream().map(GameTextMetrics::toComponent).toList();
    }

    private static Component toComponent(FormattedText line) {
        List<Component> segments = new ArrayList<>();
        GameText.visitStyled(line, (style, segment) -> {
            segments.add(Component.literal(segment).withStyle(style));
            return Optional.empty();
        });
        if (segments.size() == 1) {
            return segments.getFirst();
        }
        MutableComponent whole = Component.empty();
        segments.forEach(whole::append);
        return whole;
    }
}
