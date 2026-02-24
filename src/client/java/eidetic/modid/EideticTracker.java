package eidetic.modid;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;

public class EideticTracker {

    private static boolean wasRealChestOpen = false;

    public static void register() {
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            if (level.isClientSide()) {
                EideticMemory.lastInteractionPos = hitResult.getBlockPos();
            }
            return InteractionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            // Check if a screen is open, and ensure it's a REAL chest (not our fake search GUI)
            boolean isScreenOpen = client.screen instanceof ContainerScreen;
            boolean isRealChestOpen = isScreenOpen && !(client.screen instanceof EideticChestScreen);

            // 1. CLEAR HIGHLIGHT WHEN OPENING A REAL CHEST
            if (isRealChestOpen && !wasRealChestOpen) {
                EideticMemory.activeSearchTarget = ""; // Turns off the ESP instantly
            }

            // 2. SAVE ITEMS WHEN CLOSING A REAL CHEST
            if (wasRealChestOpen && !isRealChestOpen && EideticMemory.lastInteractionPos != null) {
                if (client.player != null && client.player.containerMenu != null) {
                    NonNullList<ItemStack> items = client.player.containerMenu.getItems();
                    EideticMemory.saveChestContents(EideticMemory.lastInteractionPos, items);
                }
            }
            
            wasRealChestOpen = isRealChestOpen;
        });
    }
}