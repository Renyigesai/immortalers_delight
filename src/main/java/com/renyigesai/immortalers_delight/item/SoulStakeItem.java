package com.renyigesai.immortalers_delight.item;

import com.renyigesai.immortalers_delight.Config;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightBlocks;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightSounds;
import com.renyigesai.immortalers_delight.potion.immortaleffects.StoredTimedEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ImmortalersDelightMod.MODID)
public class SoulStakeItem extends Item {
    private static final String STORED_ENTITY = "StoredEntity";
    private static final String STORED_MAX_HEALTH = "StoredMaxHealth";
    private static final String STORED_TIMED_EFFECTS = "StoredTimedEffects";
    private static final String TOOLTIP = "tooltip.immortalers_delight.soul_stake.";
    private static final int MAX_FILLED_NBT_BYTES = 1024 * 1024;

    private final boolean fragile;

    public SoulStakeItem(Properties properties, boolean fragile) {
        super(properties);
        this.fragile = fragile;
    }

    public static boolean isFilled(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains(STORED_ENTITY, Tag.TAG_COMPOUND);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(isFilled(stack) ? getDescriptionId() + ".filled" : getDescriptionId());
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isFilled(stack) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        CompoundTag itemData = stack.getTag();
        if (itemData == null || !itemData.contains(STORED_ENTITY, Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag data = itemData.getCompound(STORED_ENTITY);
        String id = data.getString("id");
        Component typeName = EntityType.byString(id).map(EntityType::getDescription).orElseGet(() -> Component.literal(id));
        Component name = typeName;
        if (data.contains("CustomName", Tag.TAG_STRING)) {
            try {
                Component customName = Component.Serializer.fromJson(data.getString("CustomName"));
                if (customName != null) {
                    name = Component.translatable(TOOLTIP + "named", customName, typeName);
                }
            } catch (com.google.gson.JsonParseException ignored) {
                // Fall back to the registered entity name if old or edited data has an invalid name.
            }
        }
        tooltip.add(Component.translatable(TOOLTIP + "entity", name).withStyle(ChatFormatting.AQUA));
        if (data.contains("Health", Tag.TAG_ANY_NUMERIC)) {
            String health = String.format(Locale.ROOT, "%.1f", data.getFloat("Health"));
            if (itemData.contains(STORED_MAX_HEALTH, Tag.TAG_ANY_NUMERIC)) {
                health += " / " + String.format(Locale.ROOT, "%.1f", itemData.getFloat(STORED_MAX_HEALTH));
            }
            tooltip.add(Component.translatable(TOOLTIP + "health", health).withStyle(ChatFormatting.GRAY));
        }
        if (Screen.hasShiftDown() || flag.isAdvanced()) {
            tooltip.add(Component.translatable(TOOLTIP + "id", id).withStyle(ChatFormatting.DARK_GRAY));
            if (data.contains("Age", Tag.TAG_ANY_NUMERIC)) {
                tooltip.add(Component.translatable(TOOLTIP + (data.getInt("Age") < 0 ? "baby" : "adult"))
                        .withStyle(ChatFormatting.GRAY));
            }
            if (data.hasUUID("UUID")) {
                tooltip.add(Component.literal(data.getUUID("UUID").toString()).withStyle(ChatFormatting.DARK_GRAY));
            }
            ListTag effects = data.getList("ActiveEffects", Tag.TAG_COMPOUND);
            for (int i = 0; i < effects.size(); i++) {
                MobEffectInstance effect = MobEffectInstance.load(effects.getCompound(i));
                if (effect != null) {
                    tooltip.add(Component.translatable(TOOLTIP + "effect", effect.getEffect().getDisplayName(),
                            effect.getAmplifier() + 1, MobEffectUtil.formatDuration(effect, 1.0F))
                            .withStyle(ChatFormatting.GRAY));
                }
            }
        } else {
            tooltip.add(Component.translatable(TOOLTIP + "details").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof SoulStakeItem) || isFilled(stack)
                || !(event.getTarget() instanceof Mob mob) || !canCapture(mob)) {
            return;
        }

        if (event.getLevel() instanceof ServerLevel serverLevel) {
            if (isOwnedByAnotherPlayer(mob, event.getEntity()) || Config.isSoulStakeBlacklisted(mob.getType())) {
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
                return;
            }
            CompoundTag entityData = new CompoundTag();
            if (!mob.saveAsPassenger(entityData)) {
                return;
            }
            boolean savedLeash = entityData.contains("Leash", Tag.TAG_COMPOUND);
            entityData.remove("Leash");
            CompoundTag filledTag = stack.hasTag() ? stack.getTag().copy() : new CompoundTag();
            filledTag.put(STORED_ENTITY, entityData);
            filledTag.putFloat(STORED_MAX_HEALTH, mob.getMaxHealth());
            CompoundTag timedEffects = StoredTimedEffects.snapshot(mob);
            if (!timedEffects.isEmpty()) {
                filledTag.put(STORED_TIMED_EFFECTS, timedEffects);
            }
            if (filledTag.sizeInBytes() > MAX_FILLED_NBT_BYTES) {
                event.getEntity().displayClientMessage(Component.translatable("message.immortalers_delight.soul_stake.too_large"), true);
                event.setCancellationResult(InteractionResult.FAIL);
                event.setCanceled(true);
                return;
            }
            stack.setTag(filledTag);
            StoredTimedEffects.suspend(mob);
            if (mob.isLeashed()) {
                mob.dropLeash(true, true);
            } else if (savedLeash) {
                mob.spawnAtLocation(Items.LEAD);
            }
            spawnSoulSandParticles(serverLevel, mob);
            mob.discard();
        }

        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }

    private static boolean canCapture(Mob mob) {
        // The End fight controller tracks its dragon independently of the entity's death logic.
        return mob.isAlive() && !(mob instanceof EnderDragon) && !mob.isVehicle()
                && (mob.getType().getCategory().isFriendly() || mob.getHealth() < mob.getMaxHealth() * 0.05F);
    }

    private static boolean isOwnedByAnotherPlayer(Mob mob, Player player) {
        if (mob instanceof OwnableEntity ownable) {
            UUID owner = ownable.getOwnerUUID();
            return owner != null && !owner.equals(player.getUUID());
        }
        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
        return release(context.getLevel(), context.getItemInHand(), Vec3.atBottomCenterOf(pos));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Vec3 forward = Vec3.directionFromRotation(0.0F, player.getYRot());
        Vec3 position = player.position().add(forward.scale(2.0D));
        return new InteractionResultHolder<>(release(level, stack, position), stack);
    }

    private InteractionResult release(Level level, ItemStack stack, Vec3 position) {
        if (!isFilled(stack)) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }

        CompoundTag entityData = stack.getTag().getCompound(STORED_ENTITY);
        Entity entity = EntityType.loadEntityRecursive(entityData.copy(), serverLevel, loaded -> {
            loaded.moveTo(position.x, position.y, position.z, loaded.getYRot(), loaded.getXRot());
            return loaded;
        });
        if (!(entity instanceof Mob mob) || !mob.isAlive() || mob instanceof EnderDragon || mob.isVehicle()
                || !serverLevel.isInWorldBounds(BlockPos.containing(position))
                || !serverLevel.getWorldBorder().isWithinBounds(mob.getBoundingBox())
                || !serverLevel.noCollision(mob) || !serverLevel.addFreshEntity(mob)) {
            return InteractionResult.FAIL;
        }

        StoredTimedEffects.resume(mob, stack.getTag().getCompound(STORED_TIMED_EFFECTS));
        stack.removeTagKey(STORED_ENTITY);
        stack.removeTagKey(STORED_MAX_HEALTH);
        stack.removeTagKey(STORED_TIMED_EFFECTS);
        spawnSoulSandParticles(serverLevel, mob);
        if (this.fragile) {
            int damage = stack.getDamageValue() + 1;
            if (damage >= stack.getMaxDamage()) {
                stack.shrink(1);
                serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK,
                                ImmortalersDelightBlocks.WRAITHSTONE_BRICK.get().defaultBlockState()),
                        position.x, position.y + 0.45, position.z, 30, 0.25, 0.25, 0.25, 0.11);
                serverLevel.playSound(null, position.x, position.y, position.z,
                        ImmortalersDelightSounds.FRAGILE_SOUL_STAKE_BREAK.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            } else {
                stack.setDamageValue(damage);
            }
        }
        return InteractionResult.CONSUME;
    }

    private static void spawnSoulSandParticles(ServerLevel level, Mob mob) {
        level.sendParticles(ParticleTypes.SOUL, mob.getX(), mob.getY(0.5D), mob.getZ(), 12,
                Math.min(0.8, mob.getBbWidth() * 0.35), Math.min(0.8, mob.getBbHeight() * 0.25),
                Math.min(0.8, mob.getBbWidth() * 0.35), 0.08);
    }
}
