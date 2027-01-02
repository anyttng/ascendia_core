package com.ascendiacore.gui.theme.definition.section;

import com.ascendiacore.AscendiaCore;
import com.ascendiacore.gui.base.fill.FillKind;
import com.ascendiacore.gui.theme.definition.model.ThemeCodecs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record BookWindowSection(
        String leftThick,
        String rightThick,
        String leftFew,
        String rightFew,
        String leftOne,
        String rightOne,
        String journal,
        FillKind surface) {
    private static final String LEFT_THICK_KEY = "left_thick";
    private static final String RIGHT_THICK_KEY = "right_thick";
    private static final String LEFT_FEW_KEY = "left_few";
    private static final String RIGHT_FEW_KEY = "right_few";
    private static final String LEFT_ONE_KEY = "left_one";
    private static final String RIGHT_ONE_KEY = "right_one";
    private static final String JOURNAL_KEY = "journal";
    private static final String SHARED_FOLDER = AscendiaCore.MODID + ":theme/shared/book_window/";

    public static final BookWindowSection SHARED = new BookWindowSection(
            SHARED_FOLDER + LEFT_THICK_KEY, SHARED_FOLDER + RIGHT_THICK_KEY,
            SHARED_FOLDER + LEFT_FEW_KEY, SHARED_FOLDER + RIGHT_FEW_KEY,
            SHARED_FOLDER + LEFT_ONE_KEY, SHARED_FOLDER + RIGHT_ONE_KEY,
            SHARED_FOLDER + JOURNAL_KEY, FillKind.PARCHMENT);

    public static final Codec<BookWindowSection> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf(LEFT_THICK_KEY, SHARED.leftThick).forGetter(BookWindowSection::leftThick),
            Codec.STRING.optionalFieldOf(RIGHT_THICK_KEY, SHARED.rightThick).forGetter(BookWindowSection::rightThick),
            Codec.STRING.optionalFieldOf(LEFT_FEW_KEY, SHARED.leftFew).forGetter(BookWindowSection::leftFew),
            Codec.STRING.optionalFieldOf(RIGHT_FEW_KEY, SHARED.rightFew).forGetter(BookWindowSection::rightFew),
            Codec.STRING.optionalFieldOf(LEFT_ONE_KEY, SHARED.leftOne).forGetter(BookWindowSection::leftOne),
            Codec.STRING.optionalFieldOf(RIGHT_ONE_KEY, SHARED.rightOne).forGetter(BookWindowSection::rightOne),
            Codec.STRING.optionalFieldOf(JOURNAL_KEY, SHARED.journal).forGetter(BookWindowSection::journal),
            ThemeCodecs.SURFACE.optionalFieldOf(ThemeCodecs.SURFACE_KEY, SHARED.surface).forGetter(BookWindowSection::surface))
            .apply(instance, BookWindowSection::new));
}
