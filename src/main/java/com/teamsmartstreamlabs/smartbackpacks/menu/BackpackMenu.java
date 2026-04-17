package com.teamsmartstreamlabs.smartbackpacks.menu;

import java.util.function.Predicate;

import com.teamsmartstreamlabs.smartbackpacks.SmartBackpacksConfig;
import com.teamsmartstreamlabs.smartbackpacks.backpack.BackpackAccess;
import com.teamsmartstreamlabs.smartbackpacks.backpack.OpenBackpackTracker;
import com.teamsmartstreamlabs.smartbackpacks.backpack.BackpackStackData;
import com.teamsmartstreamlabs.smartbackpacks.backpack.BackpackTier;
import com.teamsmartstreamlabs.smartbackpacks.blockentity.PlacedBackpackBlockEntity;
import com.teamsmartstreamlabs.smartbackpacks.fabric.data.ItemStackCompat;
import com.teamsmartstreamlabs.smartbackpacks.inventory.BackpackInventory;
import com.teamsmartstreamlabs.smartbackpacks.inventory.BackpackSortMode;
import com.teamsmartstreamlabs.smartbackpacks.item.BackpackItem;
import com.teamsmartstreamlabs.smartbackpacks.inventory.BackpackUpgradeInventory;
import com.teamsmartstreamlabs.smartbackpacks.item.AutoToolUpgradeItem;
import com.teamsmartstreamlabs.smartbackpacks.item.BackpackUpgradeItem;
import com.teamsmartstreamlabs.smartbackpacks.item.FilterUpgradeItem;
import com.teamsmartstreamlabs.smartbackpacks.item.HopperUpgradeItem;
import com.teamsmartstreamlabs.smartbackpacks.item.JukeboxUpgradeItem;
import com.teamsmartstreamlabs.smartbackpacks.item.MagnetUpgradeItem;
import com.teamsmartstreamlabs.smartbackpacks.item.PickupUpgradeItem;
import com.teamsmartstreamlabs.smartbackpacks.registry.ModMenuTypes;
import com.teamsmartstreamlabs.smartbackpacks.registry.ModDataComponents;
import com.teamsmartstreamlabs.smartbackpacks.upgrade.HopperUpgradeData;
import com.teamsmartstreamlabs.smartbackpacks.upgrade.MagnetUpgradeData;
import com.teamsmartstreamlabs.smartbackpacks.upgrade.PickupUpgradeData;
import com.teamsmartstreamlabs.smartbackpacks.upgrade.FilterUpgradeData;
import com.teamsmartstreamlabs.smartbackpacks.upgrade.AutoToolUpgradeData;

import com.teamsmartstreamlabs.smartbackpacks.compat.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class BackpackMenu extends AbstractContainerMenu {
    private static final int MAX_VISIBLE_BACKPACK_ROWS = 6;
    private static final int UPGRADE_SLOT_COUNT = BackpackUpgradeInventory.UPGRADE_SLOT_COUNT;
    private static final int UPGRADE_PANEL_WIDTH = 26;

    private final BackpackAccess access;
    private final BackpackInventory backpackInventory;
    private final BackpackUpgradeInventory backpackUpgradeInventory;
    private final BackpackTier tier;
    private final int lockedInventorySlot;
    private final int visibleBackpackRows;
    private final int visibleBackpackSlotCount;
    private BackpackSortMode sortMode = BackpackSortMode.MOD;
    private int firstVisibleRow;

    public BackpackMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, playerInventory, BackpackAccess.fromNetwork(playerInventory.player, buffer));
    }

    public BackpackMenu(int containerId, Inventory playerInventory, BackpackAccess access) {
        super(ModMenuTypes.BACKPACK.get(), containerId);
        this.access = access;
        this.tier = access.tier();
        this.lockedInventorySlot = access.getLockedInventorySlot();
        this.visibleBackpackRows = Math.min(this.tier.getRowCount(), MAX_VISIBLE_BACKPACK_ROWS);
        this.visibleBackpackSlotCount = this.visibleBackpackRows * 9;
        this.backpackInventory = new BackpackInventory(playerInventory.player, access, access.tier());
        this.backpackUpgradeInventory = new BackpackUpgradeInventory(playerInventory.player, access);

        this.addBackpackSlots();
        this.addUpgradeSlots();
        this.addPlayerInventory(playerInventory);

        if (!playerInventory.player.level().isClientSide()) {
            OpenBackpackTracker.markOpen(playerInventory.player, access);
        }
        this.getPlacedBackpackBlockEntity(playerInventory.player).ifPresent(PlacedBackpackBlockEntity::startOpen);
    }

    private void addBackpackSlots() {
        for (int slot = 0; slot < this.visibleBackpackSlotCount; slot++) {
            int visibleRow = slot / 9;
            int column = slot % 9;
            this.addSlot(new BackpackSlot(this.backpackInventory, slot, visibleRow, column));
        }
    }

    private void addPlayerInventory(Inventory playerInventory) {
        int playerInventoryY = 50 + this.visibleBackpackRows * 18;

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                int index = column + row * 9 + 9;
                this.addSlot(new PlayerInventorySlot(playerInventory, index, UPGRADE_PANEL_WIDTH + 8 + column * 18, playerInventoryY + row * 18, this.lockedInventorySlot));
            }
        }

        for (int column = 0; column < 9; column++) {
            this.addSlot(new PlayerInventorySlot(playerInventory, column, UPGRADE_PANEL_WIDTH + 8 + column * 18, playerInventoryY + 58, this.lockedInventorySlot));
        }
    }

    public BackpackTier getTier() {
        return this.tier;
    }

    public BackpackAccess getAccess() {
        return this.access;
    }

    public BackpackSortMode getSortMode() {
        return this.sortMode;
    }

    public int getVisibleBackpackRows() {
        return this.visibleBackpackRows;
    }

    public int getPageCount() {
        return Math.max(1, this.getMaxScrollRowOffset() + 1);
    }

    public int getCurrentPage() {
        return this.firstVisibleRow;
    }

    public int getRowsOnCurrentPage() {
        return this.visibleBackpackRows;
    }

    public int getColumnsInLastRowOnCurrentPage() {
        return 9;
    }

    public void scrollPage(int delta) {
        this.scrollRows(delta);
    }

    public int getTotalBackpackRows() {
        return this.tier.getRowCount();
    }

    public int getFirstVisibleRow() {
        return this.firstVisibleRow;
    }

    public int getMaxScrollRowOffset() {
        return Math.max(0, this.tier.getRowCount() - this.visibleBackpackRows);
    }

    public boolean canScroll() {
        return this.getMaxScrollRowOffset() > 0;
    }

    public void scrollRows(int delta) {
        this.setFirstVisibleRow(this.firstVisibleRow + delta);
    }

    public void setFirstVisibleRow(int rowOffset) {
        int clamped = Mth.clamp(rowOffset, 0, this.getMaxScrollRowOffset());
        this.firstVisibleRow = clamped;
    }

    public float getScrollProgress() {
        int maxOffset = this.getMaxScrollRowOffset();
        if (maxOffset <= 0) {
            return 0.0F;
        }
        return this.firstVisibleRow / (float) maxOffset;
    }

    public int getBackpackSlotCount() {
        return this.visibleBackpackSlotCount;
    }

    public int getUpgradeSlotCount() {
        return UPGRADE_SLOT_COUNT;
    }

    public ItemStack getUpgradeStack(int upgradeSlot) {
        return upgradeSlot >= 0 && upgradeSlot < UPGRADE_SLOT_COUNT ? this.backpackUpgradeInventory.getItem(upgradeSlot) : ItemStack.EMPTY;
    }

    public boolean isUpgradeEnabled(int upgradeSlot) {
        ItemStack stack = this.getUpgradeStack(upgradeSlot);
        if (stack.getItem() instanceof MagnetUpgradeItem) {
            return ItemStackCompat.getOrDefault(stack, ModDataComponents.MAGNET_UPGRADE_DATA.get(), MagnetUpgradeData.DEFAULT).enabled();
        }
        if (stack.getItem() instanceof PickupUpgradeItem) {
            return ItemStackCompat.getOrDefault(stack, ModDataComponents.PICKUP_UPGRADE_DATA.get(), PickupUpgradeData.DEFAULT).enabled();
        }
        if (stack.getItem() instanceof HopperUpgradeItem) {
            return ItemStackCompat.getOrDefault(stack, ModDataComponents.HOPPER_UPGRADE_DATA.get(), HopperUpgradeData.DEFAULT).enabled();
        }
        if (stack.getItem() instanceof FilterUpgradeItem) {
            return ItemStackCompat.getOrDefault(stack, ModDataComponents.FILTER_UPGRADE_DATA.get(), FilterUpgradeData.DEFAULT).enabled();
        }
        if (stack.getItem() instanceof AutoToolUpgradeItem) {
            return ItemStackCompat.getOrDefault(stack, ModDataComponents.AUTO_TOOL_UPGRADE_DATA.get(), AutoToolUpgradeData.DEFAULT).enabled();
        }
        return true;
    }

    public void toggleUpgradeEnabled(int upgradeSlot) {
        ItemStack stack = this.getUpgradeStack(upgradeSlot);
        if (stack.getItem() instanceof MagnetUpgradeItem) {
            MagnetUpgradeData data = ItemStackCompat.getOrDefault(stack, ModDataComponents.MAGNET_UPGRADE_DATA.get(), MagnetUpgradeData.DEFAULT);
            ItemStackCompat.set(stack, ModDataComponents.MAGNET_UPGRADE_DATA.get(),
                    new MagnetUpgradeData(!data.enabled(), data.allowlist(), data.itemFilters(), data.modFilters(), data.tagFilters(),
                            data.selectedInputType(), data.matchNbt(), data.matchDamage(), data.matchBackpackContentsOnly(), data.blockModdedItems()));
            this.backpackUpgradeInventory.setItem(upgradeSlot, stack);
            this.broadcastChanges();
            return;
        }

        if (stack.getItem() instanceof PickupUpgradeItem) {
            PickupUpgradeData data = ItemStackCompat.getOrDefault(stack, ModDataComponents.PICKUP_UPGRADE_DATA.get(), PickupUpgradeData.DEFAULT);
            ItemStackCompat.set(stack, ModDataComponents.PICKUP_UPGRADE_DATA.get(),
                    new PickupUpgradeData(!data.enabled(), data.allowlist(), data.itemFilters(), data.modFilters(), data.tagFilters(), data.blockModdedItems()));
            this.backpackUpgradeInventory.setItem(upgradeSlot, stack);
            this.broadcastChanges();
            return;
        }

        if (stack.getItem() instanceof HopperUpgradeItem) {
            HopperUpgradeData data = ItemStackCompat.getOrDefault(stack, ModDataComponents.HOPPER_UPGRADE_DATA.get(), HopperUpgradeData.DEFAULT);
            ItemStackCompat.set(stack, ModDataComponents.HOPPER_UPGRADE_DATA.get(),
                    new HopperUpgradeData(!data.enabled(), data.allowlist(), data.itemFilters(), data.modFilters(), data.tagFilters(), data.blockModdedItems()));
            this.backpackUpgradeInventory.setItem(upgradeSlot, stack);
            this.broadcastChanges();
            return;
        }

        if (stack.getItem() instanceof FilterUpgradeItem) {
            FilterUpgradeData data = ItemStackCompat.getOrDefault(stack, ModDataComponents.FILTER_UPGRADE_DATA.get(), FilterUpgradeData.DEFAULT);
            ItemStackCompat.set(stack, ModDataComponents.FILTER_UPGRADE_DATA.get(),
                    new FilterUpgradeData(!data.enabled(), data.allowlist(), data.itemFilters(), data.modFilters(), data.tagFilters(),
                            data.selectedInputType(), data.matchNbt(), data.matchDamage(), data.blockModdedItems()));
            this.backpackUpgradeInventory.setItem(upgradeSlot, stack);
            this.broadcastChanges();
            return;
        }

        if (stack.getItem() instanceof AutoToolUpgradeItem) {
            AutoToolUpgradeData data = ItemStackCompat.getOrDefault(stack, ModDataComponents.AUTO_TOOL_UPGRADE_DATA.get(), AutoToolUpgradeData.DEFAULT);
            ItemStackCompat.set(stack, ModDataComponents.AUTO_TOOL_UPGRADE_DATA.get(),
                    new AutoToolUpgradeData(!data.enabled(), data.allowlist(), data.itemFilters(), data.modFilters(), data.tagFilters(),
                            data.selectedInputType(), data.matchNbt(), data.matchDamage(), data.blockModdedItems()));
            this.backpackUpgradeInventory.setItem(upgradeSlot, stack);
            this.broadcastChanges();
        }
    }

    public boolean handleInstalledUpgradeRightClick(net.minecraft.server.level.ServerPlayer player, int upgradeSlot) {
        if (upgradeSlot < 0 || upgradeSlot >= UPGRADE_SLOT_COUNT) {
            return false;
        }

        ItemStack stack = this.getUpgradeStack(upgradeSlot);
        return stack.getItem() instanceof BackpackUpgradeItem upgradeItem
                && upgradeItem.onInstalledRightClicked(player, this.access, upgradeSlot, stack);
    }

    public void sortContents(BackpackSortMode sortMode) {
        this.sortMode = sortMode;
        this.backpackInventory.sortContents(sortMode);
        this.broadcastChanges();
    }

    public void applyClientSearchFilter(Predicate<ItemStack> filter) {
        for (int index = 0; index < this.getBackpackSlotCount(); index++) {
            if (this.slots.get(index) instanceof BackpackSlot backpackSlot) {
                backpackSlot.setVisible(filter.test(backpackSlot.getItem()));
            }
        }
    }

    public int getImageHeight() {
        return 132 + this.visibleBackpackRows * 18;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.backpackInventory.stillValid(player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.backpackInventory.saveToStack();
        if (!player.level().isClientSide()) {
            OpenBackpackTracker.markClosed(player, this.access);
        }
        this.getPlacedBackpackBlockEntity(player).ifPresent(PlacedBackpackBlockEntity::stopOpen);
        if (!player.level().isClientSide()) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.7F, 0.9F);
        }
    }

    private java.util.Optional<PlacedBackpackBlockEntity> getPlacedBackpackBlockEntity(Player player) {
        if (this.access.source() != BackpackAccess.Source.BLOCK) {
            return java.util.Optional.empty();
        }

        return java.util.Optional.ofNullable(player.level().getBlockEntity(this.access.blockPos()))
                .filter(PlacedBackpackBlockEntity.class::isInstance)
                .map(PlacedBackpackBlockEntity.class::cast);
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= this.getBackpackSlotCount() && slotId < this.getBackpackSlotCount() + UPGRADE_SLOT_COUNT
                && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer
                && clickType == ClickType.PICKUP
                && button == 1) {
            Slot slot = this.slots.get(slotId);
            if (slot.hasItem()
                    && (this.getCarried().isEmpty() || slot.getItem().getItem() instanceof JukeboxUpgradeItem)
                    && this.handleInstalledUpgradeRightClick(serverPlayer, slotId - this.getBackpackSlotCount())) {
                return;
            }
        }

        // The bound carrier slot stays locked while the menu is open to avoid move/drop dupes.
        if (clickType == ClickType.SWAP && button == this.lockedInventorySlot) {
            return;
        }

        if (slotId >= 0 && slotId < this.slots.size() && this.slots.get(slotId) instanceof PlayerInventorySlot playerSlot && playerSlot.isLocked()) {
            return;
        }

        super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (!sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack sourceCopy = sourceStack.copy();
        int backpackSlots = this.getBackpackSlotCount();
        int upgradeStart = backpackSlots;
        int playerStart = backpackSlots + UPGRADE_SLOT_COUNT;

        if (index < backpackSlots) {
            if (!this.moveItemStackTo(sourceStack, playerStart, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < playerStart) {
            if (!this.moveItemStackTo(sourceStack, playerStart, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (sourceStack.getItem() instanceof BackpackUpgradeItem && this.moveItemStackTo(sourceStack, upgradeStart, playerStart, false)) {
                // Prefer dedicated upgrade slots first.
            } else if (!this.moveItemStackToBackpackStorage(sourceStack)) {
                return ItemStack.EMPTY;
            }
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }

        return sourceCopy;
    }

    private boolean moveItemStackToBackpackStorage(ItemStack sourceStack) {
        if (sourceStack.isEmpty() || !BackpackStackData.isValidStorageItem(this.backpackInventory.getBackpackStack(), sourceStack)) {
            return false;
        }

        int originalCount = sourceStack.getCount();

        for (int slot = 0; slot < this.backpackInventory.getContainerSize() && !sourceStack.isEmpty(); slot++) {
            ItemStack existing = this.backpackInventory.getItem(slot);
            if (existing.isEmpty() || !ItemStackCompat.isSameItemSameComponents(existing, sourceStack)) {
                continue;
            }

            int transfer = Math.min(sourceStack.getCount(), this.backpackInventory.getMaxStackSize(existing) - existing.getCount());
            if (transfer <= 0) {
                continue;
            }

            existing.grow(transfer);
            sourceStack.shrink(transfer);
            this.backpackInventory.setChanged();
        }

        for (int slot = 0; slot < this.backpackInventory.getContainerSize() && !sourceStack.isEmpty(); slot++) {
            if (!this.backpackInventory.getItem(slot).isEmpty()) {
                continue;
            }

            int placed = Math.min(sourceStack.getCount(), this.backpackInventory.getMaxStackSize(sourceStack));
            this.backpackInventory.setItem(slot, sourceStack.copyWithCount(placed));
            sourceStack.shrink(placed);
        }

        return sourceStack.getCount() != originalCount;
    }

    private void addUpgradeSlots() {
        for (int slot = 0; slot < UPGRADE_SLOT_COUNT; slot++) {
            this.addSlot(new UpgradeSlot(this.backpackUpgradeInventory, slot, 8, 18 + slot * 18));
        }
    }

    private class BackpackSlot extends Slot {
        private final int visibleRow;
        private final int column;
        private boolean visible = true;

        BackpackSlot(BackpackInventory inventory, int slot, int visibleRow, int column) {
            super(inventory, slot, UPGRADE_PANEL_WIDTH + 8 + column * 18, 18 + visibleRow * 18);
            this.visibleRow = visibleRow;
            this.column = column;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.hasMappedSlot() && this.mayStore(stack);
        }

        @Override
        public boolean isActive() {
            return this.visible && this.hasMappedSlot();
        }

        void setVisible(boolean visible) {
            this.visible = visible;
        }

        @Override
        public int getContainerSlot() {
            return this.getMappedSlot();
        }

        @Override
        public ItemStack getItem() {
            return this.hasMappedSlot() ? BackpackMenu.this.backpackInventory.getItem(this.getMappedSlot()) : ItemStack.EMPTY;
        }

        @Override
        public boolean hasItem() {
            return !this.getItem().isEmpty();
        }

        @Override
        public void set(ItemStack stack) {
            if (this.hasMappedSlot()) {
                BackpackMenu.this.backpackInventory.setItem(this.getMappedSlot(), stack);
                this.setChanged();
            }
        }

        @Override
        public ItemStack remove(int amount) {
            return this.hasMappedSlot() ? BackpackMenu.this.backpackInventory.removeItem(this.getMappedSlot(), amount) : ItemStack.EMPTY;
        }

        @Override
        public boolean mayPickup(Player player) {
            return this.hasMappedSlot() && super.mayPickup(player);
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return BackpackMenu.this.backpackInventory.getMaxStackSize(stack);
        }

        @Override
        public int getMaxStackSize() {
            return BackpackMenu.this.backpackInventory.getMaxStackSize();
        }

        private boolean mayStore(ItemStack stack) {
            if (stack.getItem() instanceof BackpackUpgradeItem) {
                return false;
            }
            return BackpackStackData.isValidStorageItem(BackpackMenu.this.backpackInventory.getBackpackStack(), stack);
        }

        private boolean hasMappedSlot() {
            return this.getMappedSlot() < BackpackMenu.this.tier.getSlotCount();
        }

        private int getMappedSlot() {
            return (BackpackMenu.this.firstVisibleRow + this.visibleRow) * 9 + this.column;
        }
    }

    private static class UpgradeSlot extends Slot {
        UpgradeSlot(BackpackUpgradeInventory inventory, int slot, int x, int y) {
            super(inventory, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.getItem() instanceof BackpackUpgradeItem;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    private static class PlayerInventorySlot extends Slot {
        private final int lockedInventorySlot;

        PlayerInventorySlot(Inventory inventory, int slot, int x, int y, int lockedInventorySlot) {
            super(inventory, slot, x, y);
            this.lockedInventorySlot = lockedInventorySlot;
        }

        boolean isLocked() {
            return this.getContainerSlot() == this.lockedInventorySlot;
        }

        @Override
        public boolean mayPickup(Player player) {
            return !this.isLocked() && super.mayPickup(player);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return !this.isLocked() && super.mayPlace(stack);
        }
    }
}

