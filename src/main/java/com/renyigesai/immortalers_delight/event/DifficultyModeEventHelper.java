package com.renyigesai.immortalers_delight.event;

import com.renyigesai.immortalers_delight.Config;
import com.renyigesai.immortalers_delight.init.ImmortalersDelightMobEffect;
import com.renyigesai.immortalers_delight.util.DifficultyModeUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber
public class DifficultyModeEventHelper {

    private static final Map<UUID, Float> entityDeathless = new ConcurrentHashMap<>();
    private static StrengthenConfig mobDynamicDamage;
    private static StrengthenConfig mobMinDamage;
    private static StrengthenConfig mobHighDamageCounteraction;

    //初始化
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onWorldLoad(LevelEvent.Load event) {
        if (mobDynamicDamage == null) mobDynamicDamage = StrengthenConfig.parse(Config.MOB_DYNAMIC_DAMAGE.get());
        if (mobMinDamage == null) mobMinDamage = StrengthenConfig.parse(Config.MOB_MIN_DAMAGE.get());
        if (mobHighDamageCounteraction == null) mobHighDamageCounteraction = StrengthenConfig.parse(Config.MOB_HIGH_DAMAGE_COUNTERACTION.get());
    }

    /** 一条强化规则的两个参数，含义见各事件 */
    private record StrengthenRule(float a, float b) {}

    /** 解析后的强化配置，加载时解析一次，避免每次受击都重复筛选与创建Tag */
    private record StrengthenConfig(Map<EntityType<?>, StrengthenRule> byType, Map<TagKey<EntityType<?>>, StrengthenRule> byTag) {

        static StrengthenConfig parse(List<? extends List<?>> source) {
            Map<EntityType<?>, StrengthenRule> byType = new HashMap<>();
            Map<TagKey<EntityType<?>>, StrengthenRule> byTag = new HashMap<>();
            for (List<?> entry : source) {
                if (entry.isEmpty() || !(entry.get(0) instanceof String name)) continue;
                float a = entry.size() > 1 && entry.get(1) instanceof Number number ? number.floatValue() : 0;
                float b = entry.size() > 2 && entry.get(2) instanceof Number number ? number.floatValue() : 1;
                StrengthenRule rule = new StrengthenRule(a, b);
                // 以 # 开头的是Tag，否则是实体ID；未安装的模组实体会被忽略
                boolean isTag = name.startsWith("#");
                ResourceLocation id = ResourceLocation.tryParse(isTag ? name.substring(1) : name);
                if (id == null) continue;
                if (isTag) {
                    byTag.put(TagKey.create(Registries.ENTITY_TYPE, id), rule);
                } else if (ForgeRegistries.ENTITY_TYPES.containsKey(id)) {
                    byType.put(ForgeRegistries.ENTITY_TYPES.getValue(id), rule);
                }
            }
            return new StrengthenConfig(byType, byTag);
        }

        /** 优先实名匹配；没有实名规则时，返回所有匹配的Tag规则 */
        List<StrengthenRule> match(EntityType<?> type) {
            StrengthenRule named = byType.get(type);
            if (named != null) return List.of(named);
            List<StrengthenRule> rules = new ArrayList<>();
            byTag.forEach((tag, rule) -> {
                if (type.is(tag)) rules.add(rule);
            });
            return rules;
        }
    }

    /**
     *  超凡模式下，怪物的伤害随目标血量提升，作用类似百分比伤害。
     *  使用梯度计算方法：例：普通怪物默认的最大增伤为1.5倍(在250点生命值时达到上限)，精英怪物最大增伤为3倍，
     *  则对精英怪，会先按照普通怪物的增伤系数增大到1.5倍，若目标的生命值大于250，溢出的再应用精英怪的增伤系数计算
     *  这个增伤不影响保底伤害。
     */
    @SubscribeEvent
    public static void ImmortalrsMobAttackProgressDamage(LivingHurtEvent event) {
        LivingEntity hurtOne = event.getEntity();
        if (!hurtOne.level().isClientSide) {
            if (DifficultyModeUtil.isPowerBattleMode() && Config.powerBattleModeStrengthenTheEnemies) {
                if (event.getSource().getEntity() instanceof LivingEntity attacker) {

                    float oldDamage = event.getAmount();
                    float buffer = 1;
                    for (StrengthenRule rule : mobDynamicDamage.match(attacker.getType())) {
                        buffer *= Math.min(1 + hurtOne.getMaxHealth() * rule.a(), rule.b());
                    }
                    event.setAmount(Math.max(oldDamage * buffer, 0.0F));
                }
            }
        }
    }

    /**
     *  保底伤害，用以制裁抗性V
     *  修改了实现原理，现在的原理为最终加算伤害值
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void ImmortalrsMobAttackMinDamage(LivingDamageEvent event) {

        if (DifficultyModeUtil.isPowerBattleMode() && Config.powerBattleModeStrengthenTheEnemies) {
            if (event.getSource().getEntity() instanceof LivingEntity attacker && !attacker.level().isClientSide) {
                LivingEntity hurtOne = event.getEntity();

                float minDamage = 0;
                for (StrengthenRule rule : mobMinDamage.match(attacker.getType())) {
                    minDamage += rule.a() * hurtOne.getMaxHealth() + rule.b();
                }

                if (hurtOne.hasEffect(ImmortalersDelightMobEffect.VULNERABLE.get())) {
                    int amplifier = Objects.requireNonNull(hurtOne.getEffect(ImmortalersDelightMobEffect.VULNERABLE.get())).getAmplifier();
                    minDamage *= (amplifier + 2);
                }

                if (minDamage > 0) {
                    event.setAmount(event.getAmount() + minDamage);
                }
            }
        }
    }

    /**
     *  伤害衰减：伤害大于x时，将衰减为[原伤害值/(1+(原伤害值*0.01x))]。
     *  根据怪物品级的不同，分母的上限分别为7,11,15。
     *  该事件触发时生物自定义hurt方法、Forge伤害事件、原版护甲法抗已经完成计算
     */
    @SubscribeEvent
    public static void ImmortalrsMobHurtDamageDecay(LivingDamageEvent event) {
        if (DifficultyModeUtil.isPowerBattleMode() && Config.powerBattleModeStrengthenTheEnemies) {
            LivingEntity hurtOne = event.getEntity();
            if (!hurtOne.level().isClientSide) {
                float oldDamage = event.getAmount();
                float damage = oldDamage;
                for (StrengthenRule rule : mobHighDamageCounteraction.match(hurtOne.getType())) {
                    damage /= Math.min(1 + oldDamage * rule.a(), rule.b());
                }
                event.setAmount(damage);
            }
        }
    }














}
