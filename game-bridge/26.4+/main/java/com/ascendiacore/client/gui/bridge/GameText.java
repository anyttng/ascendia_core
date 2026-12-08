package com.ascendiacore.client.gui.bridge;

import java.util.Optional;

import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

public final class GameText {
    private GameText() {
    }

    public static <T> Optional<T> visitStyled(FormattedText text, FormattedText.StyledContentConsumer<T> consumer) {
        return text.visitUnbounded(consumer, Style.EMPTY);
    }
}
