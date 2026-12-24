package com.renyigesai.immortalers_delight.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.IItemHandler;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * 缓存机器的配方查询结果（包括“没有匹配配方”），只有原料种类或NBT变化时才重新查询。
 * 直接比对快照而不依赖物品栏通知，因此对物品栈的原地修改同样有效；
 * 定期过期用于在 /reload 后更新配方。
 */
public class InputRecipeCache<R> {
    private static final int EXPIRE_TICKS = 100;

    private final ItemStack[] snapshot;
    private Optional<R> cached = Optional.empty();
    private long lookupTime;
    private boolean valid = false;

    /**
     * @param inputSlots 参与配方匹配的槽位数，对应物品栏的 0 ~ inputSlots-1
     */
    public InputRecipeCache(int inputSlots) {
        this.snapshot = new ItemStack[inputSlots];
    }

    public Optional<R> get(Level level, IItemHandler inventory, Supplier<Optional<R>> lookup) {
        long age = level.getGameTime() - lookupTime;
        if (!valid || age < 0 || age >= EXPIRE_TICKS || inputsChanged(inventory)) {
            for (int i = 0; i < snapshot.length; i++) {
                snapshot[i] = inventory.getStackInSlot(i).copy();
            }
            cached = lookup.get();
            lookupTime = level.getGameTime();
            valid = true;
        }
        return cached;
    }

    private boolean inputsChanged(IItemHandler inventory) {
        for (int i = 0; i < snapshot.length; i++) {
            ItemStack current = inventory.getStackInSlot(i);
            if (current.isEmpty() != snapshot[i].isEmpty() || !ItemStack.isSameItemSameTags(current, snapshot[i])) {
                return true;
            }
        }
        return false;
    }
}
