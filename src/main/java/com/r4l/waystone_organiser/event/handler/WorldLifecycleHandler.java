package com.r4l.waystone_organiser.event.handler;

import com.r4l.waystone_organiser.storage.FolderManager;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

public class WorldLifecycleHandler {

    @SubscribeEvent
    public void onClientConnected(FMLNetworkEvent.ClientConnectedToServerEvent event) {
        final boolean isLocal = event.isLocal();
        final String remoteAddress = (event.getManager().getRemoteAddress() != null)
            ? event.getManager().getRemoteAddress().toString()
            : null;

        Minecraft.getMinecraft().addScheduledTask(() ->
            FolderManager.getInstance().loadForCurrentWorld(isLocal, remoteAddress)
        );
    }

    @SubscribeEvent
    public void onClientDisconnected(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        // Called directly (synchronized) so saves still flush cleanly on game window close
        FolderManager.getInstance().saveAndUnload();
    }
}