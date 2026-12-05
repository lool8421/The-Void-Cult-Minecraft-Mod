package com.thevoidcult.events;

import com.thevoidcult.main.TheVoidCult;
import com.thevoidcult.main.TheVoidCultConfigServer;
import com.thevoidcult.mobs.client.EndermanCultistModel;
import com.thevoidcult.mobs.custom.EndermanCultistEntity;
import com.thevoidcult.registers.RegisterContent;
import com.thevoidcult.utils.commonMethods;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.EnderManAngerEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;


@EventBusSubscriber(modid = TheVoidCult.MOD_ID)
public class ModEventBusEvents {

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(EndermanCultistModel.BODY_LAYER_LOCATION, EndermanCultistModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(RegisterContent.ENDERMAN_CULTIST.get(), EndermanCultistEntity.createAttributes().build());
    }

    @SubscribeEvent
    public static void onEndermanAnger(EnderManAngerEvent event) {
        Player player = event.getPlayer();
        if (player == null) return;

        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.is(RegisterContent.ENDER_CULTIST_HELMET.get())) {

            event.setCanceled(true);
        }
    }


    public static void spawnPortalMatter(Level level, Vec3 pos) {
        if (level instanceof ServerLevel serverLevel) {

            ItemStack stack = new ItemStack(RegisterContent.PORTAL_MATTER.get());
            ItemEntity itemEntity = new ItemEntity(level, pos.x, pos.y, pos.z, stack);

            itemEntity.setDeltaMovement(
                    (level.random.nextDouble() - 0.5) * 0.1,
                    0.2,
                    (level.random.nextDouble() - 0.5) * 0.1
            );

            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL,
                    pos.x, pos.y, pos.z,
                    10, 0.2, 0.2, 0.2, 0.05);

            level.addFreshEntity(itemEntity);
        }
    }

    @SubscribeEvent
    public static void onEndermanBlink(EntityTeleportEvent.EnderEntity event) {
        Entity entity = event.getEntity();
        if (entity instanceof EnderMan || entity instanceof EndermanCultistEntity || entity instanceof Shulker) {
            Level level = event.getEntity().level();
            if (level.random.nextFloat() < TheVoidCultConfigServer.ENDERMAN_TP_DROP_CHANCE.get()) {
                spawnPortalMatter(level, new Vec3(event.getTargetX(), event.getTargetY(), event.getTargetZ()));
            }
        }
    }

    private static final Set<UUID> PENDING_CHORUS_TELEPORTS = new HashSet<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onChorusAttempt(EntityTeleportEvent.ChorusFruit event) {
        if (event.isCanceled()) return;
        Entity entity = event.getEntity();
        if (entity.level().isClientSide) return;

        PENDING_CHORUS_TELEPORTS.add(entity.getUUID());
    }

    @SubscribeEvent
    public static void onChorusFinish(LivingEntityUseItemEvent.Finish event) {
        if (!event.getItem().is(Items.CHORUS_FRUIT)) return;
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;

        if (PENDING_CHORUS_TELEPORTS.remove(entity.getUUID())) {
            if (entity.level().random.nextFloat() < TheVoidCultConfigServer.CHORUS_DROP_CHANCE.get()) {
                spawnPortalMatter(entity.level(), entity.position());
            }
        }
    }

    @SubscribeEvent
    public static void onPearlUse(EntityTeleportEvent.EnderPearl event) {
        Level level = event.getEntity().level();

        if (level.random.nextFloat() < TheVoidCultConfigServer.PEARL_USE_DROP_CHANCE.get()) {
            spawnPortalMatter(level, new Vec3(event.getTargetX(), event.getTargetY(), event.getTargetZ()));
        }
    }

    private static void handlePortalMatterDrop(LivingDropsEvent event, double baseChance) {
        DamageSource source = event.getSource();
        Level level = event.getEntity().level();
        int lootingLevel = 0;

        if (source.getEntity() instanceof LivingEntity attacker) {
            lootingLevel = EnchantmentHelper.getEnchantmentLevel(
                    level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING),
                    attacker
            );
        }

        double lootingBonus = baseChance * (lootingLevel);
        double finalRoll = baseChance + level.getRandom().nextDouble() * lootingBonus;

        int count = (int) finalRoll;
        float extraChance = (float) (finalRoll - count);

        if (level.getRandom().nextFloat() < extraChance) {
            count++;
        }

        if (count > 0) {
            event.getDrops().add(new ItemEntity(level,
                    event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(),
                    new ItemStack(RegisterContent.PORTAL_MATTER.get(), count)));
        }
    }

    @SubscribeEvent
    public static void onEntityDrop(LivingDropsEvent event) {
        Level level = event.getEntity().level();
        if (level.isClientSide) return;

        String killedEntityId = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType()).toString();

        List<? extends String> entities = TheVoidCultConfigServer.PORTAL_MATTER_ENTITIES.get();
        List<? extends Double> chances = TheVoidCultConfigServer.PORTAL_MATTER_DROP_CHANCES.get();

        int index = entities.indexOf(killedEntityId);

        if (index != -1) {
            double baseChance = 0.1;

            if (index < chances.size()) {
                Double configValue = chances.get(index);
                if (configValue != null) {
                    baseChance = configValue;
                }
            } else {
                TheVoidCult.LOGGER.warn("Entity '{}' is in portalMatterEntities but lacks a corresponding chance in portalMatterChances! Defaulting to 0.1", killedEntityId);
            }

            handlePortalMatterDrop(event, baseChance);
        }
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                RegisterContent.VOLATILE_PORTAL_MATTER_PROJECTILE.get(),
                ThrownItemRenderer::new
        );
    }

    @SubscribeEvent
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        Entity attacker = event.getSource().getEntity();

        float damage = event.getNewDamage();

        if (attacker instanceof LivingEntity livingAttacker && livingAttacker.hasEffect(RegisterContent.DISTORTION)) {
            Level attackerLevel = attacker.level();
            int amp = livingAttacker.getEffect(RegisterContent.DISTORTION).getAmplifier() + 1;
            damage *= (1.0F + 0.1F * amp);
            if(attackerLevel.getRandom().nextFloat() <= 0.1f * amp){
                commonMethods.randomTeleport(attackerLevel, target, 0.0f, 5.0D);
            }
        }

        if (target.hasEffect(RegisterContent.DISTORTION)) {
            Level targetLevel = target.level();
            int amp = target.getEffect(RegisterContent.DISTORTION).getAmplifier() + 1;
            damage *= (1.0F + 0.2F * amp);
            if(targetLevel.getRandom().nextFloat() <= 0.1f * amp && attacker instanceof LivingEntity livingAttacker){
                Level attackerLevel = livingAttacker.level();
                commonMethods.randomTeleport(attackerLevel, livingAttacker, 0.0f, 5.0D);
            }
        }

        event.setNewDamage(damage);
    }
}
