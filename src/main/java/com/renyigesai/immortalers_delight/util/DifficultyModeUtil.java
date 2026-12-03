package com.renyigesai.immortalers_delight.util;

import com.renyigesai.immortalers_delight.Config;
import com.renyigesai.immortalers_delight.ImmortalersDelightMod;
import com.renyigesai.immortalers_delight.message.PowerBattleModeMessage;
import com.renyigesai.immortalers_delight.network.ImmortalersNetwork;
import com.renyigesai.immortalers_delight.util.datautil.datasaveloadhelper.DifficultyModeSaveLoadHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class DifficultyModeUtil {

    private static boolean isPowerBattleMode = false;
    private static boolean lastBroadcastMode;
    private static byte damageProgress = 0;
    private static byte healthProgress = 0;
    private static byte armorProgress = 0;
    private static byte armorToughnessProgress = 0;
    @SubscribeEvent
    public static void onPlayerAttackOrHurt(LivingHurtEvent evt) {
        LivingEntity hurtOne = evt.getEntity();
        if (hurtOne.level().isClientSide()) return;
        Entity attacker = evt.getSource().getEntity();
        //System.out.println("这里是难度控制");
        if (Config.powerBattleMode != null && Config.powerBattleMode.equals("false")){
            return;
        }
        if (hurtOne instanceof Player player) {
            checkPlayerAttribute(player, evt.getAmount());
        }
        if (attacker instanceof Player player) {
            checkPlayerAttribute(player, evt.getAmount());
        }
         //System.out.println("玩家总得分" +  (damageProgress + healthProgress + armorProgress + armorToughnessProgress));
        if (damageProgress + healthProgress + armorProgress + armorToughnessProgress >= 4) {
            isPowerBattleMode = true;
            //给世界所有玩家触发进度
            hurtOne.level().players().forEach(player ->{
                if (player instanceof ServerPlayer serverPlayer){
                    ImmortalersDelightMod.POWER_BATTLE_MODE_TRIGGER.trigger(serverPlayer);
                }
            });
        }
    }
    public static void checkPlayerAttribute(Player player, float damageAmount) {
        if (player.getMaxHealth() >= 200) {
            healthProgress = 2;
            //System.out.println( "玩家的血量等级" + healthProgress);
        } else if (player.getMaxHealth() >= 80) {
            healthProgress = 1;
            //System.out.println( "玩家的血量等级" + healthProgress);
        }
        if (player.getArmorValue() >= 40) {
            armorProgress = 2;
            //System.out.println( "玩家的护甲等级" + armorProgress);
        } else if (player.getArmorValue() >= 30) {
            armorProgress = 1;
            //System.out.println( "玩家的护甲等级" + armorProgress);
        }
        double armorToughness = player.getAttribute(Attributes.ARMOR_TOUGHNESS) == null ? 0.0F : player.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        if (armorToughness >= 20) {
            armorToughnessProgress = 1;
        }
        double damage = player.getAttribute(Attributes.ATTACK_DAMAGE) == null ? 0.0F : player.getAttribute(Attributes.ATTACK_DAMAGE).getValue();
        if (damage >= 100 || damageAmount >= 200) {
            damageProgress = 2;
            //System.out.println( "玩家的伤害等级" + damageProgress);
        } else if (damage >= 40 || damageAmount > 60) {
            damageProgress = 1;
            //System.out.println( "玩家的伤害等级" + damageProgress);
        }
    }

    public static boolean isPowerBattleMode() {
        Boolean syncedMode = ImmortalersNetwork.PROXY.getSyncedPowerBattleMode();
        return syncedMode != null ? syncedMode : getServerPowerBattleMode();
    }

    private static boolean getServerPowerBattleMode() {
        if (Config.powerBattleMode != null && Config.powerBattleMode.equals("true")) return true;
        if (Config.powerBattleMode != null && Config.powerBattleMode.equals("false")) return false;
        return isPowerBattleMode;
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ImmortalersNetwork.sendNonLocal(new PowerBattleModeMessage(getServerPowerBattleMode()), player);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        boolean enabled = getServerPowerBattleMode();
        if (enabled != lastBroadcastMode) {
            lastBroadcastMode = enabled;
            ImmortalersNetwork.sendMSGToAll(new PowerBattleModeMessage(enabled));
        }
    }

    @SubscribeEvent
    public static void onWorldLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            if (DifficultyModeSaveLoadHelper.loadDifficultyMode(serverLevel) != null) {
                isPowerBattleMode = DifficultyModeSaveLoadHelper.loadDifficultyMode(serverLevel);
//                if (isPowerBattleMode){
//                    serverLevel.players().forEach(ImmortalersDelightMod.POWER_BATTLE_MODE_TRIGGER::trigger);
//                }
                //System.out.println("[ImmortalersDelight] 读取存档中信息成功！");
            }
        }
        //System.out.println("现在的模式设置是：" + isPowerBattleMode);
    }
}
