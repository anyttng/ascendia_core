package com.ascendiacore.client.gui.theme;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

public final class FabricThemeReloadListener implements IdentifiableResourceReloadListener {
    private final ThemeReloadListener themes = new ThemeReloadListener();

    @Override
    public ResourceLocation getFabricId() {
        return ThemeReloadListener.ID;
    }

    @Override
    public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager manager,
            ProfilerFiller preparationsProfiler, ProfilerFiller reloadProfiler, Executor backgroundExecutor,
            Executor gameExecutor) {
        return themes.reload(barrier, manager, preparationsProfiler, reloadProfiler, backgroundExecutor, gameExecutor);
    }
}
