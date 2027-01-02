package com.ascendiacore.gui.client.bridge;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.ascendiacore.gui.base.component.FrontLayer;
import com.ascendiacore.gui.base.component.GuiComponent;
import com.ascendiacore.gui.base.draw.Canvas;
import com.ascendiacore.gui.base.draw.TextMetrics;
import com.ascendiacore.gui.base.geometry.Size;
import com.ascendiacore.gui.layout.Container;
import com.ascendiacore.gui.widget.textfield.TextField;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public final class ComponentTree implements LayoutElement {
    private final Container root;
    private final List<Mount> mounted;
    private final FrameStart frameStart = new FrameStart();
    private int x;
    private int y;
    private @Nullable Size size;

    public ComponentTree(Container root) {
        this(root, new FrontLayer());
    }

    public ComponentTree(Container root, FrontLayer frontLayer) {
        this.root = root;
        root.useFrontLayer(frontLayer);
        this.mounted = root.getMountedComponents().stream().sorted(Comparator.comparing(GuiComponent::isDrawnInFront)).map(ComponentTree::mount).toList();
    }

    public void setSize(int widthPixels, int heightPixels) {
        this.size = new Size(widthPixels, heightPixels);
    }

    @Override
    public void setX(int x) {
        this.x = x;
    }

    @Override
    public void setY(int y) {
        this.y = y;
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public int getY() {
        return y;
    }

    @Override
    public int getWidth() {
        return getSize().widthPixels();
    }

    @Override
    public int getHeight() {
        return getSize().heightPixels();
    }

    @Override
    public void visitWidgets(Consumer<AbstractWidget> widgetVisitor) {
        widgetVisitor.accept(frameStart);
        mounted.forEach(mount -> widgetVisitor.accept(mount.widget()));
    }

    public Optional<AbstractWidget> findTabStop(GuiComponent part) {
        return part.findTabStop().flatMap(tabStop -> mounted.stream()
                .filter(mount -> mount.component().equals(tabStop))
                .map(Mount::widget)
                .findFirst());
    }

    public static AbstractWidget toWidget(GuiComponent component) {
        return mount(component).widget();
    }

    private static Mount mount(GuiComponent component) {
        if (component instanceof TextField field) {
            TextFieldWidget widget = new TextFieldWidget(field);
            return new Mount(component, widget, widget::followComponent);
        }
        ComponentWidget widget = new ComponentWidget(component);
        return new Mount(component, widget, widget::followComponent);
    }

    private void arrange() {
        Size bounds = getSize();
        root.setPosition(x, y);
        root.setSize(bounds.widthPixels(), bounds.heightPixels());
        root.layout(getMetrics());
        mounted.forEach(mount -> mount.follow().run());
    }

    private Size getSize() {
        return size != null ? size : root.naturalSize(getMetrics());
    }

    private static TextMetrics getMetrics() {
        return new GameTextMetrics(Minecraft.getInstance().font);
    }

    private record Mount(GuiComponent component, AbstractWidget widget, Runnable follow) {
    }

    private final class FrameStart extends GameWidget {
        private FrameStart() {
            super(0, 0, 0, 0, Component.empty());
        }

        @Override
        public boolean isActive() {
            return false;
        }

        @Override
        protected boolean isNarrated() {
            return false;
        }

        @Override
        protected void drawComponent(Canvas canvas, int pointerX, int pointerY) {
            arrange();
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
        }
    }
}
