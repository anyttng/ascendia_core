package com.ascendiacore.gui.widget.choice;

import java.util.function.BooleanSupplier;

import com.ascendiacore.gui.layout.OpenContainer;
import com.ascendiacore.gui.layout.model.Axis;

import net.minecraft.network.chat.Component;

public abstract class ChoiceEntry extends OpenContainer {
    private final Component name;
    private BooleanSupplier chosen = () -> false;

    protected ChoiceEntry(Axis axis, Component name) {
        super(axis);
        this.name = name;
    }

    public final boolean isChosen() {
        return chosen.getAsBoolean();
    }

    @Override
    public boolean isMountingItself() {
        return true;
    }

    @Override
    public Component getNarration() {
        return name;
    }

    final void setChosen(BooleanSupplier chosen) {
        this.chosen = chosen;
    }
}
