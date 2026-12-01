package com.renyigesai.immortalers_delight.api;

import com.renyigesai.immortalers_delight.entities.SnifferSaddleStorage;
import net.minecraft.network.syncher.EntityDataAccessor;

public interface ISnifferSaddleData {
    EntityDataAccessor<Boolean> immortalersDelight$getHasSaddleAccessor();
    EntityDataAccessor<Boolean> immortalersDelight$getSaddleUpgradedAccessor();
    EntityDataAccessor<Boolean> immortalersDelight$getThreeSeatSaddleAccessor();
    SnifferSaddleStorage immortalersDelight$getSaddleStorage();
}
