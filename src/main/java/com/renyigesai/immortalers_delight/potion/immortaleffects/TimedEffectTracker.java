package com.renyigesai.immortalers_delight.potion.immortaleffects;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.util.task.TimekeepingTask;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * 计时效果的公共部分：记录受影响的实体、效果等级与结束时刻，并清理过期记录。
 * 每种效果各持有一个实例，自身只需要实现具体逻辑。
 * 需要注意的是这里的信息不存盘，跟摔落高度一样退出游戏刷新，所以仅适用于短时间(几秒)的状态
 */
final class TimedEffectTracker {
    /** 效果记录，结束时刻使用 TimekeepingTask 的计时（毫秒，每tick增加50） */
    record Entry(long expireTime, int amplifier) {
        boolean isActive() {
            return TimekeepingTask.getImmortalTickTime() <= expireTime;
        }

        int remainingTicks() {
            return (int) ((expireTime - TimekeepingTask.getImmortalTickTime()) / 50);
        }
    }

    private static final int CHECK_INTERVAL_TICKS = 20;

    private final Map<UUID, Entry> entries = new ConcurrentHashMap<>();
    private final Consumer<LivingEntity> onExpire;

    /** @param onExpire 效果过期且实体仍存在时调用，需要负责移除记录与善后 */
    TimedEffectTracker(Consumer<LivingEntity> onExpire) {
        this.onExpire = onExpire;
    }

    /** 效果只在服务端处理，且实体必须存在 */
    static boolean isValidTarget(@Nullable LivingEntity entity) {
        return entity != null && !entity.isRemoved() && !entity.level().isClientSide();
    }

    /** 记录效果，持续时间单位为tick，会覆盖已有的记录 */
    Entry add(LivingEntity entity, int duration, int amplifier) {
        Entry entry = new Entry(TimekeepingTask.getImmortalTickTime() + duration * 50L, amplifier);
        entries.put(entity.getUUID(), entry);
        return entry;
    }

    void put(LivingEntity entity, Entry entry) {
        entries.put(entity.getUUID(), entry);
    }

    @Nullable
    Entry get(LivingEntity entity) {
        return entries.get(entity.getUUID());
    }

    @Nullable
    Entry remove(LivingEntity entity) {
        return entries.remove(entity.getUUID());
    }

    /** 是否存在记录，包括已过期但尚未清理的 */
    boolean has(LivingEntity entity) {
        return entries.containsKey(entity.getUUID());
    }

    /** 服务端实体是否正处于效果中 */
    boolean isActive(LivingEntity entity) {
        if (entity.level().isClientSide()) return false;
        Entry entry = get(entity);
        return entry != null && entry.isActive();
    }

    /** 在快捷栏上方提示玩家受到了效果 */
    static void notifyPlayer(LivingEntity entity, String effectName) {
        if (entity instanceof Player player) {
            player.displayClientMessage(Component.translatable("message." + ImmortalersDelightMod.MODID + ".effect." + effectName), true);
        }
    }

    /** 定期清除过期记录，正常情况下实体自身tick时就会移除，这里处理已卸载或消失的实体 */
    void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.START && !entries.isEmpty()) clearExpired(event.level);
    }

    private void clearExpired(Level level) {
        if (!(level instanceof ServerLevel serverLevel) || serverLevel != serverLevel.getServer().overworld()) return;
        if (serverLevel.getServer().getTickCount() % CHECK_INTERVAL_TICKS != 0) return;
        entries.forEach((id, entry) -> {
            if (entry.isActive()) return;
            for (ServerLevel dimension : serverLevel.getServer().getAllLevels()) {
                if (dimension.getEntity(id) instanceof LivingEntity living && !living.isRemoved()) {
                    onExpire.accept(living);
                    return;
                }
            }
            entries.remove(id, entry);
        });
    }
}
