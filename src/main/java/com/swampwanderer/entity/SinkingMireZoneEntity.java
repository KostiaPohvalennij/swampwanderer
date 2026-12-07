/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.DustParticleOptions
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.SynchedEntityData$Builder
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  org.joml.Vector3f
 */
package com.swampwanderer.entity;

import com.swampwanderer.SwampWandererMod;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.joml.Vector3f;

public class SinkingMireZoneEntity
extends Entity {
    private static final DustParticleOptions MUD_DUST = new DustParticleOptions(new Vector3f(0.16f, 0.13f, 0.08f), 1.4f);
    private static final DustParticleOptions SPORE_DUST = new DustParticleOptions(new Vector3f(0.24f, 0.36f, 0.15f), 1.1f);
    private UUID ownerUuid;

    public SinkingMireZoneEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public SinkingMireZoneEntity(Level level, LivingEntity owner, double x, double y, double z) {
        super((EntityType)SwampWandererMod.SINKING_MIRE_ZONE.get(), level);
        this.noPhysics = true;
        this.ownerUuid = owner.getUUID();
        this.setPos(x, y, z);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        ServerLevel sl = (ServerLevel)this.level();
        for (int i = 0; i < 10; ++i) {
            double ang = sl.random.nextDouble() * Math.PI * 2.0;
            double r = Math.sqrt(sl.random.nextDouble()) * 5.0;
            double px = this.getX() + Math.cos(ang) * r;
            double pz = this.getZ() + Math.sin(ang) * r;
            sl.sendParticles((ParticleOptions)(i % 3 == 0 ? MUD_DUST : (i % 3 == 1 ? SPORE_DUST : ParticleTypes.BUBBLE_POP)), px, this.getY() + 0.15, pz, 1, 0.1, 0.05, 0.1, 0.01);
        }
        AABB box = this.getBoundingBox().inflate(5.0, 1.2, 5.0);
        List<Player> players = this.level().getEntitiesOfClass(Player.class, box, p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && p.distanceToSqr((Entity)this) <= 25.0);
        for (Player p2 : players) {
            p2.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 1));
            if (this.tickCount % 30 != 0) continue;
            p2.hurt(this.damageSources().magic(), 9.0f);
        }
        if (this.tickCount >= 160) {
            this.discard();
        }
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.hasUUID("Owner")) {
            this.ownerUuid = tag.getUUID("Owner");
        }
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        if (this.ownerUuid != null) {
            tag.putUUID("Owner", this.ownerUuid);
        }
    }
}

