package com.ascendiacore.gui.client.bridge;

import com.ascendiacore.gui.base.input.KeyInput;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public abstract class GameScreen extends Screen {
    protected GameScreen(Component title) {
        super(title);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (tryPressFrontKey(GameInput.toKeyInput(event))) {
            return true;
        }
        if (Minecraft.getInstance().options.keyInventory.matches(event) && tryPressInventoryKey()) {
            return true;
        }
        return super.keyPressed(event);
    }

    protected abstract boolean tryPressFrontKey(KeyInput input);

    protected abstract boolean tryPressInventoryKey();

    protected boolean isTakingTypedKeys() {
        return isInputCaptured();
    }

    static void clearCurrentScreenFocus() {
        Screen screen = Minecraft.getInstance().gui.screen();
        if (screen != null) {
            screen.clearFocus();
        }
    }
}
