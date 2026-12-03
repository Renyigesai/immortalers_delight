package com.renyigesai.immortalers_delight.potion.immortaleffects;

import com.renyigesai.immortalers_delight.util.datautil.EffectData;
import com.renyigesai.immortalers_delight.util.task.ScheduledExecuteTask;
import com.renyigesai.immortalers_delight.util.task.TimekeepingTask;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

public final class StoredTimedEffects {
    private enum Effect {
        STUN("stun", StunEffect::getEntityMap),
        FREEZE("freeze", FreezeEffect::getEntityMap),
        DEATHLESS("deathless", DeathlessEffect::getEntityMap),
        KUUVAHKI("kuuvahki", KuuvahkiEffect::getEntityMap),
        GAS_POISON("gas_poison", GasPoisonEffect::getEntityMap, GasPoisonEffect::buildEffectTask),
        INEBRIATED("inebriated", InebriatedEffect::getEntityMap, InebriatedEffect::buildEffectTask),
        MAGICAL_REVERSE("magical_reverse", MagicalReverseEffect::getEntityMap, MagicalReverseEffect::buildEffectTask);

        private final String key;
        private final Supplier<Map<UUID, EffectData>> entries;
        private final TaskFactory taskFactory;

        Effect(String key, Supplier<Map<UUID, EffectData>> entries) {
            this(key, entries, null);
        }

        Effect(String key, Supplier<Map<UUID, EffectData>> entries, TaskFactory taskFactory) {
            this.key = key;
            this.entries = entries;
            this.taskFactory = taskFactory;
        }
    }

    @FunctionalInterface
    private interface TaskFactory {
        ScheduledExecuteTask create(int id, LivingEntity entity, double durationSeconds, int amplifier);
    }

    private StoredTimedEffects() {
    }

    public static CompoundTag snapshot(LivingEntity entity) {
        CompoundTag stored = new CompoundTag();
        long now = TimekeepingTask.getImmortalTickTime();
        for (Effect effect : Effect.values()) {
            EffectData data = effect.entries.get().get(entity.getUUID());
            if (data == null) {
                continue;
            }
            long remaining = data.getTime() - now;
            if (remaining > 0) {
                CompoundTag entry = new CompoundTag();
                entry.putLong("Remaining", remaining);
                entry.putInt("Amplifier", data.getAmplifier());
                stored.put(effect.key, entry);
            }
        }
        return stored;
    }

    public static void suspend(LivingEntity entity) {
        for (Effect effect : Effect.values()) {
            EffectData data = effect.entries.get().remove(entity.getUUID());
            if (data != null && effect.taskFactory != null) {
                ScheduledExecuteTask.cancel(data.getTaskId());
            }
        }
    }

    public static void resume(LivingEntity entity, CompoundTag stored) {
        long now = TimekeepingTask.getImmortalTickTime();
        for (Effect effect : Effect.values()) {
            CompoundTag entry = stored.getCompound(effect.key);
            long remaining = entry.getLong("Remaining");
            if (remaining <= 0 || remaining > Long.MAX_VALUE - now) {
                continue;
            }
            int amplifier = entry.getInt("Amplifier");
            int id = 0;
            if (effect.taskFactory != null) {
                do {
                    id = Short.MAX_VALUE + entity.getRandom().nextInt(Integer.MAX_VALUE - Short.MAX_VALUE);
                } while (ScheduledExecuteTask.getTaskFromID(id) != null);
            }
            EffectData data = new EffectData(entity.blockPosition(), now + remaining, amplifier, id);
            effect.entries.get().put(entity.getUUID(), data);
            if (effect == Effect.KUUVAHKI) {
                KuuvahkiEffect.saveTimer(entity, data);
            }
            if (effect.taskFactory != null) {
                effect.taskFactory.create(id, entity, remaining / 1000.0D, amplifier).start();
            }
        }
    }
}
