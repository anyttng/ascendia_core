package com.ascendiacore.gui.theme.definition.model;

import java.util.HexFormat;

import com.ascendiacore.AscendiaCore;
import com.ascendiacore.gui.widget.divider.model.DividerStyle;
import com.ascendiacore.gui.widget.panel.model.FillKind;
import com.ascendiacore.gui.widget.panel.model.FillStyle;
import com.ascendiacore.gui.widget.panel.model.FrameStyle;
import com.ascendiacore.gui.widget.progressbar.model.ProgressBarStyle;
import com.ascendiacore.gui.widget.scrollbar.model.ScrollbarStyle;
import com.ascendiacore.gui.widget.slider.model.SliderStyle;
import com.ascendiacore.gui.widget.slot.model.SlotStyle;
import com.ascendiacore.gui.widget.tabrow.model.TabRowStyle;
import com.ascendiacore.gui.widget.toggleswitch.model.ToggleSwitchStyle;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.ExtraCodecs;

public final class ThemeCodecs {
    public static final String LIGHT_KEY = "light";
    public static final String MID_KEY = "mid";
    public static final String DARK_KEY = "dark";
    public static final String SURFACE_KEY = "surface";
    public static final String FILLS_KEY = "fills";
    public static final String FILL_KEY = "fill";
    public static final String TEXT_KEY = "text";
    public static final String MUTED_KEY = "muted";
    public static final String ERROR_KEY = "error";
    public static final String HAS_TEXT_SHADOW_KEY = "has_text_shadow";
    public static final String NORMAL_KEY = "normal";
    public static final String HOVER_KEY = "hover";
    public static final String DISABLED_KEY = "disabled";
    public static final String SELECTED_KEY = "selected";
    public static final String SELECTED_HOVER_KEY = "selected_hover";
    public static final String LABEL_KEY = "label";
    public static final String SELECTED_LABEL_KEY = "selected_label";
    public static final String HAS_LABEL_SHADOW_KEY = "has_label_shadow";
    public static final String SHARED_PROGRESS_BAR_FILL = AscendiaCore.MODID + ":theme/shared/progress_bar/fill";
    private static final String SPRITE_KEY = "sprite";
    private static final String BORDER_PIXELS_KEY = "border_pixels";
    private static final String TRACK_KEY = "track";
    private static final String THUMB_KEY = "thumb";
    private static final String THUMB_HOVER_KEY = "thumb_hover";
    private static final String OFF_KEY = "off";
    private static final String ON_KEY = "on";
    private static final String OFF_HOVER_KEY = "off_hover";
    private static final String ON_HOVER_KEY = "on_hover";
    private static final String OFF_DISABLED_KEY = "off_disabled";
    private static final String ON_DISABLED_KEY = "on_disabled";
    private static final String HANDLE_KEY = "handle";
    private static final String HANDLE_HOVER_KEY = "handle_hover";
    private static final String HANDLE_DISABLED_KEY = "handle_disabled";
    private static final String HOVER_LABEL_KEY = "hover_label";
    private static final String HEX_PREFIX = "#";
    private static final int RGB_DIGITS = 6;
    private static final int ARGB_DIGITS = 8;
    private static final int OPAQUE_ALPHA = 0xFF000000;
    private static final String TRACK_LIGHT_KEY = "track_light";
    private static final String PLAIN_KEY = "plain";
    private static final String CAPPED_KEY = "capped";

    public static final Codec<Integer> COLOR = Codec.withAlternative(
            Codec.STRING.comapFlatMap(ThemeCodecs::toColor, ThemeCodecs::toHexColor), ExtraCodecs.ARGB_COLOR_CODEC);

    public static final Codec<FillKind> SURFACE = Codec.STRING.comapFlatMap(ThemeCodecs::toSurface, ThemeCodecs::toSurfaceKey);

    public static final Codec<FillStyle> FILL_STYLE = RecordCodecBuilder.create(instance -> instance.group(
            COLOR.fieldOf(FILL_KEY).forGetter(FillStyle::color),
            COLOR.fieldOf(TEXT_KEY).forGetter(FillStyle::ink),
            COLOR.fieldOf(MUTED_KEY).forGetter(FillStyle::mutedInk),
            COLOR.fieldOf(ERROR_KEY).forGetter(FillStyle::errorInk),
            Codec.BOOL.fieldOf(HAS_TEXT_SHADOW_KEY).forGetter(FillStyle::hasInkShadow))
            .apply(instance, FillStyle::new));

    public static final Codec<FrameStyle> FRAME = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf(SPRITE_KEY).forGetter(FrameStyle::sprite),
            Codec.intRange(0, Integer.MAX_VALUE).fieldOf(BORDER_PIXELS_KEY).forGetter(FrameStyle::borderPixels))
            .apply(instance, FrameStyle::new));

    public static final Codec<ScrollbarStyle> SCROLLBAR = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf(TRACK_KEY).forGetter(ScrollbarStyle::track),
            Codec.STRING.fieldOf(THUMB_KEY).forGetter(ScrollbarStyle::thumb),
            Codec.STRING.fieldOf(THUMB_HOVER_KEY).forGetter(ScrollbarStyle::thumbHover))
            .apply(instance, ScrollbarStyle::new));

    public static final Codec<ToggleSwitchStyle> TOGGLE_SWITCH = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf(OFF_KEY).forGetter(ToggleSwitchStyle::off),
            Codec.STRING.fieldOf(ON_KEY).forGetter(ToggleSwitchStyle::on),
            Codec.STRING.fieldOf(OFF_HOVER_KEY).forGetter(ToggleSwitchStyle::offHover),
            Codec.STRING.fieldOf(ON_HOVER_KEY).forGetter(ToggleSwitchStyle::onHover),
            Codec.STRING.fieldOf(OFF_DISABLED_KEY).forGetter(ToggleSwitchStyle::offDisabled),
            Codec.STRING.fieldOf(ON_DISABLED_KEY).forGetter(ToggleSwitchStyle::onDisabled))
            .apply(instance, ToggleSwitchStyle::new));

    public static final Codec<SliderStyle> SLIDER = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf(TRACK_KEY).forGetter(SliderStyle::track),
            Codec.STRING.fieldOf(HANDLE_KEY).forGetter(SliderStyle::handle),
            Codec.STRING.fieldOf(HANDLE_HOVER_KEY).forGetter(SliderStyle::handleHover),
            Codec.STRING.fieldOf(HANDLE_DISABLED_KEY).forGetter(SliderStyle::handleDisabled))
            .apply(instance, SliderStyle::new));

    public static final Codec<TabRowStyle> TAB_ROW = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf(NORMAL_KEY).forGetter(TabRowStyle::normal),
            Codec.STRING.fieldOf(HOVER_KEY).forGetter(TabRowStyle::hover),
            Codec.STRING.fieldOf(SELECTED_KEY).forGetter(TabRowStyle::selected),
            Codec.STRING.fieldOf(SELECTED_HOVER_KEY).forGetter(TabRowStyle::selectedHover),
            COLOR.fieldOf(LABEL_KEY).forGetter(TabRowStyle::labelColor),
            COLOR.fieldOf(HOVER_LABEL_KEY).forGetter(TabRowStyle::hoverLabelColor),
            COLOR.fieldOf(SELECTED_LABEL_KEY).forGetter(TabRowStyle::selectedLabelColor),
            Codec.BOOL.fieldOf(HAS_LABEL_SHADOW_KEY).forGetter(TabRowStyle::hasLabelShadow))
            .apply(instance, TabRowStyle::new));

    public static final Codec<ProgressBarStyle> PROGRESS_BAR = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf(TRACK_KEY).forGetter(ProgressBarStyle::track),
            Codec.STRING.fieldOf(TRACK_LIGHT_KEY).forGetter(ProgressBarStyle::trackLight),
            Codec.STRING.optionalFieldOf(FILL_KEY, SHARED_PROGRESS_BAR_FILL).forGetter(ProgressBarStyle::fill))
            .apply(instance, ProgressBarStyle::new));

    public static final Codec<SlotStyle> SLOT = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf(SPRITE_KEY).forGetter(SlotStyle::sprite),
            COLOR.fieldOf(HOVER_KEY).forGetter(SlotStyle::hoverColor))
            .apply(instance, SlotStyle::new));

    public static final Codec<DividerStyle> DIVIDER = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf(PLAIN_KEY).forGetter(DividerStyle::plain),
            Codec.STRING.fieldOf(CAPPED_KEY).forGetter(DividerStyle::capped))
            .apply(instance, DividerStyle::new));

    private ThemeCodecs() {
    }

    private static DataResult<Integer> toColor(String text) {
        int digitCount = text.length() - HEX_PREFIX.length();
        if (!text.startsWith(HEX_PREFIX) || (digitCount != RGB_DIGITS && digitCount != ARGB_DIGITS)) {
            return DataResult.error(() -> "Hex color must be #RRGGBB or #AARRGGBB: " + text);
        }
        try {
            int value = (int) HexFormat.fromHexDigitsToLong(text, HEX_PREFIX.length(), text.length());
            return DataResult.success(digitCount == RGB_DIGITS ? OPAQUE_ALPHA | value : value);
        } catch (NumberFormatException invalid) {
            return DataResult.error(() -> "Invalid hex color: " + text);
        }
    }

    private static String toHexColor(int color) {
        boolean isOpaque = (color & OPAQUE_ALPHA) == OPAQUE_ALPHA;
        return HEX_PREFIX + HexFormat.of().toHexDigits(color, isOpaque ? RGB_DIGITS : ARGB_DIGITS);
    }

    private static DataResult<FillKind> toSurface(String key) {
        return switch (key) {
            case LIGHT_KEY -> DataResult.success(FillKind.PARCHMENT);
            case MID_KEY -> DataResult.success(FillKind.PAGE);
            case DARK_KEY -> DataResult.success(FillKind.DARK);
            default -> DataResult.error(() -> "Unknown surface " + key + ", expected " + LIGHT_KEY + ", " + MID_KEY + " or " + DARK_KEY);
        };
    }

    private static String toSurfaceKey(FillKind kind) {
        return switch (kind) {
            case PARCHMENT -> LIGHT_KEY;
            case PAGE -> MID_KEY;
            case DARK -> DARK_KEY;
        };
    }
}
