package com.renyigesai.immortalers_delight.block.warped_lantern;

import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.block.sextlotus_lantern.SextlotusLightHelper;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class WarpedLanternBlockEntity extends BlockEntity {

    //服务端已加载的灯笼，按维度与区块索引，作物生长时只需查询附近区块
    private static final Map<ResourceKey<Level>, Map<Long, Set<BlockPos>>> LOADED_LANTERNS = new ConcurrentHashMap<>();

    public WarpedLanternBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ImmortalersDelightBlocks.WARPED_LANTERN_ENTITY.get(), pPos, pBlockState);
    }
    public WarpedLanternBlockEntity(BlockEntityType<?> pType, BlockPos pPos, BlockState pBlockState) {
        super(pType, pPos, pBlockState);
    }

    //=======================基础功能部分，维护已加载灯笼的索引==========================//

    @Override
    public void setRemoved() {
        this.removeFromPoses();
        super.setRemoved();
    }
    //放置与区块加载时都会在设置level之后调用
    @Override
    public void clearRemoved() {
        super.clearRemoved();
        this.addToPoses();
    }
    @Override
    public void onChunkUnloaded() {
        this.removeFromPoses();
        super.onChunkUnloaded();
    }
    void addToPoses() {
        //旧存档中的月莲灯误存为本方块实体类型，需要排除
        if (!(this.level instanceof ServerLevel) || !(this.getBlockState().getBlock() instanceof WarpedLanternBlock)) return;
        LOADED_LANTERNS.computeIfAbsent(this.level.dimension(), key -> new ConcurrentHashMap<>())
                .computeIfAbsent(ChunkPos.asLong(this.worldPosition), key -> ConcurrentHashMap.newKeySet())
                .add(this.worldPosition);
    }
    void removeFromPoses() {
        if (!(this.level instanceof ServerLevel)) return;
        Map<Long, Set<BlockPos>> chunks = LOADED_LANTERNS.get(this.level.dimension());
        if (chunks == null) return;
        chunks.computeIfPresent(ChunkPos.asLong(this.worldPosition), (key, lanterns) -> {
            lanterns.remove(this.worldPosition);
            return lanterns.isEmpty() ? null : lanterns;
        });
    }

    //=======================事件部分，实现催熟逻辑==========================//

    @Mod.EventBusSubscriber(
            modid = ImmortalersDelightMod.MODID,
            bus = Mod.EventBusSubscriber.Bus.FORGE
    )
    public static class WarpedLanternBlockEvents {
        private static final int RANGE = 2;
        //等待额外随机刻的作物，在所属维度的下一tick统一处理
        private static final Map<ResourceKey<Level>, Set<BlockPos>> PENDING_CROPS = new HashMap<>();

        @SubscribeEvent
        public static void onBlockGrow(BlockEvent.CropGrowEvent.Pre event) {
            if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
            Map<Long, Set<BlockPos>> chunks = LOADED_LANTERNS.get(serverLevel.dimension());
            if (chunks == null || chunks.isEmpty() || serverLevel.random.nextInt(4) != 0) return;

            BlockPos cropPos = event.getPos();
            for (int chunkX = (cropPos.getX() - RANGE) >> 4; chunkX <= (cropPos.getX() + RANGE) >> 4; chunkX++) {
                for (int chunkZ = (cropPos.getZ() - RANGE) >> 4; chunkZ <= (cropPos.getZ() + RANGE) >> 4; chunkZ++) {
                    Set<BlockPos> lanterns = chunks.get(ChunkPos.asLong(chunkX, chunkZ));
                    if (lanterns == null) continue;
                    for (BlockPos lanternPos : lanterns) {
                        if (Math.abs(cropPos.getX() - lanternPos.getX()) <= RANGE
                                && Math.abs(cropPos.getY() - lanternPos.getY()) <= RANGE
                                && Math.abs(cropPos.getZ() - lanternPos.getZ()) <= RANGE) {
                            spawnParticle(serverLevel, lanternPos, 0);
                            PENDING_CROPS.computeIfAbsent(serverLevel.dimension(), key -> new HashSet<>()).add(cropPos.immutable());
                        }
                    }
                }
            }
        }

        @SubscribeEvent
        public static void doExtraTick(@Nonnull TickEvent.LevelTickEvent event) {
            if (event.phase != TickEvent.Phase.START || !(event.level instanceof ServerLevel serverLevel)) return;
            //先取出再处理，随机刻中可能会再次触发生长事件
            Set<BlockPos> crops = PENDING_CROPS.remove(serverLevel.dimension());
            if (crops == null) return;
            for (BlockPos pos : crops) {
                BlockState state = SextlotusLightHelper.getBlockStateIfLoaded(serverLevel, pos);
                if (!state.isAir() && state.getBlock().isRandomlyTicking(state)) {
                    spawnParticle(serverLevel, pos, 1);
                    state.randomTick(serverLevel, pos, serverLevel.getRandom());
                }
            }
        }

        @SubscribeEvent
        public static void onLevelUnload(LevelEvent.Unload event) {
            if (event.getLevel() instanceof ServerLevel serverLevel) {
                LOADED_LANTERNS.remove(serverLevel.dimension());
                PENDING_CROPS.remove(serverLevel.dimension());
            }
        }

        private static void spawnParticle(Level level, BlockPos pPos, int type) {
            if (level instanceof ServerLevel serverLevel) {
                Vec3 center = new Vec3(pPos.getX() + 0.5, pPos.getY() + 0.5, pPos.getZ() + 0.5);
                double radius = 1.1;
                for (int i = 0; i < 11; i++) {
                    double angle = 2 * Math.PI * Math.random();
                    double r = radius * Math.sqrt(Math.random());
                    double x = center.x + r * Math.cos(angle);
                    double z = center.z + r * Math.sin(angle);
                    double y = center.y;
                    if (type == 0) {
                        serverLevel.sendParticles(
                                ParticleTypes.SCULK_SOUL, x, y, z, 1, 0, 0, 0, 0.025
                        );
                    } else serverLevel.sendParticles(
                            ParticleTypes.EGG_CRACK, x, y, z, 1, 0, 0, 0, 0.025
                    );
                }
            }
        }
    }

}
