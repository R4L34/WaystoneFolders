package com.r4l.waystone_organiser.proxy;

import com.r4l.waystone_organiser.event.handler.BackBtnHandler;
import com.r4l.waystone_organiser.event.handler.WaystoneHandler;
import com.r4l.waystone_organiser.event.handler.WorldLifecycleHandler;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        MinecraftForge.EVENT_BUS.register(new WaystoneHandler());
        MinecraftForge.EVENT_BUS.register(new BackBtnHandler());
        MinecraftForge.EVENT_BUS.register(new WorldLifecycleHandler());
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
    }
}