package com.renyigesai.immortalers_delight.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.renyigesai.immortalers_delight.entities.SnifferSaddleStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class SnifferSaddleFurnaceMixin {
    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private static boolean immortalersDelight$updateFurnaceBlock(Level level, BlockPos pos, BlockState state, int flags,
            Operation<Boolean> original, Level tickLevel, BlockPos tickPos, BlockState tickState, AbstractFurnaceBlockEntity furnace) {
        return !(furnace instanceof SnifferSaddleStorage.SaddleFurnace) && original.call(level, pos, state, flags);
    }

    @WrapOperation(method = "serverTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;setChanged(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private static void immortalersDelight$markFurnaceBlockChanged(Level level, BlockPos pos, BlockState state,
            Operation<Void> original, Level tickLevel, BlockPos tickPos, BlockState tickState, AbstractFurnaceBlockEntity furnace) {
        if (!(furnace instanceof SnifferSaddleStorage.SaddleFurnace)) {
            original.call(level, pos, state);
        }
    }
}
