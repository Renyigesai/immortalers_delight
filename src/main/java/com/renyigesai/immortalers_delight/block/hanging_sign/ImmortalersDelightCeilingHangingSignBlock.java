package com.renyigesai.immortalers_delight.block.hanging_sign;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WoodType;

public class ImmortalersDelightCeilingHangingSignBlock extends CeilingHangingSignBlock {


    public ImmortalersDelightCeilingHangingSignBlock(Properties pProperties, WoodType pType) {
        super(pProperties, pType);
    }
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return new ImmortalersDelightHangingSignBlockEntity(pPos, pState);
    }
}