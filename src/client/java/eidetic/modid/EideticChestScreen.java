package eidetic.modid;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EideticChestScreen extends ContainerScreen {

    private EditBox searchBox;
    private final SimpleContainer fakeInventory;

    public EideticChestScreen(Inventory playerInventory, SimpleContainer fakeInventory) {
        super(new ChestMenu(MenuType.GENERIC_9x6, 0, playerInventory, fakeInventory, 6), playerInventory, Component.literal("Eidetic Search"));
        this.fakeInventory = fakeInventory;
    }

    public static void open() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        Map<Item, Integer> aggregated = new HashMap<>();
        for (List<ItemStack> list : EideticMemory.CHEST_CONTENTS.values()) {
            for (ItemStack stack : list) {
                if (!stack.isEmpty()) {
                    aggregated.put(stack.getItem(), aggregated.getOrDefault(stack.getItem(), 0) + stack.getCount());
                }
            }
        }

        SimpleContainer container = new SimpleContainer(54);
        int slot = 0;
        for (Map.Entry<Item, Integer> entry : aggregated.entrySet()) {
            if (slot >= 54) break; 

            ItemStack displayStack = new ItemStack(entry.getKey());
            displayStack.setCount(entry.getValue()); 
            
            container.setItem(slot, displayStack);
            slot++;
        }

        mc.setScreen(new EideticChestScreen(mc.player.getInventory(), container));
    }

    @Override
    protected void init() {
        super.init();
        
        this.searchBox = new EditBox(this.font, this.leftPos + 8, this.topPos - 22, 160, 16, Component.literal("Search"));
        this.searchBox.setResponder(this::filterItems);
        this.addRenderableWidget(this.searchBox);
        this.setInitialFocus(this.searchBox);
    }

    private void filterItems(String query) {
        String lowerQuery = query.toLowerCase();
        this.fakeInventory.clearContent();
        
        Map<Item, Integer> aggregated = new HashMap<>();
        for (List<ItemStack> list : EideticMemory.CHEST_CONTENTS.values()) {
            for (ItemStack stack : list) {
                if (!stack.isEmpty()) {
                    aggregated.put(stack.getItem(), aggregated.getOrDefault(stack.getItem(), 0) + stack.getCount());
                }
            }
        }
        
        int slot = 0;
        for (Map.Entry<Item, Integer> entry : aggregated.entrySet()) {
            if (slot >= 54) break;
            
            ItemStack stack = new ItemStack(entry.getKey());
            String name = stack.getHoverName().getString().toLowerCase();
            
            if (name.contains(lowerQuery)) {
                stack.setCount(entry.getValue());
                this.fakeInventory.setItem(slot, stack);
                slot++;
            }
        }
    }

    @Override
    protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
        if (slot != null && slotId >= 0 && slotId < 54 && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            String regName = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
            
            EideticMemory.activeSearchTarget = regName;
            
            if (this.minecraft != null && this.minecraft.player != null) {
                // TRUE sets this to show above the XP Bar (Action Bar) instead of in the Chat!
                this.minecraft.player.displayClientMessage(
                    Component.literal("Highlighting: ").append(stack.getHoverName()), 
                    true 
                );
            }
            this.onClose();
        }
    }
}