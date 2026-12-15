package com.thevoidcult.mobs.custom;

import com.thevoidcult.main.TheVoidCultConfigServer;
import com.thevoidcult.registers.tags;
import com.thevoidcult.registers.RegisterContent;
import com.thevoidcult.utils.commonMethods;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class VolatilePortalMatterProjectile extends ThrowableItemProjectile {

    public VolatilePortalMatterProjectile(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }

    public VolatilePortalMatterProjectile(Level level, LivingEntity shooter) {
        super(RegisterContent.VOLATILE_PORTAL_MATTER_PROJECTILE.get(), shooter, level);
    }

    public VolatilePortalMatterProjectile(Level level, double x, double y, double z) {
        super(RegisterContent.VOLATILE_PORTAL_MATTER_PROJECTILE.get(), x, y, z, level);
    }

    @Override
    protected Item getDefaultItem() {
        return RegisterContent.VOLATILE_PORTAL_MATTER.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            double radius = TheVoidCultConfigServer.VOLATILE_PORTAL_MATTER_RADIUS.get();
            AABB area = this.getBoundingBox().inflate(radius);
            List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive);

            Entity owner = this.getOwner();
            for (LivingEntity target : targets) {
                DamageSource source = (target == owner)
                        ? serverLevel.damageSources().magic()
                        : this.damageSources().indirectMagic(this, owner);
                commonMethods.violentRandomTeleport(serverLevel, target, 0.0F, source, 2.0F);
            }

            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY(), this.getZ(), 500, 0.5, 0.5, 0.5, 5.0);

            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 1.2F, 0.8F);

            this.discard();
        }
    }
}