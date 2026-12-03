package com.renyigesai.immortalers_delight.client.particle;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;

// 通用的带 int 参数的 ParticleOption，通过保存 ParticleType 适配多种粒子
public class IntParticleOption implements ParticleOptions {

    // 1. 反序列化器：直接利用传入的 type 构造对应粒子的 Option
    public static final Deserializer<IntParticleOption> DESERIALIZER = new Deserializer<>() {
        @Override
        public IntParticleOption fromCommand(ParticleType<IntParticleOption> type, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            int value = reader.readInt();
            return new IntParticleOption(type, value);
        }

        @Override
        public IntParticleOption fromNetwork(ParticleType<IntParticleOption> type, FriendlyByteBuf buffer) {
            return new IntParticleOption(type, buffer.readVarInt());
        }
    };

    // 2. Codec 改为静态方法：接收具体的 ParticleType，返回绑定该类型的 Codec
    public static Codec<IntParticleOption> codec(ParticleType<IntParticleOption> type) {
        return RecordCodecBuilder.create(instance ->
                instance.group(
                        Codec.INT.fieldOf("value").forGetter(IntParticleOption::getValue)
                ).apply(instance, val -> new IntParticleOption(type, val))
        );
    }

    private final ParticleType<IntParticleOption> type;
    private final int value;

    // 3. 构造方法：同时接收 ParticleType 和 int 参数
    public IntParticleOption(ParticleType<IntParticleOption> type, int value) {
        this.type = type;
        this.value = value;
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buffer) {
        buffer.writeVarInt(this.value);
    }

    @Override
    public String writeToString() {
        return String.format(Locale.ROOT, "%s %d",
                BuiltInRegistries.PARTICLE_TYPE.getKey(this.getType()),
                this.value
        );
    }

    // 4. 返回构造时传入的具体 ParticleType，不再硬编码单例
    @Override
    public @NotNull ParticleType<IntParticleOption> getType() {
        return this.type;
    }

    // Getter：获取存储的 int 参数（原 getCountdown）
    public int getValue() {
        return this.value;
    }
}

