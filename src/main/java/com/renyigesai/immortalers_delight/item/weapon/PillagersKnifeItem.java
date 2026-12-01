package com.renyigesai.immortalers_delight.item.weapon;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.item.ImmortalersKnifeItem;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.NotNull;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.common.utility.TextUtils;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;

public class PillagersKnifeItem extends ImmortalersKnifeItem {
    public static final String MAX_POTION_COUNT = "potion_coating_count";
    public static final String USED_POTION_COUNT = "pillagers_knife_attack_count";
    private static final int DEFAULT_COATING_USES = 8;
    private static final int CUSTOM_COATING_USES = 3;
    public PillagersKnifeItem(int type, Tier tier, float attackDamage, float attackSpeed, Properties properties) {
        super(type, tier, attackDamage, attackSpeed, properties);
    }

    public PillagersKnifeItem(int type, Tier tier, float attackDamage, float attackSpeed, float extra_attackDamage, float extra_attackSpeed, Properties properties) {
        super(type, tier, attackDamage, attackSpeed, extra_attackDamage, extra_attackSpeed, properties);
    }

    public @NotNull ItemStack getDefaultInstance() {
        return PotionUtils.setPotion(super.getDefaultInstance(), Potions.POISON);
    }

    /**
     * Allows items to add custom lines of information to the mouseover description.
     */

    @SuppressWarnings({"all"})
    public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> pTooltip, TooltipFlag pFlag) {
        if (pStack.getOrCreateTag().contains(MAX_POTION_COUNT) && pStack.getOrCreateTag().getInt(MAX_POTION_COUNT) > 0) {
            int max = pStack.getOrCreateTag().getInt(MAX_POTION_COUNT);
            int progress = max - (pStack.getOrCreateTag().contains(USED_POTION_COUNT) ? pStack.getOrCreateTag().getInt(USED_POTION_COUNT) : 0);
            MutableComponent textValue = Component.translatable(
                    "tooltip." +ImmortalersDelightMod.MODID+ ".potion_coating_count", // 翻译键
                    progress,
                    max// 替换%d占位符
            );
            pTooltip.add(textValue.withStyle(ChatFormatting.YELLOW));
        }
        if ((Boolean) Configuration.FOOD_EFFECT_TOOLTIP.get()) {
            MutableComponent textEmpty = TextUtils.getTranslation("tooltip." + this, new Object[0]);
            pTooltip.add(textEmpty.withStyle(ChatFormatting.DARK_PURPLE));
            PotionUtils.addPotionTooltip(pStack, pTooltip, 0.125F);
        }
        if (this.type_id == PILLAGER_KNIFE_TYPE) {
            MutableComponent textEmpty = TextUtils.getTranslation("tooltip." + this + ".default_enchantment." + (DifficultyModeUtil.isPowerBattleMode() ? "power." + 1 : 1), new Object[0]);
            pTooltip.add(textEmpty.withStyle(ChatFormatting.GRAY));
        }

        super.appendHoverText(pStack, pLevel, pTooltip, pFlag);
    }

    /**
     * Returns the unlocalized name of this item. This version accepts an ItemStack so different stacks can have
     * different names based on their damage or NBT.
     */
//    public String getDescriptionId(ItemStack pStack) {
//        return PotionUtils.getPotion(pStack).getName(this.getDescriptionId() + ".effect.");
//    }

    public static void setCoating(ItemStack knife, ItemStack potion) {
        var customEffects = PotionUtils.getCustomEffects(potion);
        clearCoating(knife);
        PotionUtils.setPotion(knife, PotionUtils.getPotion(potion));
        PotionUtils.setCustomEffects(knife, customEffects);
        knife.getOrCreateTag().putInt(MAX_POTION_COUNT,
                customEffects.isEmpty() ? DEFAULT_COATING_USES : CUSTOM_COATING_USES);
    }

    private static void clearCoating(ItemStack stack) {
        stack.removeTagKey(USED_POTION_COUNT);
        stack.removeTagKey(MAX_POTION_COUNT);
        PotionUtils.setPotion(stack, Potions.EMPTY);
        stack.removeTagKey("CustomPotionEffects");
    }

    private static void applyCoatingHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        CompoundTag tag = stack.getTag();
        if (tag == null) return;
        Potion potion = PotionUtils.getPotion(tag);
        var customEffects = PotionUtils.getCustomEffects(stack);
        if (potion == Potions.EMPTY && customEffects.isEmpty()) return;

        int max = tag.contains(MAX_POTION_COUNT) ? tag.getInt(MAX_POTION_COUNT) : DEFAULT_COATING_USES;
        int used = Math.max(0, tag.getInt(USED_POTION_COUNT));
        if (used >= max) {
            clearCoating(stack);
            return;
        }

        for (MobEffectInstance effect : potion.getEffects()) {
            target.addEffect(new MobEffectInstance(effect.getEffect(),
                    Math.max(effect.mapDuration(duration -> duration / 8), 1),
                    effect.getAmplifier(), effect.isAmbient(), effect.isVisible()), attacker);
            if (effect.getEffect().isInstantenous()) target.invulnerableTime = 0;
        }
        for (MobEffectInstance effect : new HashSet<>(customEffects)) {
            target.addEffect(new MobEffectInstance(effect), attacker);
            if (effect.getEffect().isInstantenous()) target.invulnerableTime = 0;
        }

        if (used + 1 >= max) {
            clearCoating(stack);
        } else {
            tag.putInt(MAX_POTION_COUNT, max);
            tag.putInt(USED_POTION_COUNT, used + 1);
        }
    }

    @Mod.EventBusSubscriber(
            modid = ImmortalersDelightMod.MODID,
            bus = Mod.EventBusSubscriber.Bus.FORGE
    )
    public static class ImmortalersKnifeEvents {
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void PillagersKnifeAttack(LivingHurtEvent event) {
            LivingEntity target = event.getEntity();
            if (event.isCanceled() || target.level().isClientSide || event.getAmount() <= 0.0F) return;
            DamageSource source = event.getSource();
            if (!(source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)
                    || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO))) return;
            if (!(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) return;
            ItemStack stack = attacker.getMainHandItem();
            if (stack.getItem() instanceof PillagersKnifeItem) {
                applyCoatingHit(stack, target, attacker);
            }
        }
    }

}
