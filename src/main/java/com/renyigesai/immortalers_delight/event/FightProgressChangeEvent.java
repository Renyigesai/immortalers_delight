package com.renyigesai.immortalers_delight.event;

import jdk.jfr.Event;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityEvent;

import java.util.List;

//定义事件用于捕捉boss的工具实体的扣血或回血。
public class FightProgressChangeEvent extends EntityEvent {
    private boolean isLost;
    private float count;


    public FightProgressChangeEvent(Entity entity, boolean isLost, float count) {
        super(entity);
        this.isLost = isLost;
        this.count = count;
    }

    public boolean isLost() {
        return isLost;
    }

    public void setLost(boolean lost) {
        isLost = lost;
    }

    public float getDProgress() {
        return count;
    }

    public void setDProgress(float count) {
        this.count = count;
    }
}
