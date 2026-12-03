package com.renyigesai.immortalers_delight.item;

import com.renyigesai.immortalers_delight.api.ISnifferSaddleData;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SnifferSaddleUpgradeItem extends Item {
    private final boolean threeSeats;

    public SnifferSaddleUpgradeItem(Properties properties, boolean threeSeats) {
        super(properties);
        this.threeSeats = threeSeats;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof Sniffer sniffer && SnifferSaddleItem.hasSaddle(sniffer)) {
            ISnifferSaddleData saddleData = (ISnifferSaddleData) sniffer;
            EntityDataAccessor<Boolean> upgrade = threeSeats
                    ? saddleData.immortalersDelight$getThreeSeatSaddleAccessor()
                    : saddleData.immortalersDelight$getSaddleUpgradedAccessor();
            if (sniffer.getEntityData().get(upgrade)) {
                return InteractionResult.PASS;
            }
            if (!sniffer.level().isClientSide()) {
                sniffer.getEntityData().set(upgrade, true);
                if (!threeSeats) {
                    sniffer.getPersistentData().putBoolean("SaddleUpgraded", true);
                }
                sniffer.level().playSound(null, sniffer.getX(), sniffer.getY(), sniffer.getZ(),
                        SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 0.5F, 1.0F);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(sniffer.level().isClientSide());
        }
        return InteractionResult.PASS;
    }

    public static boolean hasThreeSeats(Sniffer sniffer) {
        ISnifferSaddleData saddleData = (ISnifferSaddleData) sniffer;
        return sniffer.getEntityData().get(saddleData.immortalersDelight$getThreeSeatSaddleAccessor());
    }
}
