package com.renyigesai.immortalers_delight.potion.immortaleffects;

import com.renyigesai.immortalers_delight.util.datautil.EffectData;
import com.renyigesai.immortalers_delight.util.task.TimekeepingTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

final class TimedEffectCleanup {
    private static final int CHECK_INTERVAL_TICKS = 20;

    private TimedEffectCleanup() {
    }

    static void clearExpired(Level level, Map<UUID, EffectData> effects, Consumer<LivingEntity> onExpire) {
        if (effects.isEmpty()) return;
        if (!(level instanceof ServerLevel serverLevel) || serverLevel != serverLevel.getServer().overworld()) {
            return;
        }
        if (serverLevel.getServer().getTickCount() % CHECK_INTERVAL_TICKS != 0) return;
        long now = TimekeepingTask.getImmortalTickTime();
        effects.forEach((id, data) -> {
            if (data.getTime() >= now) {
                return;
            }
            for (ServerLevel dimension : serverLevel.getServer().getAllLevels()) {
                if (dimension.getEntity(id) instanceof LivingEntity living && !living.isRemoved()) {
                    onExpire.accept(living);
                    return;
                }
            }
            effects.remove(id, data);
        });
    }
}
