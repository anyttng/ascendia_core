package com.ascendiacore.client.gui.bridge;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.base.draw.TextureRegion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

public final class GameCanvas implements Canvas {
    private static final Map<String, Identifier> SPRITE_IDS = new HashMap<>();

    private final GuiGraphicsExtractor graphics;
    private final Font font;

    public GameCanvas(GuiGraphicsExtractor graphics, Font font) {
        this.graphics = graphics;
        this.font = font;
    }

    @Override
    public void sprite(String sprite, int x, int y, int widthPixels, int heightPixels) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, toSpriteId(sprite), x, y, widthPixels, heightPixels);
    }

    @Override
    public void sprite(String sprite, int x, int y, int widthPixels, int heightPixels, int tint) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, toSpriteId(sprite), x, y, widthPixels, heightPixels, tint);
    }

    @Override
    public void fill(int x, int y, int widthPixels, int heightPixels, int color) {
        graphics.fill(x, y, x + widthPixels, y + heightPixels, color);
    }

    @Override
    public void overlay(int x, int y, int widthPixels, int heightPixels, int color) {
        fill(x, y, widthPixels, heightPixels, color);
    }

    @Override
    public void text(Component text, int x, int y, int color, boolean hasShadow) {
        graphics.text(font, text, x, y, color, hasShadow);
    }

    @Override
    public int textWidthPixels(Component text) {
        return font.width(text);
    }

    @Override
    public List<Component> wrapLines(Component text, int roomPixels) {
        return new GameTextMetrics(font).wrapLines(text, roomPixels);
    }

    @Override
    public void scaledText(Component text, int x, int y, int scale, int color, boolean hasShadow) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        text(text, 0, 0, color, hasShadow);
        graphics.pose().popMatrix();
    }

    @Override
    public void blockTexture(String texture, TextureRegion region, int x, int y, int tint) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS)
                .getSprite(toSpriteId(texture));
        if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
            return;
        }
        pushClip(x, y, region.widthPixels(), region.heightPixels());
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x - region.left(), y - region.top(),
                TextureRegion.TEXTURE_SIZE_PIXELS, TextureRegion.TEXTURE_SIZE_PIXELS, tint);
        popClip();
    }

    @Override
    public void item(ItemStack stack, int x, int y) {
        graphics.item(stack, x, y);
    }

    @Override
    public void pushClip(int x, int y, int widthPixels, int heightPixels) {
        graphics.enableScissor(x, y, x + widthPixels, y + heightPixels);
    }

    @Override
    public void popClip() {
        graphics.disableScissor();
    }

    @Override
    public void raise() {
        graphics.nextStratum();
    }

    @Override
    public void lower() {
        graphics.nextStratum();
    }

    @Override
    public long getFrameTimeMillis() {
        return Util.getMillis();
    }

    private static Identifier toSpriteId(String sprite) {
        return SPRITE_IDS.computeIfAbsent(sprite, Identifier::parse);
    }
}
