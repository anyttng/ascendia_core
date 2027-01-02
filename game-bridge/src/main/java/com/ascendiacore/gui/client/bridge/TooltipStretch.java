package com.ascendiacore.gui.client.bridge;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.hint.GapFill;
import com.ascendiacore.gui.base.hint.Hint;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

final class TooltipStretch {
    private static final int NARROWEST_GAP_PIXELS = 12;
    private static final char LINE_END = '\n';

    private final Font font;
    private final int widthPixels;
    private final MutableComponent stretched = Component.empty();
    private MutableComponent lineAfterGap = Component.empty();
    private int linePixels;
    private @Nullable Style gapStyle;

    private TooltipStretch(Font font, int widthPixels) {
        this.font = font;
        this.widthPixels = widthPixels;
    }

    static Component stretched(Minecraft minecraft, Component text) {
        if (!hasStretchedPart(text)) {
            return text;
        }
        TooltipStretch measured = new TooltipStretch(minecraft.font, 0);
        int widthPixels = Tooltip.splitTooltip(minecraft, measured.stretch(text)).stream().mapToInt(minecraft.font::width).max().orElse(0);
        return new TooltipStretch(minecraft.font, widthPixels).stretch(text);
    }

    private static boolean hasStretchedPart(Component text) {
        return GameText.visitStyled(text, (style, segment) -> isRule(style, segment) || Hint.isGap(style, segment)
                ? Optional.of(segment) : Optional.empty()).isPresent();
    }

    private static boolean isRule(Style style, String segment) {
        return style.isStrikethrough() && segment.equals(Hint.RULE);
    }

    private Component stretch(Component text) {
        GameText.visitStyled(text, (style, segment) -> {
            add(style, segment);
            return Optional.empty();
        });
        endLine();
        return stretched;
    }

    private void add(Style style, String segment) {
        if (Hint.isGap(style, segment)) {
            gapStyle = style;
            return;
        }
        if (isRule(style, segment)) {
            addToLine(toRule(style), style);
            return;
        }
        int start = 0;
        for (int end = segment.indexOf(LINE_END); end >= 0; end = segment.indexOf(LINE_END, start)) {
            addToLine(segment.substring(start, end), style);
            endLine();
            stretched.append(Component.literal(String.valueOf(LINE_END)).withStyle(style));
            start = end + 1;
        }
        addToLine(segment.substring(start), style);
    }

    private void addToLine(String segment, Style style) {
        Component part = Component.literal(segment).withStyle(style);
        linePixels += font.width(part);
        (gapStyle == null ? stretched : lineAfterGap).append(part);
    }

    private void endLine() {
        if (gapStyle != null) {
            addGap(gapStyle, Math.max(NARROWEST_GAP_PIXELS, widthPixels - linePixels));
            stretched.append(lineAfterGap);
        }
        lineAfterGap = Component.empty();
        linePixels = 0;
        gapStyle = null;
    }

    private void addGap(Style style, int gapPixels) {
        Component narrow = Component.literal(Hint.GAP).withStyle(style);
        Component wide = Component.literal(Hint.GAP).withStyle(style.withBold(true));
        GapFill fill = GapFill.of(gapPixels, font.width(narrow), font.width(wide));
        stretched.append(Component.literal(Hint.GAP.repeat(fill.narrowCount())).withStyle(style));
        stretched.append(Component.literal(Hint.GAP.repeat(fill.wideCount())).withStyle(style.withBold(true)));
    }

    private String toRule(Style style) {
        int stepPixels = font.width(Component.literal(Hint.RULE).withStyle(style));
        return stepPixels <= 0 ? Hint.RULE : Hint.RULE.repeat(Math.max(1, Math.ceilDiv(widthPixels, stepPixels)));
    }
}
