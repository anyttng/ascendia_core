package com.ascendiacore.client.gui;

import com.ascendiacore.gui.layout.Container;
import com.ascendiacore.gui.widget.panel.Panel;
import com.ascendiacore.gui.widget.panel.model.FillKind;

import net.minecraft.network.chat.Component;

public abstract class AscendiaScreen extends WindowScreen {
    protected AscendiaScreen(Component title, String themeId, int panelWidthPixels, int panelHeightPixels) {
        super(title, themeId, panelWidthPixels, panelHeightPixels);
    }

    protected int getPanelWidthPixels() {
        return getWindowWidthPixels();
    }

    protected int getPanelHeightPixels() {
        return getWindowHeightPixels();
    }

    protected int getPanelLeft() {
        return getWindowLeft();
    }

    protected int getPanelTop() {
        return getWindowTop();
    }

    @Override
    protected final Container createWindow() {
        Panel panel = new Panel(getTheme().panel(), FillKind.PARCHMENT);
        fillPanel(panel);
        return panel;
    }

    protected abstract void fillPanel(Panel panel);
}
