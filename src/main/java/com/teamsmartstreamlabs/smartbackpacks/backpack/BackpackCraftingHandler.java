package com.teamsmartstreamlabs.smartbackpacks.backpack;

import com.teamsmartstreamlabs.smartbackpacks.item.BackpackItem;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

public final class BackpackCraftingHandler {
    private BackpackCraftingHandler() {
    }

    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack craftedStack = event.getCrafting();
        if (!(craftedStack.getItem() instanceof BackpackItem craftedBackpack)) {
            return;
        }

        ItemStack sourceBackpack = findBackpackIngredient(event.getInventory(), craftedBackpack.getTier());
        if (sourceBackpack.isEmpty()) {
            return;
        }

        BackpackItem.copyStorageAndAppearance(sourceBackpack, craftedStack);
    }

    private static ItemStack findBackpackIngredient(Container container, BackpackTier resultTier) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (!(stack.getItem() instanceof BackpackItem backpackItem)) {
                continue;
            }

            if (backpackItem.getTier() != resultTier) {
                return stack;
            }
        }

        return ItemStack.EMPTY;
    }
}
