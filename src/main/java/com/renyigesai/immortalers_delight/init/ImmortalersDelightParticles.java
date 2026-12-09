package com.renyigesai.immortalers_delight.init;

import com.renyigesai.immortalers_delight.client.particle.*;
import net.minecraft.client.particle.FlameParticle;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ImmortalersDelightParticles {
    @SubscribeEvent
    public static void registerParticles(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ImmortalersDelightParticleTypes.KWAT.get(), KwatParticle::provider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.SNIFFER_FUR.get(), SnifferFurParticle::provider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.STUN.get(), StunParticle::provider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.HUGE_SMOKE.get(), HugeSmokeParticle::baseSmokeProvider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.GAS_SMOKE.get(), GasSmokeParticle::gasSmokeProvider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.SHOCK_WAVE.get(),ShockWaveParticle::shockWaveParticleProvider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.SPIRAL_SOUL.get(), SpiralSoulParticle::spiralSoulParticleProvider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.SNOW_FOG.get(), SnowFogParticle::snowFogParticleProvider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.MOONLIGHT_BEAM.get(), MoonlightBeamParticle::moonlightBeamParticleProvider);
        //event.registerSpriteSet(ImmortalersDelightParticleTypes.INFERNAL_FORGING_SCREEN_LAYER.get(), ScreenLayerParticle::screenLayerParticleProvider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.INFERNAL_FORGING_SCREEN_LAYER.get(), ScreenLayerParticle::screenLayerParticleProvider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.CIRCLE_TWINKLE.get(), CircleTwinkleParticle::baseSmokeProvider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.TWINKLE.get(), TwinkleParticle::baseSmokeProvider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.GOLDEN_LIGHT.get(), GoldenLightParticle::provider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.PURPLE_LIGHT.get(), PurpleLightParticle::provider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.GOLDEN_GLIMMER.get(), GoldenGlimmerParticle::provider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.PURPLE_GLIMMER.get(), PurpleGlimmerParticle::provider);
        event.registerSpecial(ImmortalersDelightParticleTypes.SHOCKED_BLOCK.get(), new ShockedBlockParticle.Provider());
        event.registerSpecial(ImmortalersDelightParticleTypes.RISE_BLOCK.get(), new RiseBlockParticle.Provider());
        event.registerSpriteSet(ImmortalersDelightParticleTypes.BLADE_LIGHT.get(), BladeLightParticle::provider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.REDGOLD_FLAME.get(), sprites -> {
            FlameParticle.Provider flameProvider = new FlameParticle.Provider(sprites);
            return (type, level, x, y, z, xSpeed, ySpeed, zSpeed) -> {
                float scale = 0.5F + level.random.nextFloat() * 1.5F;
                return flameProvider.createParticle(type, level, x, y, z, xSpeed, ySpeed, zSpeed).scale(scale);
            };
        });
        event.registerSpriteSet(ImmortalersDelightParticleTypes.HATRED_FLAME.get(), HatredFlameParticle::provider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.WARMING_RING_BIG.get(), WarmingRingBigParticle::provider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.SOUL_SHOCK_WAVE.get(),SoulShockWaveParticle::provider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.SOUL_EXPLOSION.get(), SoulExplosionParticle::provider);
        event.registerSpriteSet(ImmortalersDelightParticleTypes.SMALL_HATRED_FLAME.get(), SmallHatredFlameParticle::provider);

    }

}
