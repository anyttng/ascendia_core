package com.ascendiacore.gui.base.draw;

import java.util.ArrayList;
import java.util.List;

import com.ascendiacore.gui.base.geometry.Rect;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class RecordingCanvas implements Canvas {
    public record Sprite(String sprite, int x, int y, int widthPixels, int heightPixels) {
    }

    public record Tint(String sprite, int color) {
    }

    public record Fill(int x, int y, int widthPixels, int heightPixels, int color) {
    }

    public record Text(Component text, int x, int y, int color, boolean hasShadow) {
    }

    public record ScaledText(Component text, int x, int y, int scale, int color, boolean hasShadow) {
    }

    private final List<Sprite> sprites = new ArrayList<>();
    private final List<Tint> tints = new ArrayList<>();
    private final List<Fill> fills = new ArrayList<>();
    private final List<Fill> overlays = new ArrayList<>();
    private final List<Text> texts = new ArrayList<>();
    private final List<ScaledText> scaledTexts = new ArrayList<>();
    private final List<Rect> clips = new ArrayList<>();
    private int textWidthPixels;
    private int charWidthPixels;
    private long frameTimeMillis;

    public void setTextWidth(int textWidthPixels) {
        this.textWidthPixels = textWidthPixels;
    }

    public void setCharWidthPixels(int charWidthPixels) {
        this.charWidthPixels = charWidthPixels;
    }

    public void setFrameTimeMillis(long frameTimeMillis) {
        this.frameTimeMillis = frameTimeMillis;
    }

    public List<Sprite> sprites() {
        return sprites;
    }

    public List<Tint> tints() {
        return tints;
    }

    public List<Fill> fills() {
        return fills;
    }

    public List<Fill> overlays() {
        return overlays;
    }

    public List<Text> texts() {
        return texts;
    }

    public List<ScaledText> scaledTexts() {
        return scaledTexts;
    }

    public List<Rect> clips() {
        return clips;
    }

    @Override
    public void sprite(String sprite, int x, int y, int widthPixels, int heightPixels) {
        sprites.add(new Sprite(sprite, x, y, widthPixels, heightPixels));
    }

    @Override
    public void sprite(String sprite, int x, int y, int widthPixels, int heightPixels, int tint) {
        sprite(sprite, x, y, widthPixels, heightPixels);
        tints.add(new Tint(sprite, tint));
    }

    @Override
    public void fill(int x, int y, int widthPixels, int heightPixels, int color) {
        fills.add(new Fill(x, y, widthPixels, heightPixels, color));
    }

    @Override
    public void overlay(int x, int y, int widthPixels, int heightPixels, int color) {
        overlays.add(new Fill(x, y, widthPixels, heightPixels, color));
    }

    @Override
    public void text(Component text, int x, int y, int color, boolean hasShadow) {
        texts.add(new Text(text, x, y, color, hasShadow));
    }

    @Override
    public int textWidthPixels(Component text) {
        if (charWidthPixels == 0) {
            return textWidthPixels;
        }
        String plain = text.getString();
        return plain.codePointCount(0, plain.length()) * charWidthPixels;
    }

    @Override
    public List<Component> wrapLines(Component text, int roomPixels) {
        List<Component> lines = new ArrayList<>();
        String line = "";
        for (String word : text.getString().split(" ", -1)) {
            String longer = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && textWidthPixels(Component.literal(longer)) > roomPixels) {
                lines.add(Component.literal(line));
                line = word;
            } else {
                line = longer;
            }
        }
        lines.add(Component.literal(line));
        return lines;
    }

    @Override
    public void scaledText(Component text, int x, int y, int scale, int color, boolean hasShadow) {
        scaledTexts.add(new ScaledText(text, x, y, scale, color, hasShadow));
    }

    @Override
    public void blockTexture(String texture, TextureRegion region, int x, int y, int tint) {
    }

    @Override
    public void item(ItemStack stack, int x, int y) {
    }

    @Override
    public void pushClip(int x, int y, int widthPixels, int heightPixels) {
        clips.add(new Rect(x, y, widthPixels, heightPixels));
    }

    @Override
    public void raise() {
    }

    @Override
    public void lower() {
    }

    @Override
    public void popClip() {
    }

    @Override
    public long getFrameTimeMillis() {
        return frameTimeMillis;
    }
}
