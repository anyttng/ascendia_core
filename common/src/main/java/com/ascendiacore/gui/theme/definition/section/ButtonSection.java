package com.ascendiacore.gui.theme.definition.section;

import java.util.Optional;

import com.ascendiacore.gui.base.fill.FillKind;
import com.ascendiacore.gui.theme.definition.model.ThemeCodecs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record ButtonSection(
        FillKind surface,
        String normal,
        String hover,
        String disabled,
        String selected,
        String selectedHover,
        Optional<Integer> label,
        Optional<Integer> disabledLabel,
        Optional<Integer> selectedLabel,
        Optional<Boolean> hasLabelShadow) {
    private static final String DISABLED_LABEL_KEY = "disabled_label";

    public static final Codec<ButtonSection> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ThemeCodecs.SURFACE.fieldOf(ThemeCodecs.SURFACE_KEY).forGetter(ButtonSection::surface),
            Codec.STRING.fieldOf(ThemeCodecs.NORMAL_KEY).forGetter(ButtonSection::normal),
            Codec.STRING.fieldOf(ThemeCodecs.HOVER_KEY).forGetter(ButtonSection::hover),
            Codec.STRING.fieldOf(ThemeCodecs.DISABLED_KEY).forGetter(ButtonSection::disabled),
            Codec.STRING.fieldOf(ThemeCodecs.SELECTED_KEY).forGetter(ButtonSection::selected),
            Codec.STRING.fieldOf(ThemeCodecs.SELECTED_HOVER_KEY).forGetter(ButtonSection::selectedHover),
            ThemeCodecs.COLOR.optionalFieldOf(ThemeCodecs.LABEL_KEY).forGetter(ButtonSection::label),
            ThemeCodecs.COLOR.optionalFieldOf(DISABLED_LABEL_KEY).forGetter(ButtonSection::disabledLabel),
            ThemeCodecs.COLOR.optionalFieldOf(ThemeCodecs.SELECTED_LABEL_KEY).forGetter(ButtonSection::selectedLabel),
            Codec.BOOL.optionalFieldOf(ThemeCodecs.HAS_LABEL_SHADOW_KEY).forGetter(ButtonSection::hasLabelShadow))
            .apply(instance, ButtonSection::new));
}
