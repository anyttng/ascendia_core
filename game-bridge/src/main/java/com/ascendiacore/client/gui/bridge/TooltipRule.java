package com.ascendiacore.client.gui.bridge;

import java.util.Optional;

import com.ascendiacore.gui.base.hint.Hint;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

final class TooltipRule {
    private TooltipRule() {
    }

    static Component stretched(Minecraft minecraft, Component text) {
        if (!hasRule(text)) {
            return text;
        }
        Font font = minecraft.font;
        int widthPixels = Tooltip.splitTooltip(minecraft, text).stream().mapToInt(font::width).max().orElse(0);
        MutableComponent stretched = Component.empty();
        GameText.visitStyled(text, (style, segment) -> {
            String shown = isRule(style, segment) ? rule(font, style, widthPixels) : segment;
            stretched.append(Component.literal(shown).withStyle(style));
            return Optional.empty();
        });
        return stretched;
    }

    private static boolean hasRule(Component text) {
        return GameText.visitStyled(text, (style, segment) -> isRule(style, segment) ? Optional.of(segment) : Optional.empty())
                .isPresent();
    }

    private static boolean isRule(Style style, String segment) {
        return style.isStrikethrough() && segment.equals(Hint.RULE);
    }

    private static String rule(Font font, Style style, int widthPixels) {
        int stepPixels = font.width(Component.literal(Hint.RULE).withStyle(style));
        return stepPixels <= 0 ? Hint.RULE : Hint.RULE.repeat(Math.max(1, Math.ceilDiv(widthPixels, stepPixels)));
    }
}
