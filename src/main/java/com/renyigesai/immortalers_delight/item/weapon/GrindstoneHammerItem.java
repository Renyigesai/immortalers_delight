package com.renyigesai.immortalers_delight.item.weapon;

import com.renyigesai.immortalers_delight.item.ImmortalersHammerItem;
import com.renyigesai.immortalers_delight.screen.GrindstoneWithNoBlockMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class GrindstoneHammerItem extends ImmortalersHammerItem {
    private static final Component CONTAINER_TITLE = Component.translatable("container.grindstone_title");

    public GrindstoneHammerItem(Tier pTier, float pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
        super(pTier, pAttackDamageModifier, pAttackSpeedModifier, pProperties);
    }

    public GrindstoneHammerItem(int type, Tier pTier, float pAttackDamageModifier, float pAttackSpeedModifier, float pExtraAttackDamage, float pExtraAttackSpeed, Properties pProperties) {
        super(type, pTier, pAttackDamageModifier, pAttackSpeedModifier, pExtraAttackDamage, pExtraAttackSpeed, pProperties);
    }

    public UseAnim getUseAnimation(ItemStack pStack) {
        return UseAnim.BOW;
    }

    public int getUseDuration(ItemStack pStack) {
        return 20;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player player, InteractionHand pUsedHand) {
        player.startUsingItem(pUsedHand);
        return InteractionResultHolder.success(player.getItemInHand(pUsedHand));
    }

    @Override
    public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity) {
        if (pLivingEntity instanceof Player player){
            ItemStack heldStack = player.getUseItem();
            if (heldStack.getItem() instanceof GrindstoneHammerItem thisHammer) {
                if (!player.level().isClientSide()) {
                    pStack.hurtAndBreak(2, player, (p_289501_) -> {
                        p_289501_.broadcastBreakEvent(player.getUsedItemHand());
                    });
                    player.openMenu(thisHammer.getMenuProvider(player.level(), new BlockPos(player.getOnPos())));
                    player.awardStat(Stats.INTERACT_WITH_GRINDSTONE);
                }
            }
        }
        return super.finishUsingItem(pStack, pLevel, pLivingEntity);
    }

    //长按右键时每tick的逻辑，不论对方块对实体还是空挥都在这处理，客户端服务端都是如此
    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int time) {
        super.onUseTick(level, entity, stack, time);
    }

    public MenuProvider getMenuProvider(Level pLevel, BlockPos pPos) {
        return new SimpleMenuProvider((p_53812_, p_53813_, p_53814_) -> {
            return new GrindstoneWithNoBlockMenu(p_53812_, p_53813_, ContainerLevelAccess.create(pLevel, pPos));
        }, CONTAINER_TITLE);
    }

}
