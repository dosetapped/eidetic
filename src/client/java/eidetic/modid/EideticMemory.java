package eidetic.modid;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EideticMemory {

    public static final Map<BlockPos, List<ItemStack>> CHEST_CONTENTS = new HashMap<>();
    
    public static BlockPos lastInteractionPos = null;
    
    public static String activeSearchTarget = "";

    public static void saveChestContents(BlockPos pos, List<ItemStack> items) {
        if (pos == null) return;
        
        List<ItemStack> copy = new ArrayList<>();
        for (ItemStack item : items) {
            if (!item.isEmpty()) {
                copy.add(item.copy());
            }
        }
        CHEST_CONTENTS.put(pos, copy);
    }

    public static List<BlockPos> findChestsWithItem(String itemName) {
        List<BlockPos> foundLocations = new ArrayList<>();
        String searchTarget = itemName.toLowerCase().replace("minecraft:", "");

        for (Map.Entry<BlockPos, List<ItemStack>> entry : CHEST_CONTENTS.entrySet()) {
            for (ItemStack stack : entry.getValue()) {
                String stackName = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
                if (stackName.contains(searchTarget)) {
                    foundLocations.add(entry.getKey());
                    break;
                }
            }
        }
        return foundLocations;
    }
    
    public static void clearMemory() {
        CHEST_CONTENTS.clear();
    }
}