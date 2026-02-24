package eidetic.modid;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class EideticCommand {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("eidetic")
                .executes(context -> {
                    Minecraft.getInstance().execute(() -> {
                        // Launch the new fake chest GUI!
                        EideticChestScreen.open();
                    });
                    return 1;
                })
                .then(ClientCommandManager.literal("clear")
                    .executes(context -> {
                        EideticMemory.activeSearchTarget = "";
                        context.getSource().sendFeedback(Component.literal("Search cleared."));
                        return 1;
                    })
                )
            );
        });
    }
}