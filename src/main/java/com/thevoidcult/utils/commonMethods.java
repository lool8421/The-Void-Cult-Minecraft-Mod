package com.thevoidcult.utils;

import com.thevoidcult.main.TheVoidCultConfigServer;
import com.thevoidcult.registers.RegisterContent;
import com.thevoidcult.registers.tags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;

import static com.thevoidcult.events.ModEventBusEvents.spawnPortalMatter;

public class commonMethods {

    public static boolean randomTeleport(Level level, LivingEntity entity){
        return randomTeleport(level, entity, 0.0f, 16.0D);
    }

    public static boolean randomTeleport(Level level, LivingEntity entity, float PortalMatterChance){
        return randomTeleport(level, entity, PortalMatterChance, 16.0D);
    }

    public static boolean randomTeleport(Level level, LivingEntity entity, float PortalMatterChance, double radius) {
        if (!(level instanceof ServerLevel serverLevel)) return false;

        double x = entity.getX();
        double y = entity.getY();
        double z = entity.getZ();
        int minY = serverLevel.getMinBuildHeight();
        int maxY = minY + serverLevel.getLogicalHeight() - 1;

        for (int i = 0; i < 16; ++i) {
            double targetX = x + (entity.getRandom().nextDouble() - 0.5D) * radius;
            double targetY = Mth.clamp(y + (double) (entity.getRandom().nextInt(16) - 8), minY, maxY);
            double targetZ = z + (entity.getRandom().nextDouble() - 0.5D) * radius;

            EntityTeleportEvent.ChorusFruit event = new EntityTeleportEvent.ChorusFruit(entity, targetX, targetY, targetZ);
            if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
                continue;
            }

            if (entity.isPassenger()) {
                entity.stopRiding();
            }

            if (entity.randomTeleport(event.getTargetX(), event.getTargetY(), event.getTargetZ(), false)) {
                SoundEvent soundEvent = entity instanceof Fox ? SoundEvents.FOX_TELEPORT : SoundEvents.CHORUS_FRUIT_TELEPORT;
                serverLevel.playSound(null, x, y, z, soundEvent, SoundSource.PLAYERS, 1.0F, 1.0F);
                entity.playSound(soundEvent, 1.0F, 1.0F);
                entity.resetFallDistance();

                    if(level.random.nextFloat() < PortalMatterChance)
                        spawnPortalMatter(serverLevel, entity.position());


                return true;
            }
        }

        return false;
    }

    public static boolean violentRandomTeleport(ServerLevel level, LivingEntity target, float portalMatterDropChance,
                                                DamageSource damageSource, float damageAmount) {
        if (target.getType().is(tags.Entities.TELEPORT_RESISTANT)) {
            return false;
        }

        boolean teleported = randomTeleport(level, target, portalMatterDropChance);
        if (!teleported) {
            return false;
        }

        if (damageAmount > 0.0F) {
            DamageSource resolvedSource = damageSource != null ? damageSource : level.damageSources().magic();
            target.hurt(resolvedSource, damageAmount);
        }

        int timeIncrement = TheVoidCultConfigServer.VIOLENT_TELEPORT_DISTORTION_TIME_INCREMENT.get();
        int timeCap = TheVoidCultConfigServer.VIOLENT_TELEPORT_DISTORTION_TIME_CAP.get();
        int effectCap = TheVoidCultConfigServer.VIOLENT_TELEPORT_DISTORTION_EFFECT_CAP.get();

        int newDuration = Math.min(timeIncrement, timeCap);
        int newAmplifier = 0;

        MobEffectInstance existing = target.getEffect(RegisterContent.DISTORTION);
        if (existing != null) {
            newDuration = Math.min(existing.getDuration() + timeIncrement, timeCap);
            newAmplifier = Math.min(effectCap, existing.getAmplifier() + 1);
        }

        target.addEffect(new MobEffectInstance(RegisterContent.DISTORTION, newDuration, newAmplifier));

        return true;
    }
}
