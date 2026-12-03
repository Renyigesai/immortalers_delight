package com.renyigesai.immortalers_delight.entities.projectile;

import com.renyigesai.immortalers_delight.client.particle.IntParticleOption;
import com.renyigesai.immortalers_delight.client.particle.ShockWaveParticleOption;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightEntities;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightItems;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightParticleTypes;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightParticles;
import com.renyigesai.immortalers_delight.item.RedgoldConversion;
import com.renyigesai.immortalers_delight.potion.ErythrovelitisMobEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class RedgoldOrbEntity extends ThrowableItemProjectile {
    private static final double AREA_RADIUS = 1.5D;

    public RedgoldOrbEntity(EntityType<? extends RedgoldOrbEntity> type, Level level) {
        super(type, level);
    }

    public RedgoldOrbEntity(Level level, LivingEntity owner) {
        super(ImmortalersDelightEntities.REDGOLD_ORB.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ImmortalersDelightItems.REDGOLD_ORB.get();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (level() instanceof ServerLevel serverLevel) {
            setPos(result.getLocation().x, result.getLocation().y, result.getLocation().z);
            spawnFlames(getX(), getY(), getZ());
            serverLevel.sendParticles(new IntParticleOption(ImmortalersDelightParticleTypes.SHOCK_WAVE.get(),-1), getX(), getY() + 0.02D, getZ(),
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
            if (result instanceof BlockHitResult blockHit) {
                spawnBlockImpactParticles(blockHit);
            }
            applyImpact();
            discard();
        }
    }

    private void spawnFlames(double x, double y, double z) {
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ImmortalersDelightParticleTypes.REDGOLD_FLAME.get(), x, y, z,
                    10, 0.22D, 0.18D, 0.22D, 0.025D);
        }
    }

    private void spawnBlockImpactParticles(BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        var state = level().getBlockState(pos);
        if (state.isAir()) return;

        level().levelEvent(2001, pos, Block.getId(state));
        if (level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, getItem()),
                    getX(), getY(), getZ(), 8, 0.12D, 0.12D, 0.12D, 0.08D);
        }
    }

    private void applyImpact() {
        AABB area = new AABB(getX() - AREA_RADIUS, getY() - AREA_RADIUS, getZ() - AREA_RADIUS,
                getX() + AREA_RADIUS, getY() + AREA_RADIUS, getZ() + AREA_RADIUS);
        Entity owner = getOwner();
        DamageSource source = damageSources().explosion(this, owner);
        for (LivingEntity target : level().getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity.isAlive() && entity != owner)) {
            if (owner instanceof Player thrower && target instanceof Player player && !player.canHarmPlayer(thrower)) continue;
            if (owner instanceof LivingEntity attacker && ErythrovelitisMobEffect.blocksAttack(attacker)) continue;
            target.hurt(source, 3.0F);
            ErythrovelitisMobEffect.addExposure(target, 3600);
        }
        for (ItemEntity droppedItem : level().getEntitiesOfClass(ItemEntity.class, area)) {
            ItemStack transformed = RedgoldConversion.transform(droppedItem.getItem());
            if (transformed.isEmpty()) continue;

            droppedItem.setItem(transformed);
            spawnFlames(droppedItem.getX(), droppedItem.getY(), droppedItem.getZ());
        }
        level().addParticle(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 0.0D, 0.0D, 0.0D);
        level().playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.55F, 1.3F);
    }

}
