package com.ascendiacore.gui.client;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.component.FrontLayer;
import com.ascendiacore.gui.base.component.GuiComponent;
import com.ascendiacore.gui.base.geometry.GuiScale;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.base.input.KeyInput;
import com.ascendiacore.gui.base.property.Value;
import com.ascendiacore.gui.client.bridge.ComponentTree;
import com.ascendiacore.gui.client.bridge.GameScreen;
import com.ascendiacore.gui.layout.Container;
import com.ascendiacore.gui.theme.Theme;
import com.ascendiacore.gui.theme.Themes;
import com.ascendiacore.gui.widget.tabrow.TabRow;
import com.ascendiacore.gui.widget.tabrow.model.TabContent;
import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public abstract class WindowScreen extends GameScreen {
    private final String themeId;
    private final int windowWidthPixels;
    private final int windowHeightPixels;
    private final Value<Integer> selectedTabIndex = Value.of(0);
    private FrontLayer frontLayer = new FrontLayer();
    private @Nullable ComponentTree window;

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

    protected Optional<Size> getNeededRoom() {
        return Optional.empty();
    }

    @Override
    public void added() {
        applyOwnGuiScale();
        super.added();
    }

    @Override
    public void removed() {
        super.removed();
        if (getNeededRoom().isPresent()) {
            getGameWindow().setGuiScale(getPlayerGuiScale());
        }
    }

    @Override
    protected void repositionElements() {
        if (applyOwnGuiScale()) {
            this.width = getGameWindow().getGuiScaledWidth();
            this.height = getGameWindow().getGuiScaledHeight();
        }
        super.repositionElements();
    }

    @Override
    protected final void init() {
        frontLayer = new FrontLayer();
        List<TabContent> tabs = getTabs();
        if (!tabs.isEmpty()) {
            mountTabs(tabs);
        }
        ComponentTree tree = new ComponentTree(createWindow(), frontLayer);
        tree.setSize(windowWidthPixels, windowHeightPixels);
        tree.setPosition(getWindowLeft(), getWindowTop());
        tree.visitWidgets(this::addRenderableWidget);
        window = tree;
    }

    protected abstract Container createWindow();

    protected @Nullable GuiComponent getInitialFocus() {
        return null;
    }

    @Override
    protected void setInitialFocus() {
        GuiComponent part = getInitialFocus();
        if (window == null || part == null) {
            super.setInitialFocus();
            return;
        }
        window.findTabStop(part).ifPresentOrElse(this::setInitialFocus, super::setInitialFocus);
    }

    protected final boolean isMenuOpen() {
        return frontLayer.isOpen();
    }

    @Override
    protected final boolean tryPressFrontKey(KeyInput input) {
        return frontLayer.tryPressKey(input);
    }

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

    private boolean applyOwnGuiScale() {
        Optional<Size> room = getNeededRoom();
        room.ifPresent(needed -> {
            Window gameWindow = getGameWindow();
            Size display = new Size(gameWindow.getWidth(), gameWindow.getHeight());
            gameWindow.setGuiScale(GuiScale.toScaleWithRoom(display, needed, getPlayerGuiScale(), Minecraft.getInstance().isEnforceUnicode()));
        });
        return room.isPresent();
    }

    private static int getPlayerGuiScale() {
        Minecraft game = Minecraft.getInstance();
        return game.getWindow().calculateScale(game.options.guiScale().get(), game.isEnforceUnicode());
    }

    private static Window getGameWindow() {
        return Minecraft.getInstance().getWindow();
    }

    private void mountTabs(List<TabContent> tabs) {
        TabRow row = new TabRow(getTheme().tabRow(), tabs, selectedTabIndex, getTabWidthPixels());
        row.setOnChange(this::onTabSelected);
        ComponentTree tree = new ComponentTree(row, frontLayer);
        tree.setPosition(getWindowLeft() + TabRow.PANEL_INSET_PIXELS, getWindowTop() + TabRow.PANEL_OVERLAP_PIXELS - tree.getHeight());
        tree.visitWidgets(this::addRenderableWidget);
    }
}
