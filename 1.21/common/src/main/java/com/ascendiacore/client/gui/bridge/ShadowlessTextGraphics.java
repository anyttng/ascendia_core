package com.ascendiacore.client.gui.bridge;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;

final class ShadowlessTextGraphics extends GuiGraphics {
    ShadowlessTextGraphics(GuiGraphics graphics) {
        super(Minecraft.getInstance(), graphics.bufferSource());
        PoseStack.Pose drawn = graphics.pose().last();
        pose().last().pose().set(drawn.pose());
        pose().last().normal().set(drawn.normal());
    }

    @Override
    public int drawString(Font font, @Nullable String text, int x, int y, int color, boolean hasShadow) {
        return super.drawString(font, text, x, y, color, false);
    }

    @Override
    public int drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean hasShadow) {
        return super.drawString(font, text, x, y, color, false);
    }
}
