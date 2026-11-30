package com.ascendiacore.client;

import com.ascendiacore.AscendiaCore;
import com.ascendiacore.client.gui.theme.ThemeReloadListener;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

@EventBusSubscriber(modid = AscendiaCore.MODID, value = Dist.CLIENT)
public final class AscendiaClient {

    @SubscribeEvent
    static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new ThemeReloadListener());
    }

    private AscendiaClient() {
    }
}
