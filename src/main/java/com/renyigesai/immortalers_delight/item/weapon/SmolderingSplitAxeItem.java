package com.renyigesai.immortalers_delight.item.weapon;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightItems;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightTags;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.List;

public class SmolderingSplitAxeItem extends DiggerItem {
    private static final String HEAT = "SmolderingHeat";
    private static final String LAST_HIT = "SmolderingLastHit";
    private static final String BURNING = "SmolderingBurning";
    private static final int MAX_HEAT = 5;
    private static final int DECAY_TICKS = 60;
    private static final float BURNING_MINING_MULTIPLIER = 2.0F;
    private static final ResourceKey<DamageType> DIRECT_HIT_BURST = ResourceKey.create(Registries.DAMAGE_TYPE,
            new ResourceLocation(ImmortalersDelightMod.MODID, "smoldering_split_axe_explosion"));

    public SmolderingSplitAxeItem(Properties properties) {
        super(5.0F, -3.1F, Tiers.IRON, ImmortalersDelightTags.Blocks.MINEABLE_HAMMER, properties);
    }

    public static boolean isBurning(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean(BURNING);
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float speed = super.getDestroySpeed(stack, state);
        if (isBurning(stack) && state.is(ImmortalersDelightTags.Blocks.MINEABLE_HAMMER)) {
            return speed * BURNING_MINING_MULTIPLIER;
        }
        return speed;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.immortalers_delight.smoldering_split_axe").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) return super.getDefaultAttributeModifiers(slot);
        Multimap<Attribute, AttributeModifier> modifiers = HashMultimap.create();
        boolean burning = isBurning(stack);
        modifiers.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "Tool modifier", burning ? 11.0D : 7.0D, AttributeModifier.Operation.ADDITION));
        modifiers.put(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "Tool modifier", -3.1D, AttributeModifier.Operation.ADDITION));
        return modifiers;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean result = super.hurtEnemy(stack, target, attacker);
        int heat = updateHeat(stack, attacker.level().getGameTime());
        if (heat >= MAX_HEAT && !attacker.level().isClientSide) {
            explodeAround(target, attacker);
        }
        return result;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, level, entity, slot, selected);
        if (!level.isClientSide && stack.hasTag() && stack.getTag().contains(LAST_HIT)) {
            updateHeat(stack, level.getGameTime());
        }
    }

    private static int updateHeat(ItemStack stack, long gameTime) {
        var tag = stack.getTag();
        if (tag == null) return 0;
        int heat = tag.getInt(HEAT);
        long lastHit = tag.getLong(LAST_HIT);
        long intervals = tag.contains(LAST_HIT) ? Math.max(0L, (gameTime - lastHit) / DECAY_TICKS) : 0L;
        heat -= (int) Math.min(intervals, Math.max(0, heat));
        if (heat <= 0) {
            stack.removeTagKey(HEAT);
            stack.removeTagKey(LAST_HIT);
            stack.removeTagKey(BURNING);
            return 0;
        }
        if (intervals > 0L) {
            tag.putLong(LAST_HIT, lastHit + intervals * DECAY_TICKS);
        }
        boolean burning = heat >= MAX_HEAT && gameTime - tag.getLong(LAST_HIT) < DECAY_TICKS;
        tag.putInt(HEAT, heat);
        tag.putBoolean(BURNING, burning);
        return heat;
    }

    private static void addHeat(ItemStack stack, long gameTime) {
        int heat = updateHeat(stack, gameTime);
        stack.getOrCreateTag().putInt(HEAT, Math.min(MAX_HEAT, heat + 1));
        stack.getOrCreateTag().putLong(LAST_HIT, gameTime);
        stack.getOrCreateTag().putBoolean(BURNING, heat + 1 >= MAX_HEAT);
    }

    private static void explodeAround(LivingEntity center, LivingEntity attacker) {
        Level level = center.level();
        double centerY = center.getY() + center.getBbHeight() * 0.5D;
        AABB area = new AABB(center.getX() - 1.5D, centerY - 1.5D, center.getZ() - 1.5D,
                center.getX() + 1.5D, centerY + 1.5D, center.getZ() + 1.5D);
        DamageSource explosion = level.damageSources().explosion(attacker, attacker);
        DamageSource directHitBurst = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(DIRECT_HIT_BURST), attacker, attacker);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != attacker)) {
            target.hurt(target == center ? directHitBurst : explosion, 5.0F);
        }
        level.playSound(null, center.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.45F, 1.45F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, center.getX(), centerY, center.getZ(), 1, 0.1D, 0.1D, 0.1D, 0.0D);
            serverLevel.sendParticles(ParticleTypes.FLAME, center.getX(), centerY, center.getZ(), 20, 0.45D, 0.45D, 0.45D, 0.0D);
        }
    }

    @Mod.EventBusSubscriber(modid = ImmortalersDelightMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class Events {
        @SubscribeEvent
        public static void onLivingHurt(LivingHurtEvent event) {
            DamageSource source = event.getSource();
            if (event.getEntity().level().isClientSide || !(source.is(DamageTypes.PLAYER_ATTACK)
                    || source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO))) return;
            if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) return;
            ItemStack stack = attacker.getMainHandItem();
            if (!stack.is(ImmortalersDelightItems.SMOLDERING_SPLIT_AXE.get())) return;

            int heat = updateHeat(stack, attacker.level().getGameTime());
            boolean entersBurning = heat >= MAX_HEAT - 1;
            if (entersBurning) {
                if (!stack.getOrCreateTag().getBoolean(BURNING)) {
                    event.setAmount(event.getAmount() + 4.0F);
                }
                event.getEntity().setSecondsOnFire(3);
            }
            addHeat(stack, attacker.level().getGameTime());
        }
    }
}
