package com.ascendiacore.gui.theme;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.RecordComponent;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.junit.jupiter.api.Test;

import com.ascendiacore.gui.base.component.model.TooltipStyle;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class ThemeSpritesTest {
    private static final String OWN_NAMESPACE = "ascendia_core:";
    private static final String SPRITE_ROOT = "/assets/ascendia_core/textures/gui/sprites/";
    private static final String TOOLTIP_FOLDER = "tooltip/";
    private static final String TOOLTIP_BACKGROUND_SUFFIX = "_background";
    private static final String TOOLTIP_FRAME_SUFFIX = "_frame";
    private static final String PNG = ".png";
    private static final String MCMETA = ".png.mcmeta";
    private static final String BORDER_KEY = "border";
    private static final List<Theme> THEMES = List.of(TestThemes.VANILLA, TestThemes.BOOK);

    @Test
    void everyOwnSpriteAThemeNamesShipsWithItsMcmeta() {
        List<String> missing = new ArrayList<>();
        for (Theme theme : THEMES) {
            List<String> sprites = getOwnSprites(theme);
            assertFalse(sprites.isEmpty(), theme.id());
            for (String sprite : sprites) {
                String path = SPRITE_ROOT + sprite.substring(OWN_NAMESPACE.length());
                if (ThemeSpritesTest.class.getResource(path + PNG) == null
                        || ThemeSpritesTest.class.getResource(path + MCMETA) == null) {
                    missing.add(theme.id() + " " + sprite);
                }
            }
        }
        assertEquals(List.of(), missing);
    }

    @Test
    void sideBordersAreEqualSinceTheGameOn1211DrawsTheRightEdgeAsWideAsTheLeft() throws IOException {
        List<String> uneven = new ArrayList<>();
        for (String sprite : THEMES.stream().flatMap(theme -> getOwnSprites(theme).stream()).distinct().toList()) {
            JsonObject scaling = readScaling(sprite);
            if (scaling.get(BORDER_KEY) instanceof JsonObject border && !border.get("left").equals(border.get("right"))) {
                uneven.add(sprite);
            }
        }
        assertEquals(List.of(), uneven);
    }

    private static JsonObject readScaling(String sprite) throws IOException {
        String path = SPRITE_ROOT + sprite.substring(OWN_NAMESPACE.length()) + MCMETA;
        try (InputStream stream = Objects.requireNonNull(ThemeSpritesTest.class.getResourceAsStream(path), path)) {
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject()
                    .getAsJsonObject("gui").getAsJsonObject("scaling");
        }
    }

    private static List<String> getOwnSprites(Theme theme) {
        List<String> sprites = new ArrayList<>();
        for (RecordComponent component : Theme.class.getRecordComponents()) {
            if (read(theme, component) instanceof Record style) {
                collectSprites(style, sprites);
            }
        }
        return sprites;
    }

    private static void collectSprites(Record style, List<String> sprites) {
        if (style instanceof TooltipStyle tooltip) {
            String id = tooltip.sprites();
            if (id != null && id.startsWith(OWN_NAMESPACE)) {
                String path = id.substring(OWN_NAMESPACE.length());
                sprites.add(OWN_NAMESPACE + TOOLTIP_FOLDER + path + TOOLTIP_BACKGROUND_SUFFIX);
                sprites.add(OWN_NAMESPACE + TOOLTIP_FOLDER + path + TOOLTIP_FRAME_SUFFIX);
            }
            return;
        }
        for (RecordComponent component : style.getClass().getRecordComponents()) {
            Object value = read(style, component);
            if (value instanceof Record nested) {
                collectSprites(nested, sprites);
            } else if (value instanceof String text && text.startsWith(OWN_NAMESPACE)) {
                sprites.add(text);
            }
        }
    }

    private static Object read(Record style, RecordComponent component) {
        try {
            return component.getAccessor().invoke(style);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(component.getName(), e);
        }
    }
}
