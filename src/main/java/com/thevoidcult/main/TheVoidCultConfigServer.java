package com.thevoidcult.main;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class TheVoidCultConfigServer {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.DoubleValue ENDERMAN_TP_DROP_CHANCE;
    public static final ModConfigSpec.DoubleValue CHORUS_DROP_CHANCE;
    public static final ModConfigSpec.DoubleValue PEARL_USE_DROP_CHANCE;
    public static final ModConfigSpec.DoubleValue ALTAR_MATTER_DROP_CHANCE;
    public static final ModConfigSpec.DoubleValue ALTAR_MATTER_DROP_CHANCE_PER_TIER;

    public static final ModConfigSpec.IntValue ALTAR_BASE_CAP;
    public static final ModConfigSpec.IntValue ALTAR_CAP_PER_TIER;
    public static final ModConfigSpec.IntValue ALTAR_CAP_PER_CRYSTAL;
    public static final ModConfigSpec.IntValue ALTAR_MAX_CRYSTALS;
    public static final ModConfigSpec.IntValue ALTAR_CRYSTAL_RANGE;
    public static final ModConfigSpec.IntValue ALTAR_OVERALL_CAP;
    public static final ModConfigSpec.IntValue CULTIST_WORK_COOLDOWN;
    public static final ModConfigSpec.IntValue CULTIST_WORK_DURATION;
    public static final ModConfigSpec.IntValue ALTAR_ITEM_CAPACITY;
    public static final ModConfigSpec.IntValue MANUAL_RITUAL_MAX_TIER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> PORTAL_MATTER_ENTITIES;
    public static final ModConfigSpec.ConfigValue<List<? extends Double>> PORTAL_MATTER_DROP_CHANCES;

    public static final ModConfigSpec.IntValue EFFIGY_WORK_COOLDOWN;
    public static final ModConfigSpec.IntValue EFFIGY_SLOT_USAGE;

    public static final ModConfigSpec.IntValue VOLATILE_PORTAL_MATTER_COOLDOWN;
    public static final ModConfigSpec.DoubleValue VOLATILE_PORTAL_MATTER_RADIUS;
    public static final ModConfigSpec.IntValue VIOLENT_TELEPORT_DISTORTION_TIME_INCREMENT;
    public static final ModConfigSpec.IntValue VIOLENT_TELEPORT_DISTORTION_TIME_CAP;
    public static final ModConfigSpec.IntValue VIOLENT_TELEPORT_DISTORTION_EFFECT_CAP;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("Portal Matter Settings");


        ENDERMAN_TP_DROP_CHANCE = builder
                .comment("Chance for an Enderman to drop Portal Matter when teleporting. (0.0 - 1.0)")
                .defineInRange("endermanTpDropChance", 0.025, 0.0, 1.0);

        CHORUS_DROP_CHANCE = builder
                .comment("Chance for a player/mob to drop Portal Matter when eating Chorus Fruit or Sin Fruit. (0.0 - 1.0)")
                .defineInRange("chorusDropChance", 0.25, 0.0, 1.0);

        PEARL_USE_DROP_CHANCE = builder
                .comment("Chance to get a portal matter when throwing an ender pearl")
                .defineInRange("pearlUseDropChance", 0.25, 0.0, 1.0);

        ALTAR_MATTER_DROP_CHANCE = builder
                .comment("Chance to get a portal matter when a void altar produces something")
                .defineInRange("altarMatterDropChance", 0.1, 0.0, 1.0);

        ALTAR_MATTER_DROP_CHANCE_PER_TIER = builder
                .comment("Chance to get portal matter from successful rituals every tier")
                .defineInRange("altarMatterDropChancePerTier", 0.02, 0.0, 1.0);

        PORTAL_MATTER_ENTITIES = builder
                .comment("List of entity registry names that drop Portal Matter.")
                .define("portalMatterEntities",
                        List.of("minecraft:endermite", "minecraft:enderman", "minecraft:shulker"),
                        obj -> obj instanceof String str && ResourceLocation.tryParse(str) != null
                );

        PORTAL_MATTER_DROP_CHANCES = builder
                .comment("The drop chances for the entities above (must match the order from portalMatterEntities)")
                .define("portalMatterChances",
                        List.of(0.5, 0.2, 0.5),
                        obj -> obj instanceof Double);

        builder.pop();

        builder.push("Void altar settings");

        ALTAR_BASE_CAP = builder
                .comment("Amount of allowed enderman cultists working at an altar at base")
                .defineInRange("altarBaseCap", 2, 0, 255);

        ALTAR_CAP_PER_TIER = builder
                .comment("Amount of allowed enderman cultists working at an altar per altar tier")
                .defineInRange("altarCapPerTier", 2, 2, 255);

        ALTAR_CAP_PER_CRYSTAL = builder
                .comment("Amount of extra allowed enderman cultists working at an altar per nearby end crystal")
                .defineInRange("altarCapPerCrystal", 1, 0, 255);

        ALTAR_MAX_CRYSTALS = builder
                .comment("Max amount of end crystals allowed to influence an altar")
                .defineInRange("altarCrystalCap", 4, 0, 255);

        ALTAR_CRYSTAL_RANGE = builder
                .comment("Range of detection of end crystals by a void altar")
                .defineInRange("altarCrystalRange", 8, 0, 64);

        ALTAR_OVERALL_CAP = builder
                .comment("Overall hard cap of the allowed cultists at an altar")
                .defineInRange("altarOverallCap", 16, 1, 255);

        CULTIST_WORK_COOLDOWN = builder
                .comment("Work cooldown of enderman cultists (in ticks)")
                        .defineInRange("cultistWorkCooldown",900, 100, 1728000);

        CULTIST_WORK_DURATION = builder
                .comment("Work cooldown of enderman cultists (in ticks)")
                .defineInRange("cultistWorkDuration",100, 10, 36000);

        ALTAR_ITEM_CAPACITY = builder
                .comment("Determines how many items can a void altar near itself before it stops working. A necessary evil to prevent lag.")
                        .defineInRange("altarItemCapacity", 50, 1, 1000);

        MANUAL_RITUAL_MAX_TIER = builder
                .comment("Sets a limit on the ritual tier when portal matter is being used on the altar, 0 disables the feature.")
                .defineInRange("maxManualRitualTier", 5, 0, 5);

        builder.pop();

        builder.push("Ender effigy settings");

        EFFIGY_WORK_COOLDOWN = builder
                .comment("Work cooldown for effigies (in ticks)")
                .defineInRange("effigyWorkCooldown", 300, 100, 11728000);

        EFFIGY_SLOT_USAGE = builder
                .comment("How many altar slots an effigy will use")
                .defineInRange("effigySlotUsage", 2, 1, 8);

        builder.pop();

        builder.push("Misc settings");

        VOLATILE_PORTAL_MATTER_COOLDOWN = builder
                .comment("Cooldown between throws of volatile portal matter")
                .defineInRange("volatilePortalMatterCooldown", 20, 1, 72000);

        VOLATILE_PORTAL_MATTER_RADIUS = builder
                .comment("Blast radius for volatile portal matter explosion")
                .defineInRange("volatilePortalMatterRadius", 3.5, 0.5, 50.0);

        VIOLENT_TELEPORT_DISTORTION_TIME_INCREMENT = builder
                .comment("Sets the increment to distortion effect duration on violent teleport (in ticks)")
                .defineInRange("ViolentExplosionDistortionTimeIncrement", 100, 1, 1728000);

        VIOLENT_TELEPORT_DISTORTION_TIME_CAP = builder
                .comment("Limit to how long distortion effect can last")
                .defineInRange("ViolentExplosionDistortionTimeCap", 1200, 1, 1728000);

        VIOLENT_TELEPORT_DISTORTION_EFFECT_CAP = builder
                .comment("Max distortion level from violent explosions (counting from 0)")
                .defineInRange("ViolentExplosionAmplifierCap", 0, 4, 255);


        builder.comment("To edit ritual loot tables, overwrite loot tables with a datapack at: data/thevoidcult/loot_tables/rituals/ritual_<type>_<tier>.json\n" +
                "Example: ritual_wrath_1.json\n" +
                "Possible types: wrath, greed, gluttony, envy, pride, sloth\n" +
                "Tiers: 1 ~ 5").define("PointlessFieldSoNeoforgeLetsMeCreateTheMessageAboveBecauseItNeedsAnInputFieldToBeAbleToHaveComments", true);

        builder.pop();
        SPEC = builder.build();
    }
}
