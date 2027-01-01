package com.ascendiacore.client.gui.bridge;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.minecraft.ChatFormatting;
import net.minecraft.client.StringSplitter;
import net.minecraft.network.chat.Component;

class GameTextMetricsTest {
    private static final StringSplitter TEN_PIXELS_A_LETTER = new StringSplitter((codePoint, style) -> 10.0F);

    @Test
    void aTextBreaksAtItsSpaces() {
        assertEquals(List.of("one two", "three"), wrap(Component.literal("one two three"), 80));
    }

    @Test
    void aTextWithoutSpacesBreaksWhereTheRoomEnds() {
        assertEquals(List.of("\u6316\u77ff\u77f3", "\u5934\u5347\u7ea7"),
                wrap(Component.literal("\u6316\u77ff\u77f3\u5934\u5347\u7ea7"), 30));
    }

    @Test
    void aLineKeepsTheStyleOfItsText() {
        Component text = Component.literal("one two").withStyle(ChatFormatting.BOLD);
        for (Component line : GameTextMetrics.wrapLines(TEN_PIXELS_A_LETTER, text, 30)) {
            assertEquals(true, line.getStyle().isBold(), line.getString());
        }
    }

    private static List<String> wrap(Component text, int roomPixels) {
        return GameTextMetrics.wrapLines(TEN_PIXELS_A_LETTER, text, roomPixels).stream().map(Component::getString).toList();
    }
}
