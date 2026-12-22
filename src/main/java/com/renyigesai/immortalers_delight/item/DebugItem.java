package com.renyigesai.immortalers_delight.item;

import com.renyigesai.immortalers_delight.Config;
import com.renyigesai.immortalers_delight.api.ILivingEntityExtension;
import com.renyigesai.immortalers_delight.entities.projectile.*;
import com.renyigesai.immortalers_delight.util.EffectUtils;
import com.renyigesai.immortalers_delight.util.LivingDamageUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

public class DebugItem extends Item {
    public DebugItem(Properties p_41383_) {
        super(p_41383_);
    }

    public static final int DEBUG_ITEM_MODEL = 0;
    public static final int KI_BLAST_MODEL = 1;
    public static final int LARGE_COLUMN_MODEL = 2;
    public static final int BONE_KNIFE_MODEL = 3;
    public static final int JENG_NANU_MODEL = 4;

    @Override
    public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand) {

        Class<BlockEntity> blockEntityClass = BlockEntity.class;
        Field[] fields = blockEntityClass.getDeclaredFields();
        for (Field field : fields) {
            System.out.println(field.getName());
        }

        if (!pLevel.isClientSide()) {

            List<LivingEntity> targets = pLevel.getEntitiesOfClass(
                    LivingEntity.class, new AABB(pPlayer.getOnPos().above()).inflate(21),
                    e ->e instanceof Enemy && e.isAlive());
            for (LivingEntity entity : targets) {
                double d0 = pPlayer.distanceToSqr(entity);
                double d1 = entity.getX() - pPlayer.getX();
                double d2 = entity.getY(0.5D) - pPlayer.getY(0.5D);
                double d3 = entity.getZ() - pPlayer.getZ();
                double d4 = Math.sqrt(Math.sqrt(d0)) * 0.5D;
                HatredfireBoltEntity fireball = new HatredfireBoltEntity(pLevel,pPlayer,entity, 100);
                pLevel.addFreshEntity(fireball);
                break;
            }

        }

        return super.use(pLevel, pPlayer, pUsedHand);
    }


    public InteractionResult useOn(UseOnContext pContext) {
        Map<MobEffect, Float[]> map = EffectUtils.getMobEffectWithLevelConfig(Config.EFFECTS_USING_LINEAR_GROWTH.get());
        for (MobEffect effect : map.keySet()) {
            System.out.println(effect.getDescriptionId() + ":" + map.get(effect)[0] + ":" + map.get(effect)[1]);
        }

        if (!pContext.getLevel().isClientSide() && pContext.getPlayer() != null) {

        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        System.out.println("hurtEnemy");
        if (!target.level().isClientSide()) {
            LivingDamageUtil.callActuallyHurt(target, attacker.damageSources().mobAttack(attacker), target.getMaxHealth());
            if (target.isDeadOrDying()) {
                System.out.println("target is dead");
                target.die(attacker.damageSources().mobAttack(attacker));
            }
        }


        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        System.out.println("onLeftClickEntity");
        if (entity instanceof LivingEntity target && player instanceof ServerPlayer attacker) {
            if (!target.level().isClientSide()) {
                CompoundTag nbt = target.getPersistentData();
                nbt.putBoolean("immortalers_delight_zi_wen_gui_tian",true);
                if (target instanceof ILivingEntityExtension tool) tool.immortalers_delight$ziWenGuiTian(true);
                target.die(attacker.damageSources().mobAttack(attacker));
            }
        }

        return super.onLeftClickEntity(stack, player, entity);
    }
    @Override
    public ItemStack finishUsingItem (ItemStack pStack, Level level, LivingEntity pLivingEntity) {
        return pStack;
    }
}
