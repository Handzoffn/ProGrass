package cn.qianzi.modules;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class GuidedBulletModule {
    public static boolean enabled = false;
    public static float turnRate = 0.5f;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (!enabled) return;
        // 占位：遍历特定子弹实体并调整速度向量
    }
}
