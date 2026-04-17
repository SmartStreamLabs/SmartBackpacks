package com.teamsmartstreamlabs.smartbackpacks;

import net.minecraftforge.common.ForgeConfigSpec;

public final class SmartBackpacksConfig {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue CAN_WEAR_BACKPACK_ON_BACK;
    private static final ForgeConfigSpec.BooleanValue ALLOW_BACKPACK_IN_CURIOS_SLOT;
    private static final ForgeConfigSpec.BooleanValue ALLOW_BACKPACK_IN_BACKPACK;
    private static final ForgeConfigSpec.BooleanValue ALLOW_OTHER_PLAYERS_TO_OPEN_WORN_BACKPACKS;
    private static final ForgeConfigSpec.BooleanValue SHOW_WELCOME_MESSAGE;
    private static final ForgeConfigSpec.IntValue MAGNET_RADIUS;
    private static final ForgeConfigSpec.IntValue ADVANCED_MAGNET_RADIUS;
    private static final TierConfig LEATHER_TIER;
    private static final TierConfig COAL_TIER;
    private static final TierConfig LAPIS_TIER;
    private static final TierConfig REDSTONE_TIER;
    private static final TierConfig QUARTZ_TIER;
    private static final TierConfig COPPER_TIER;
    private static final TierConfig IRON_TIER;
    private static final TierConfig GOLD_TIER;
    private static final TierConfig EMERALD_TIER;
    private static final TierConfig DIAMOND_TIER;
    private static final TierConfig NETHERITE_TIER;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("wearing");
        CAN_WEAR_BACKPACK_ON_BACK = builder
                .comment("If true, backpacks can be worn on the player's back.")
                .define("canWearBackpackOnBack", true);
        ALLOW_BACKPACK_IN_CURIOS_SLOT = builder
                .comment("If true, backpacks are allowed to use the Curios back slot.")
                .define("allowBackpackInCuriosSlot", true);
        ALLOW_BACKPACK_IN_BACKPACK = builder
                .comment("If true, backpacks can be stored inside other backpacks.")
                .define("allowBackpackInBackpack", false);
        ALLOW_OTHER_PLAYERS_TO_OPEN_WORN_BACKPACKS = builder
                .comment("If true, other players can open a backpack while it is worn on someone's back.")
                .define("allowOtherPlayersToOpenWornBackpacks", false);
        SHOW_WELCOME_MESSAGE = builder
                .comment("If true, players see the Smart Backpacks welcome message when they join.")
                .define("showWelcomeMessage", true);
        builder.pop();

        builder.push("upgrades");
        MAGNET_RADIUS = builder
                .comment("Pickup radius for the regular Magnet Upgrade.")
                .defineInRange("magnetRadius", 10, 1, 128);
        ADVANCED_MAGNET_RADIUS = builder
                .comment("Pickup radius for the Advanced Magnet Upgrade.")
                .defineInRange("advancedMagnetRadius", 35, 1, 256);
        builder.pop();

        builder.push("backpacks");
        LEATHER_TIER = new TierConfig(builder, "leather", 9, true, true, false);
        COAL_TIER = new TierConfig(builder, "coal", 18, true, true, false);
        LAPIS_TIER = new TierConfig(builder, "lapis", 27, true, true, false);
        REDSTONE_TIER = new TierConfig(builder, "redstone", 36, true, true, false);
        QUARTZ_TIER = new TierConfig(builder, "quartz", 45, true, true, false);
        COPPER_TIER = new TierConfig(builder, "copper", 54, true, true, false);
        IRON_TIER = new TierConfig(builder, "iron", 63, true, true, false);
        GOLD_TIER = new TierConfig(builder, "gold", 72, true, true, false);
        EMERALD_TIER = new TierConfig(builder, "emerald", 81, true, true, false);
        DIAMOND_TIER = new TierConfig(builder, "diamond", 90, true, true, false);
        NETHERITE_TIER = new TierConfig(builder, "netherite", 162, true, true, true);
        builder.pop();

        SPEC = builder.build();
    }

    private SmartBackpacksConfig() {
    }

    public static boolean canWearBackpackOnBack() {
        return CAN_WEAR_BACKPACK_ON_BACK.get();
    }

    public static boolean allowBackpackInCuriosSlot() {
        return ALLOW_BACKPACK_IN_CURIOS_SLOT.get();
    }

    public static boolean allowBackpackInBackpack() {
        return ALLOW_BACKPACK_IN_BACKPACK.get();
    }

    public static boolean allowOtherPlayersToOpenWornBackpacks() {
        return ALLOW_OTHER_PLAYERS_TO_OPEN_WORN_BACKPACKS.get();
    }

    public static boolean showWelcomeMessage() {
        return SHOW_WELCOME_MESSAGE.get();
    }

    public static int magnetRadius() {
        return MAGNET_RADIUS.get();
    }

    public static int advancedMagnetRadius() {
        return ADVANCED_MAGNET_RADIUS.get();
    }

    private static final class TierConfig {
        private final ForgeConfigSpec.BooleanValue enabled;
        private final ForgeConfigSpec.IntValue slots;
        private final ForgeConfigSpec.BooleanValue wearable;
        private final ForgeConfigSpec.BooleanValue craftingEnabled;
        private final ForgeConfigSpec.BooleanValue fireproof;

        private TierConfig(ForgeConfigSpec.Builder builder, String name, int defaultSlots, boolean defaultWearable, boolean defaultCraftingEnabled, boolean defaultFireproof) {
            builder.push(name);
            this.enabled = builder
                    .comment("If true, this backpack tier stays enabled.")
                    .define("enabled", true);
            this.slots = builder
                    .comment("Stored slot count for this backpack tier. This is currently informational only and does not change existing backpacks yet.")
                    .defineInRange("slots", defaultSlots, 1, 999);
            this.wearable = builder
                    .comment("If true, this backpack tier is marked as wearable.")
                    .define("wearable", defaultWearable);
            this.craftingEnabled = builder
                    .comment("If true, this backpack tier is marked as craftable.")
                    .define("craftingEnabled", defaultCraftingEnabled);
            this.fireproof = builder
                    .comment("If true, this backpack tier is marked as fireproof.")
                    .define("fireproof", defaultFireproof);
            builder.pop();
        }
    }
}
