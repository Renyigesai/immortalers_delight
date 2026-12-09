package com.renyigesai.immortalers_delight.init;

import com.mojang.serialization.Codec;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.client.particle.*;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ImmortalersDelightParticleTypes {
    public static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, ImmortalersDelightMod.MODID);
    public static final RegistryObject<SimpleParticleType> KWAT = REGISTRY.register("kwat", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> SNIFFER_FUR = REGISTRY.register("sniffer_fur", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> STUN = REGISTRY.register("stun", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> HUGE_SMOKE = REGISTRY.register("huge_smoke", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> GAS_SMOKE = REGISTRY.register("gas_smoke", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> BLADE_LIGHT = REGISTRY.register("blade_light", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> REDGOLD_FLAME = REGISTRY.register("redgold_flame", () -> new SimpleParticleType(false));
    // 2. 注册带参数的粒子类型：ShockWaveParticle
    // 第一个参数：粒子ID（yourmod:extra_size）
    // 第二个参数：是否为“永远显示”（false=按常规视距渲染）
    // 第三个参数：关联ParticleOption的反序列化器

    public static final RegistryObject<ParticleType<IntParticleOption>> SHOCK_WAVE =
            REGISTRY.register("shock_wave",
                    () -> new ParticleType<>(false, IntParticleOption.DESERIALIZER) {
                        @Override
                        public Codec<IntParticleOption> codec() {
                            return IntParticleOption.codec(this);
                        }
                    }
            );

    public static final RegistryObject<ParticleType<SpiralSoulParticleOption>> SPIRAL_SOUL =
            REGISTRY.register("spiral_soul",
                    () -> new ParticleType<>(false, SpiralSoulParticleOption.DESERIALIZER) {
                        @Override
                        public Codec<SpiralSoulParticleOption> codec() {
                            return SpiralSoulParticleOption.CODEC;
                        }
                    }
            );
    public static final RegistryObject<ParticleType<SnowFogParticleOption>> SNOW_FOG =
            REGISTRY.register("snow_fog",
                    () -> new ParticleType<>(false, SnowFogParticleOption.DESERIALIZER) {
                        @Override
                        public Codec<SnowFogParticleOption> codec() {
                            return SnowFogParticleOption.CODEC;
                        }
                    }
            );
    public static final RegistryObject<SimpleParticleType> MOONLIGHT_BEAM = REGISTRY.register("moonlight_beam", () -> new SimpleParticleType(false));
    //public static final RegistryObject<SimpleParticleType> INFERNAL_FORGING_SCREEN_LAYER = REGISTRY.register("infernal_forging_screen_layer", () -> new SimpleParticleType(false));


    public static final RegistryObject<ParticleType<ScreenLayerParticleOption>> INFERNAL_FORGING_SCREEN_LAYER =
            REGISTRY.register("infernal_forging_screen_layer",
                    () -> new ParticleType<>(false, ScreenLayerParticleOption.DESERIALIZER) {
                        @Override
                        public Codec<ScreenLayerParticleOption> codec() {
                            return ScreenLayerParticleOption.CODEC;
                        }
                    }
            );

    public static final RegistryObject<ParticleType<CircleTwinkleParticleOption>> CIRCLE_TWINKLE =
            REGISTRY.register("circle_twinkle",
                    () -> new ParticleType<>(false, CircleTwinkleParticleOption.DESERIALIZER) {
                @Override
                public Codec<CircleTwinkleParticleOption> codec() {return CircleTwinkleParticleOption.CODEC;}
            }

    );
    public static final RegistryObject<ParticleType<TwinkleParticleOption>> TWINKLE =
            REGISTRY.register("twinkle",
                    () -> new ParticleType<>(false, TwinkleParticleOption.DESERIALIZER) {
                        @Override
                        public Codec<TwinkleParticleOption> codec() {return TwinkleParticleOption.CODEC;}
                    }

            );

    public static final RegistryObject<SimpleParticleType> PURPLE_LIGHT = REGISTRY.register("purple_light", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> GOLDEN_LIGHT = REGISTRY.register("golden_light", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> PURPLE_GLIMMER = REGISTRY.register("purple_glimmer", () -> new SimpleParticleType(false));

    public static final RegistryObject<SimpleParticleType> GOLDEN_GLIMMER = REGISTRY.register("golden_glimmer", () -> new SimpleParticleType(false));

    public static final RegistryObject<ParticleType<BlockParticleOption>> SHOCKED_BLOCK =
            REGISTRY.register("shocked_block",
                    () -> new ParticleType<BlockParticleOption>(false, BlockParticleOption.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<BlockParticleOption> codec() {
                            return BlockParticleOption.codec(this);
                        }
                    });
    public static final RegistryObject<ParticleType<BlockParticleOption>> RISE_BLOCK =
            REGISTRY.register("rise_block",
                    () -> new ParticleType<BlockParticleOption>(false, BlockParticleOption.DESERIALIZER) {
                        @Override
                        public com.mojang.serialization.Codec<BlockParticleOption> codec() {
                            return BlockParticleOption.codec(this);
                        }
                    });
    public static final RegistryObject<SimpleParticleType> HATRED_FLAME = REGISTRY.register("hatred_flame", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> WARMING_RING_BIG = REGISTRY.register("warming_ring_big", () -> new SimpleParticleType(false));

    public static final RegistryObject<ParticleType<IntParticleOption>> SOUL_SHOCK_WAVE =
            REGISTRY.register("soul_shock_wave",
                    () -> new ParticleType<>(false, IntParticleOption.DESERIALIZER) {
                        @Override
                        public Codec<IntParticleOption> codec() {
                            // 传入 this，将当前匿名内部类实例（即 SOUL_SHOCK_WAVE 的 ParticleType）绑定到 Codec
                            return IntParticleOption.codec(this);
                        }
                    }
            );
    public static final RegistryObject<SimpleParticleType> SOUL_EXPLOSION = REGISTRY.register("explosion_soul", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> SMALL_HATRED_FLAME = REGISTRY.register("small_hatred_flame", () -> new SimpleParticleType(false));


}
