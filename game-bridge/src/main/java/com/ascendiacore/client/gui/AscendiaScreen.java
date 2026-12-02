package com.ascendiacore.client.gui;

import java.util.List;
import java.util.OptionalInt;

import com.ascendiacore.client.gui.bridge.ComponentTree;
import com.ascendiacore.client.gui.bridge.GameScreen;
import com.ascendiacore.gui.base.property.Value;
import com.ascendiacore.gui.theme.Theme;
import com.ascendiacore.gui.theme.Themes;
import com.ascendiacore.gui.widget.panel.Panel;
import com.ascendiacore.gui.widget.panel.model.FillKind;
import com.ascendiacore.gui.widget.tabrow.TabRow;
import com.ascendiacore.gui.widget.tabrow.model.TabContent;

import net.minecraft.network.chat.Component;

public abstract class AscendiaScreen extends GameScreen {
    private final String themeId;
    private final int panelWidthPixels;
    private final int panelHeightPixels;
    private final Value<Integer> selectedTabIndex = Value.of(0);

    protected AscendiaScreen(Component title, String themeId, int panelWidthPixels, int panelHeightPixels) {
        super(title);
        this.themeId = themeId;
        this.panelWidthPixels = panelWidthPixels;
        this.panelHeightPixels = panelHeightPixels;
    }

    protected Theme getTheme() {
        return Themes.get(themeId);
    }

    protected int getPanelWidthPixels() {
        return panelWidthPixels;
    }

    protected int getPanelHeightPixels() {
        return panelHeightPixels;
    }

    protected int getPanelLeft() {
        return (this.width - panelWidthPixels) / 2;
    }

    protected int getPanelTop() {
        return (this.height - panelHeightPixels) / 2;
    }

    protected List<TabContent> getTabs() {
        return List.of();
    }

    protected OptionalInt getTabWidthPixels() {
        return OptionalInt.empty();
    }

    protected int getSelectedTabIndex() {
        return selectedTabIndex.get();
    }

    protected void onTabSelected(int index) {
    }

    @Override
    protected final void init() {
        List<TabContent> tabs = getTabs();
        if (!tabs.isEmpty()) {
            mountTabs(tabs);
        }
        Panel panel = new Panel(getTheme().panel(), FillKind.PARCHMENT);
        fillPanel(panel);
        ComponentTree tree = new ComponentTree(panel);
        tree.setSize(panelWidthPixels, panelHeightPixels);
        tree.setPosition(getPanelLeft(), getPanelTop());
        tree.visitWidgets(this::addRenderableWidget);
    }

    protected abstract void fillPanel(Panel panel);

    @Override
    protected boolean tryPressInventoryKey() {
        if (isTakingTypedKeys()) {
            return false;
        }
        this.onClose();
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void mountTabs(List<TabContent> tabs) {
        TabRow row = new TabRow(getTheme().tabRow(), tabs, selectedTabIndex, getTabWidthPixels());
        row.setOnChange(this::onTabSelected);
        ComponentTree tree = new ComponentTree(row);
        tree.setPosition(getPanelLeft() + TabRow.PANEL_INSET_PIXELS, getPanelTop() + TabRow.PANEL_OVERLAP_PIXELS - tree.getHeight());
        tree.visitWidgets(this::addRenderableWidget);
    }
}
