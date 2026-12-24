package com.renyigesai.immortalers_delight.entities.projectile;

import com.renyigesai.immortalers_delight.init.ImmortalersDelightEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public class HatredfireBoltEntity extends SpreadingBoltEntity {
    public HatredfireBoltEntity(EntityType<? extends HatredfireBoltEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public HatredfireBoltEntity(Level level, LivingEntity shooter, @Nullable Entity target, int spreadDuration) {
        super(ImmortalersDelightEntities.HATREDFIRE_BOLT.get(), level, shooter, target, spreadDuration);
    }

    public HatredfireBoltEntity(Level level, LivingEntity shooter, @Nullable Entity target) {
        this(level, shooter, target, 20);
    }

    @Override
    protected void damageHitEntity(Entity hitEntity, float damage) {
        hitEntity.hurt(new DamageSource(hitEntity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("immortalers_delight:black_snake")))), damage);
    }

    @Override
    protected Entity createHitBox(BlockPos pos, float damage, @Nullable LivingEntity owner) {
        HatredFireHitBoxEntity hitBox = new HatredFireHitBoxEntity(this.level(),
                pos.getX() + 0.5f, pos.getY(), pos.getZ() + 0.5f,
                this.getYHeadRot(), 10, this.isDangerous() ? damage : 1, owner);
        hitBox.setRadius(4.0f);
        return hitBox;
    }
}
