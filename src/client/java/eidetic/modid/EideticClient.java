package eidetic.modid;

import net.fabricmc.api.ClientModInitializer;

public class EideticClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EideticTracker.register();
        EideticCommand.register();
        EideticRenderer.register();
    }
}