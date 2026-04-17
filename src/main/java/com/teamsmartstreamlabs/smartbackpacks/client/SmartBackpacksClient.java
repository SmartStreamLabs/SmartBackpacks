package com.teamsmartstreamlabs.smartbackpacks.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.teamsmartstreamlabs.smartbackpacks.SmartBackpacks;
import com.teamsmartstreamlabs.smartbackpacks.block.BackpackBlock;
import com.teamsmartstreamlabs.smartbackpacks.client.render.BackpackRenderLayer;
import com.teamsmartstreamlabs.smartbackpacks.client.screen.AutoFeedUpgradeScreen;
import com.teamsmartstreamlabs.smartbackpacks.client.screen.BackpackScreen;
import com.teamsmartstreamlabs.smartbackpacks.client.screen.CapacitorUpgradeScreen;
import com.teamsmartstreamlabs.smartbackpacks.client.screen.FluidStorageUpgradeScreen;
import com.teamsmartstreamlabs.smartbackpacks.client.screen.FluidTransferUpgradeScreen;
import com.teamsmartstreamlabs.smartbackpacks.client.screen.JukeboxUpgradeScreen;
import com.teamsmartstreamlabs.smartbackpacks.client.screen.MagnetUpgradeScreen;
import com.teamsmartstreamlabs.smartbackpacks.client.screen.SurvivalAssistUpgradeScreen;
import com.teamsmartstreamlabs.smartbackpacks.client.screen.XpTransferUpgradeScreen;
import com.teamsmartstreamlabs.smartbackpacks.item.BackpackItem;
import com.teamsmartstreamlabs.smartbackpacks.network.ModPayloads;
import com.teamsmartstreamlabs.smartbackpacks.network.OpenWornBackpackPayload;
import com.teamsmartstreamlabs.smartbackpacks.network.PickupPlacedBackpackPayload;
import com.teamsmartstreamlabs.smartbackpacks.network.PlaceHeldBackpackPayload;
import com.teamsmartstreamlabs.smartbackpacks.network.RequestAutoToolSwapPayload;
import com.teamsmartstreamlabs.smartbackpacks.registry.ModMenuTypes;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.FurnaceScreen;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public final class SmartBackpacksClient {
    private static final String KEY_CATEGORY = "key.categories.smartbackpacks";
    private static final KeyMapping OPEN_WORN_BACKPACK = new KeyMapping("key.smartbackpacks.open_backpack", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, KEY_CATEGORY);
    private static final KeyMapping MANUAL_AUTO_TOOL_SWAP = new KeyMapping("key.smartbackpacks.auto_tool_swap", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, KEY_CATEGORY);
    private static SoundInstance portableJukeboxSound;

    private SmartBackpacksClient() {
    }

    public static void init(IEventBus modEventBus) {
        ModPayloads.registerClient();
        modEventBus.addListener(SmartBackpacksClient::onClientSetup);
        modEventBus.addListener(SmartBackpacksClient::addLayers);
        modEventBus.addListener(SmartBackpacksClient::registerKeyMappings);
        MinecraftForge.EVENT_BUS.addListener(SmartBackpacksClient::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(SmartBackpacksClient::onMouseButton);
        SmartBackpacks.LOGGER.info("Initializing {} Forge client bootstrap", SmartBackpacks.MOD_ID);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenuTypes.BACKPACK.get(), BackpackScreen::new);
            MenuScreens.register(ModMenuTypes.MAGNET_UPGRADE.get(), MagnetUpgradeScreen::new);
            MenuScreens.register(ModMenuTypes.AUTO_FEED_UPGRADE.get(), AutoFeedUpgradeScreen::new);
            MenuScreens.register(ModMenuTypes.SURVIVAL_ASSIST_UPGRADE.get(), SurvivalAssistUpgradeScreen::new);
            MenuScreens.register(ModMenuTypes.FLUID_STORAGE_UPGRADE.get(), FluidStorageUpgradeScreen::new);
            MenuScreens.register(ModMenuTypes.FLUID_TRANSFER_UPGRADE.get(), FluidTransferUpgradeScreen::new);
            MenuScreens.register(ModMenuTypes.CAPACITOR_UPGRADE.get(), CapacitorUpgradeScreen::new);
            MenuScreens.register(ModMenuTypes.JUKEBOX_UPGRADE.get(), JukeboxUpgradeScreen::new);
            MenuScreens.register(ModMenuTypes.AUTO_SMELTING_UPGRADE.get(), FurnaceScreen::new);
            MenuScreens.register(ModMenuTypes.XP_TRANSFER_UPGRADE.get(), XpTransferUpgradeScreen::new);
        });
    }

    private static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new BackpackRenderLayer(renderer));
            }
        }
    }

    private static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_WORN_BACKPACK);
        event.register(MANUAL_AUTO_TOOL_SWAP);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null) {
            return;
        }

        while (OPEN_WORN_BACKPACK.consumeClick()) {
            PacketDistributor.sendToServer(OpenWornBackpackPayload.INSTANCE);
        }

        while (MANUAL_AUTO_TOOL_SWAP.consumeClick()) {
            if (minecraft.hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getType() == HitResult.Type.BLOCK) {
                PacketDistributor.sendToServer(new RequestAutoToolSwapPayload(blockHitResult.getBlockPos(), true));
            }
        }
    }

    private static void onMouseButton(InputEvent.MouseButton event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null || event.getAction() != InputConstants.PRESS) {
            return;
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT
                && !minecraft.player.isShiftKeyDown()
                && minecraft.hitResult instanceof BlockHitResult blockHitResult
                && blockHitResult.getType() == HitResult.Type.BLOCK) {
            PacketDistributor.sendToServer(new RequestAutoToolSwapPayload(blockHitResult.getBlockPos(), false));
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT
                && minecraft.player.isShiftKeyDown()
                && !minecraft.player.isCreative()
                && minecraft.hitResult instanceof BlockHitResult blockHitResult
                && blockHitResult.getType() == HitResult.Type.BLOCK
                && minecraft.level != null
                && minecraft.level.getBlockState(blockHitResult.getBlockPos()).getBlock() instanceof BackpackBlock) {
            PacketDistributor.sendToServer(new PickupPlacedBackpackPayload(blockHitResult.getBlockPos()));
            event.setCanceled(true);
            return;
        }

        if (event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT
                && minecraft.player.isShiftKeyDown()
                && minecraft.player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof BackpackItem
                && minecraft.hitResult instanceof BlockHitResult blockHitResult
                && blockHitResult.getType() == HitResult.Type.BLOCK) {
            PacketDistributor.sendToServer(new PlaceHeldBackpackPayload(blockHitResult.getBlockPos(), blockHitResult.getDirection()));
            event.setCanceled(true);
        }
    }

    public static void playPortableJukebox(ItemStack disc, Vec3 pos) {
        Minecraft minecraft = Minecraft.getInstance();
        stopPortableJukebox();
        if (minecraft.level == null) {
            return;
        }

        if (disc.getItem() instanceof RecordItem recordItem) {
            portableJukeboxSound = SimpleSoundInstance.forRecord(recordItem.getSound(), pos);
            minecraft.getSoundManager().play(portableJukeboxSound);
        }
    }

    public static void stopPortableJukebox() {
        Minecraft minecraft = Minecraft.getInstance();
        if (portableJukeboxSound != null) {
            minecraft.getSoundManager().stop(portableJukeboxSound);
        }
        portableJukeboxSound = null;
    }
}
