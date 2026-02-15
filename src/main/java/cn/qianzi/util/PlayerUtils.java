package cn.qianzi.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class PlayerUtils {
    public static boolean isValidTarget(Entity e) {
        return e instanceof LivingEntity && e.isAlive();
    }
}
