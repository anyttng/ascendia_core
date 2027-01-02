package com.ascendiacore.gui.client.bridge;

import com.ascendiacore.gui.base.input.KeyInput;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public abstract class GameScreen extends Screen {
    protected GameScreen(Component title) {
        super(title);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (tryPressFrontKey(GameInput.toKeyInput(keyCode, modifiers))) {
            return true;
        }
        if (Minecraft.getInstance().options.keyInventory.matches(keyCode, scanCode) && tryPressInventoryKey()) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean isTaken = super.mouseClicked(mouseX, mouseY, button);
        if (isTaken && getFocused() instanceof GameWidget widget && !widget.isKeepingFocusAfterPress()) {
            clearFocus();
        }
        return isTaken;
    }

    protected abstract boolean tryPressFrontKey(KeyInput input);

    protected abstract boolean tryPressInventoryKey();

    protected boolean isTakingTypedKeys() {
        ComponentPath path = getCurrentFocusPath();
        while (path instanceof ComponentPath.Path nested) {
            path = nested.childPath();
        }
        return path instanceof ComponentPath.Leaf leaf && leaf.component() instanceof EditBox box
                && box.canConsumeInput();
    }

    static void clearCurrentScreenFocus() {
        Screen screen = Minecraft.getInstance().screen;
        if (screen != null) {
            screen.clearFocus();
        }
    }
}
