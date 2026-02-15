package cn.qianzi.server;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import cn.qianzi.ProGrassMod;

/**
 * 服务器端事件处理器
 * 处理伤害取消等服务器端逻辑
 */
@Mod.EventBusSubscriber
public class ServerEventHandler {
    
    /**
     * 监听攻击事件 - 完全取消攻击
     * 这样对方连攻击提示都没有
     */
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntity() instanceof Player player) {
            // 检查玩家是否开启了 AntiAim（通过持久数据标记）
            if (player.getPersistentData().getBoolean("ProGrassAntiAim")) {
                // 完全取消攻击，对方不会有任何提示
                event.setCanceled(true);
                ProGrassMod.LOGGER.debug("[ProGrass] 服务器端取消对 {} 的攻击", player.getName().getString());
            }
        }
    }
    
    /**
     * 监听伤害事件 - 双重保险
     */
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (player.getPersistentData().getBoolean("ProGrassAntiAim")) {
                event.setCanceled(true);
                event.setAmount(0);
            }
        }
    }
}
