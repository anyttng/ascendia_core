package com.ascendiacore.client.gui;

import java.util.List;
import java.util.OptionalInt;

import com.ascendiacore.client.gui.bridge.ComponentTree;
import com.ascendiacore.client.gui.bridge.GameScreen;
import com.ascendiacore.gui.base.property.Value;
import com.ascendiacore.gui.layout.Container;
import com.ascendiacore.gui.theme.Theme;
import com.ascendiacore.gui.theme.Themes;
import com.ascendiacore.gui.widget.tabrow.TabRow;
import com.ascendiacore.gui.widget.tabrow.model.TabContent;

import net.minecraft.network.chat.Component;

public abstract class WindowScreen extends GameScreen {
    private final String themeId;
    private final int windowWidthPixels;
    private final int windowHeightPixels;
    private final Value<Integer> selectedTabIndex = Value.of(0);

    protected WindowScreen(Component title, String themeId, int windowWidthPixels, int windowHeightPixels) {
        super(title);
        this.themeId = themeId;
        this.windowWidthPixels = windowWidthPixels;
        this.windowHeightPixels = windowHeightPixels;
    }

    protected Theme getTheme() {
        return Themes.get(themeId);
    }

    protected int getWindowWidthPixels() {
        return windowWidthPixels;
    }

    protected int getWindowHeightPixels() {
        return windowHeightPixels;
    }

    protected int getWindowLeft() {
        return (this.width - windowWidthPixels) / 2;
    }

    protected int getWindowTop() {
        return (this.height - windowHeightPixels) / 2;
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
        ComponentTree tree = new ComponentTree(createWindow());
        tree.setSize(windowWidthPixels, windowHeightPixels);
        tree.setPosition(getWindowLeft(), getWindowTop());
        tree.visitWidgets(this::addRenderableWidget);
    }

    protected abstract Container createWindow();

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
        tree.setPosition(getWindowLeft() + TabRow.PANEL_INSET_PIXELS, getWindowTop() + TabRow.PANEL_OVERLAP_PIXELS - tree.getHeight());
        tree.visitWidgets(this::addRenderableWidget);
    }
}
