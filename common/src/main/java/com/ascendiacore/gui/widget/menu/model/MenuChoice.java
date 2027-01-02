package com.ascendiacore.gui.widget.menu.model;

import java.util.function.BooleanSupplier;

import net.minecraft.network.chat.Component;

public record MenuChoice(Component name, BooleanSupplier chosen, Runnable choose) {
    public boolean isChosen() {
        return chosen.getAsBoolean();
    }
}
