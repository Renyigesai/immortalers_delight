package com.renyigesai.immortalers_delight.mixin;

import com.renyigesai.immortalers_delight.api.ISnifferSaddleData;
import com.renyigesai.immortalers_delight.entities.SnifferSaddleStorage;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class SnifferNBTMixin {
    
    @Inject(method = "load", at = @At("TAIL"))
    private void immortalersDelight$loadSnifferSaddle(CompoundTag tag, CallbackInfo ci) {
        Entity entity = (Entity)(Object)this;
        if (entity instanceof Sniffer sniffer && sniffer instanceof ISnifferSaddleData saddleData) {
            AttributeInstance maxHealth = sniffer.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null && maxHealth.getBaseValue() == 14.0D) {
                maxHealth.setBaseValue(DefaultAttributes.getSupplier(EntityType.SNIFFER).getBaseValue(Attributes.MAX_HEALTH));
            }
            if (tag.contains("HasSaddle", Tag.TAG_BYTE)) {
                sniffer.getEntityData().set(saddleData.immortalersDelight$getHasSaddleAccessor(), tag.getBoolean("HasSaddle"));
            }
            // The original kit used ForgeData. Early proto builds used the root flag for three seats.
            boolean originalUpgrade = sniffer.getPersistentData().getBoolean("SaddleUpgraded");
            boolean threeSeats;
            if (tag.contains("ThreeSeatSaddle", Tag.TAG_BYTE)) {
                originalUpgrade = tag.getBoolean("SaddleUpgraded");
                threeSeats = tag.getBoolean("ThreeSeatSaddle");
            } else {
                threeSeats = tag.getBoolean("SaddleUpgraded") && !originalUpgrade;
            }
            sniffer.getEntityData().set(saddleData.immortalersDelight$getSaddleUpgradedAccessor(), originalUpgrade);
            sniffer.getEntityData().set(saddleData.immortalersDelight$getThreeSeatSaddleAccessor(), threeSeats);
            if (SnifferSaddleStorage.hasWorkstation(sniffer)) {
                saddleData.immortalersDelight$getSaddleStorage().load(tag.getCompound("SaddleStorage"));
            }
        }
    }
    
    @Inject(method = "saveWithoutId", at = @At("TAIL"))
    private void immortalersDelight$saveSnifferSaddle(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        Entity entity = (Entity)(Object)this;
        if (entity instanceof Sniffer sniffer && sniffer instanceof ISnifferSaddleData saddleData) {
            boolean hasSaddle = sniffer.getEntityData().get(saddleData.immortalersDelight$getHasSaddleAccessor());
            tag.putBoolean("HasSaddle", hasSaddle);
            
            boolean saddleUpgraded = sniffer.getEntityData().get(saddleData.immortalersDelight$getSaddleUpgradedAccessor());
            tag.putBoolean("SaddleUpgraded", saddleUpgraded);
            tag.putBoolean("ThreeSeatSaddle", sniffer.getEntityData().get(saddleData.immortalersDelight$getThreeSeatSaddleAccessor()));
            if (SnifferSaddleStorage.hasWorkstation(sniffer)) {
                tag.put("SaddleStorage", saddleData.immortalersDelight$getSaddleStorage().save());
            }
        }
    }
}
