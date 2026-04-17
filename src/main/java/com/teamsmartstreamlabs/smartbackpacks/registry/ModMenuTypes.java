package com.teamsmartstreamlabs.smartbackpacks.registry;

import com.teamsmartstreamlabs.smartbackpacks.SmartBackpacks;
import com.teamsmartstreamlabs.smartbackpacks.menu.BackpackMenu;
import com.teamsmartstreamlabs.smartbackpacks.menu.AutoFeedUpgradeMenu;
import com.teamsmartstreamlabs.smartbackpacks.menu.CapacitorUpgradeMenu;
import com.teamsmartstreamlabs.smartbackpacks.menu.FluidStorageUpgradeMenu;
import com.teamsmartstreamlabs.smartbackpacks.menu.FluidTransferUpgradeMenu;
import com.teamsmartstreamlabs.smartbackpacks.menu.JukeboxUpgradeMenu;
import com.teamsmartstreamlabs.smartbackpacks.menu.MagnetUpgradeMenu;
import com.teamsmartstreamlabs.smartbackpacks.menu.PortableAutoSmeltingMenu;
import com.teamsmartstreamlabs.smartbackpacks.menu.SurvivalAssistUpgradeMenu;
import com.teamsmartstreamlabs.smartbackpacks.menu.XpTransferUpgradeMenu;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenuTypes {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, SmartBackpacks.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<BackpackMenu>> BACKPACK = MENUS.register("backpack", () -> IMenuTypeExtension.create(BackpackMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<MagnetUpgradeMenu>> MAGNET_UPGRADE =
            MENUS.register("magnet_upgrade", () -> IMenuTypeExtension.create(MagnetUpgradeMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<AutoFeedUpgradeMenu>> AUTO_FEED_UPGRADE =
            MENUS.register("auto_feed_upgrade", () -> IMenuTypeExtension.create(AutoFeedUpgradeMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<SurvivalAssistUpgradeMenu>> SURVIVAL_ASSIST_UPGRADE =
            MENUS.register("survival_assist_upgrade", () -> IMenuTypeExtension.create(SurvivalAssistUpgradeMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<FluidStorageUpgradeMenu>> FLUID_STORAGE_UPGRADE =
            MENUS.register("fluid_storage_upgrade", () -> IMenuTypeExtension.create(FluidStorageUpgradeMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<FluidTransferUpgradeMenu>> FLUID_TRANSFER_UPGRADE =
            MENUS.register("fluid_transfer_upgrade", () -> IMenuTypeExtension.create(FluidTransferUpgradeMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<CapacitorUpgradeMenu>> CAPACITOR_UPGRADE =
            MENUS.register("capacitor_upgrade", () -> IMenuTypeExtension.create(CapacitorUpgradeMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<JukeboxUpgradeMenu>> JUKEBOX_UPGRADE =
            MENUS.register("jukebox_upgrade", () -> IMenuTypeExtension.create(JukeboxUpgradeMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<PortableAutoSmeltingMenu>> AUTO_SMELTING_UPGRADE =
            MENUS.register("auto_smelting_upgrade", () -> IMenuTypeExtension.create(PortableAutoSmeltingMenu::new));
    public static final DeferredHolder<MenuType<?>, MenuType<XpTransferUpgradeMenu>> XP_TRANSFER_UPGRADE =
            MENUS.register("xp_transfer_upgrade", () -> IMenuTypeExtension.create(XpTransferUpgradeMenu::new));

    private ModMenuTypes() {
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
