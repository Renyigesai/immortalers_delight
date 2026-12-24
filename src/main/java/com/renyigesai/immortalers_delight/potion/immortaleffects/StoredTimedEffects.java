package com.renyigesai.immortalers_delight.potion.immortaleffects;

import com.renyigesai.immortalers_delight.util.task.TimekeepingTask;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;

/** 用于在灵魂桩收取与释放生物时，保存并恢复其身上的计时效果 */
public final class StoredTimedEffects {
    // 键名会写入物品NBT，不可更改；旧版本写入的其他键（gas_poison等）会被忽略
    private static final Map<String, TimedEffectTracker> EFFECTS = Map.of(
            "stun", StunEffect.TRACKER,
            "freeze", FreezeEffect.TRACKER,
            "deathless", DeathlessEffect.TRACKER,
            "kuuvahki", KuuvahkiEffect.TRACKER
    );

    private StoredTimedEffects() {
    }

    public static CompoundTag snapshot(LivingEntity entity) {
        CompoundTag stored = new CompoundTag();
        long now = TimekeepingTask.getImmortalTickTime();
        EFFECTS.forEach((key, tracker) -> {
            TimedEffectTracker.Entry data = tracker.get(entity);
            if (data == null) return;
            long remaining = data.expireTime() - now;
            if (remaining > 0) {
                CompoundTag entry = new CompoundTag();
                entry.putLong("Remaining", remaining);
                entry.putInt("Amplifier", data.amplifier());
                stored.put(key, entry);
            }
        });
        return stored;
    }

    public static void suspend(LivingEntity entity) {
        EFFECTS.values().forEach(tracker -> tracker.remove(entity));
    }

    public static void resume(LivingEntity entity, CompoundTag stored) {
        long now = TimekeepingTask.getImmortalTickTime();
        EFFECTS.forEach((key, tracker) -> {
            CompoundTag entry = stored.getCompound(key);
            long remaining = entry.getLong("Remaining");
            if (remaining <= 0 || remaining > Long.MAX_VALUE - now) return;
            TimedEffectTracker.Entry data = new TimedEffectTracker.Entry(now + remaining, entry.getInt("Amplifier"));
            tracker.put(entity, data);
            if (tracker == KuuvahkiEffect.TRACKER) KuuvahkiEffect.saveTimer(entity, data);
        });
    }
}
