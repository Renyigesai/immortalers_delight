
package com.renyigesai.immortalers_delight.mixin;

import com.renyigesai.immortalers_delight.api.ISnifferSaddleData;
import com.renyigesai.immortalers_delight.api.SnifferAnimations;
import com.renyigesai.immortalers_delight.api.SnifferRidingView;
import com.renyigesai.immortalers_delight.api.event.SnifferDropSeedEvent;
import com.renyigesai.immortalers_delight.entities.SnifferSaddleStorage;
import com.renyigesai.immortalers_delight.event.SnifferEvent;
import com.renyigesai.immortalers_delight.item.SnifferSaddleItem;
import com.renyigesai.immortalers_delight.item.SnifferSaddleUpgradeItem;
import com.renyigesai.immortalers_delight.network.ImmortalersNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.ArrayList;
import java.util.List;

@Mixin(Sniffer.class)
public abstract class SnifferMixin extends Animal implements PlayerRideableJumping, SnifferRidingView {
    @Unique private static final float MAX_FORWARD_DRIVE = 3.0F;
    @Unique private static final float FORWARD_ACCELERATION = MAX_FORWARD_DRIVE / 30.0F;
    @Unique private static final float COAST_DECELERATION = MAX_FORWARD_DRIVE / 18.0F;
    @Unique private static final float BRAKE_DECELERATION = MAX_FORWARD_DRIVE / 7.0F;
    @Unique private static final double RIDDEN_JUMP_VELOCITY = 0.57D;
    @Unique private static final float MAX_RIDDEN_HEAD_YAW = 45.0F;
    @Unique private static final float FIRST_PERSON_TURN_PER_TICK = 5.0F;
    @Unique private static final float FIRST_PERSON_TURN_HEAD_ANGLE = 15.0F;
    @Unique private static final int UPGRADED_SEAT_COUNT = 3;
    @Unique private static final double UPGRADED_SEAT_SPACING = 0.75D;

    @Unique private static final double PLAYER_SEAT_HEIGHT_OFFSET = 0.25D;

    @Unique private LivingEntity immortalersDelight$lastRider;
    @Unique private LivingEntity immortalersDelight$firstPersonRider;
    @Unique private float immortalersDelight$forwardDrive;
    @Unique private float immortalersDelight$turnHeadOffset;

    @Shadow @Final public AnimationState feelingHappyAnimationState;

    @Shadow protected abstract BlockPos getHeadBlock();

    protected SnifferMixin(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    @ModifyConstant(method = "createAttributes", constant = @Constant(doubleValue = 14.0D))
    private static double immortalersDelight$increaseMaxHealth(double vanillaHealth) {
        return 60.0D;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void immortalersDelight$tickHappyAnimation(CallbackInfo ci) {
        if (this.level() instanceof ServerLevel serverLevel) {
            int remaining = this.entityData.get(SnifferAnimations.HAPPY_TICKS);
            if (remaining > 0) {
                this.entityData.set(SnifferAnimations.HAPPY_TICKS, remaining - 1);
            }

            Sniffer sniffer = (Sniffer) (Object) this;
            if (sniffer.isAlive() && SnifferSaddleStorage.hasWorkstation(sniffer)) {
                ((ISnifferSaddleData) sniffer).immortalersDelight$getSaddleStorage().tick(serverLevel);
            }
        }
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        Sniffer sniffer = (Sniffer) (Object) this;
        if (this.level() instanceof ServerLevel level && SnifferSaddleStorage.hasWorkstation(sniffer)) {
            ((ISnifferSaddleData) sniffer).immortalersDelight$getSaddleStorage().dropContents(level);
        }
    }

    @Override
    public LivingEntity getControllingPassenger() {
        if (this.getFirstPassenger() instanceof Player driver && SnifferSaddleItem.hasSaddle((Sniffer) (Object) this)) {
            return driver;
        }
        return null;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        Sniffer sniffer = (Sniffer) (Object) this;
        if (SnifferSaddleItem.hasSaddle(sniffer) && SnifferSaddleUpgradeItem.hasThreeSeats(sniffer)) {
            return this.getPassengers().size() < UPGRADED_SEAT_COUNT;
        }
        return super.canAddPassenger(passenger);
    }

    @Override
    protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        Entity.MoveFunction position = passenger instanceof Player
                ? (rider, x, y, z) -> move.accept(rider, x, y + PLAYER_SEAT_HEIGHT_OFFSET, z)
                : move;

        if (!SnifferSaddleUpgradeItem.hasThreeSeats((Sniffer) (Object) this)) {
            super.positionRider(passenger, position);
            return;
        }

        int seat = this.getPassengers().indexOf(passenger);
        if (seat >= 0) {
            Vec3 offset = new Vec3(0.0D, 0.0D, (1 - seat) * UPGRADED_SEAT_SPACING)
                    .yRot(-this.getYRot() * Mth.DEG_TO_RAD);

            position.accept(
                    passenger,
                    this.getX() + offset.x,
                    this.getY() + this.getPassengersRidingOffset()
                            + passenger.getMyRidingOffset()
                            - (passenger instanceof Player ? 0.25D : 0.0D),
                    this.getZ() + offset.z
            );
        }
    }

    @Override
    public boolean canJump() {
        return this.isAlive() && this.getControllingPassenger() != null;
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        this.immortalersDelight$jumpWhileRidden();
    }

    @Override
    public void handleStartJump(int jumpPower) {
        this.immortalersDelight$jumpWhileRidden();
    }

    @Override
    public void handleStopJump() {
    }

    @Unique
    private void immortalersDelight$jumpWhileRidden() {
        Vec3 movement = this.getDeltaMovement();
        if (this.canJump() && this.onGround() && movement.y <= 0.0D) {
            this.setDeltaMovement(movement.x, RIDDEN_JUMP_VELOCITY + this.getJumpBoostPower(), movement.z);
            this.hasImpulse = true;
            ForgeHooks.onLivingJump(this);
        }
    }

    @Override
    public void immortalersDelight$setFirstPersonRider(LivingEntity rider, boolean firstPerson) {
        this.immortalersDelight$firstPersonRider = firstPerson ? rider : null;
    }

    @Unique
    private void immortalersDelight$updateRidingRotation(LivingEntity rider, boolean firstPerson) {
        float bodyYaw = this.getYRot();
        float headYaw = bodyYaw;
        float headPitch = 0.0F;

        if (!firstPerson) {
            this.immortalersDelight$turnHeadOffset = 0.0F;
            float yawDifference = Mth.wrapDegrees(rider.getYRot() - bodyYaw);
            boolean steering = rider.zza != 0.0F || rider.xxa != 0.0F;
            float headLimit = steering ? 0.0F : MAX_RIDDEN_HEAD_YAW;
            headYaw = bodyYaw + yawDifference;
            bodyYaw = headYaw - Mth.clamp(yawDifference, -headLimit, headLimit);
            headPitch = rider.getXRot() * 0.5F;
        } else {
            if (this.isControlledByLocalInstance()) {
                bodyYaw = Mth.wrapDegrees(bodyYaw - rider.xxa * FIRST_PERSON_TURN_PER_TICK);
            }

            float targetOffset = -rider.xxa * FIRST_PERSON_TURN_HEAD_ANGLE;
            this.immortalersDelight$turnHeadOffset = Mth.approach(
                    this.immortalersDelight$turnHeadOffset, targetOffset, 3.0F);
            headYaw = bodyYaw + this.immortalersDelight$turnHeadOffset;
        }

        this.setYRot(bodyYaw);
        this.setXRot(headPitch);
        this.yBodyRot = bodyYaw;
        this.setYHeadRot(headYaw);
    }

    @Override
    protected float tickHeadTurn(float bodyYaw, float movementAmount) {
        if (this.getControllingPassenger() != null) {
            this.yBodyRot = this.getYRot();
            return movementAmount;
        }
        return super.tickHeadTurn(bodyYaw, movementAmount);
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isAlive()) {
            LivingEntity rider = this.getControllingPassenger();
            if (rider != this.immortalersDelight$lastRider) {
                this.immortalersDelight$lastRider = rider;
                this.immortalersDelight$forwardDrive = 0.0F;
                this.immortalersDelight$turnHeadOffset = 0.0F;
            }

            if (this.immortalersDelight$firstPersonRider != rider) {
                this.immortalersDelight$firstPersonRider = null;
            }

            if (this.isVehicle() && rider != null) {
                boolean firstPerson = this.level().isClientSide
                        ? ImmortalersNetwork.PROXY.isFirstPersonPlayer(rider)
                        : this.immortalersDelight$firstPersonRider == rider;

                if (!this.level().isClientSide || this.isControlledByLocalInstance()) {
                    this.immortalersDelight$updateRidingRotation(rider, firstPerson);
                }

                float forward = rider.zza;
                float targetDrive = forward > 0.0F ? forward * MAX_FORWARD_DRIVE : 0.0F;
                float rate = FORWARD_ACCELERATION;
                if (forward <= 0.0F) {
                    rate = forward < 0.0F ? BRAKE_DECELERATION : COAST_DECELERATION;
                }

                this.immortalersDelight$forwardDrive = Mth.approach(
                        this.immortalersDelight$forwardDrive, targetDrive, rate);

                // Keep the boosted input within vanilla's travel vector limit.
                float speedScale = Math.max(1.0F, this.immortalersDelight$forwardDrive);
                float baseSpeed = (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * 0.6F;
                this.setSpeed(baseSpeed * speedScale);
                float strafe = firstPerson ? 0.0F : rider.xxa;

                super.travel(new Vec3(
                        strafe / speedScale,
                        travelVector.y,
                        this.immortalersDelight$forwardDrive / speedScale
                ));

                // 同步位置到客户端
                if (!this.level().isClientSide
                        && (this.getDeltaMovement().lengthSqr() > 1.0E-6D || this.tickCount % 20 == 0)) {
                    this.hasImpulse = true;
                }
            } else {
                // 没有骑乘时恢复正常移动
                super.travel(travelVector);
            }
        }
    }

    @Inject(method = "onSyncedDataUpdated", at = @At("TAIL"))
    private void immortalersDelight$receiveHappyAnimation(EntityDataAccessor<?> key, CallbackInfo ci) {
        if (key == SnifferAnimations.HAPPY_TICKS && this.level().isClientSide()) {
            if (this.entityData.get(SnifferAnimations.HAPPY_TICKS) > 0) {
                this.feelingHappyAnimationState.startIfStopped(this.tickCount);
            } else {
                this.feelingHappyAnimationState.stop();
            }
        }
    }

    @Inject(
            method = "dropSeed",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/animal/sniffer/Sniffer;getHeadBlock()Lnet/minecraft/core/BlockPos;",
                    shift = At.Shift.AFTER
            ),
            locals = LocalCapture.CAPTURE_FAILHARD
    )
    private void dropSeed(
            CallbackInfo ci,
            ServerLevel serverlevel,
            LootTable loottable,
            LootParams lootparams,
            List<ItemStack> list
    ) {
        Level level = this.level();
        BlockPos headBlock = getHeadBlock();
        SnifferDropSeedEvent snifferDropSeedEvent = new SnifferDropSeedEvent(
                level, headBlock, new ArrayList<>(list));
        MinecraftForge.EVENT_BUS.post(snifferDropSeedEvent);
        list.clear();
        list.addAll(snifferDropSeedEvent.getStacks());
        SnifferEvent.replaceNetherVanillaSeeds(serverlevel, headBlock, list);
    }

    @Override
    public boolean canFallInLove() {
        CompoundTag tag = this.getPersistentData();
        return (!tag.contains(SnifferEvent.SNIFFER_TAIL_REGENERATION_COOLDOWN, Tag.TAG_INT)
                || tag.getInt(SnifferEvent.SNIFFER_TAIL_REGENERATION_COOLDOWN) == 0)
                && super.canFallInLove();
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    protected boolean canRide(net.minecraft.world.entity.Entity entity) {
        return false;
    }
}
