package cn.qianzi.modules;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.TickEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import cn.qianzi.ProGrassMod;
import cn.qianzi.util.PlayerUtils;
import cn.qianzi.util.VisibilityUtils;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = ProGrassMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class AutoFireModule {
    // 基本设置
    public static boolean enabled = false;
    
    // 模式: 0 = 跟随自瞄, 1 = 独立触发
    public static int fireMode = 0;
    public static final String[] MODE_NAMES = {"跟随自瞄", "独立触发"};
    
    // 触发设置
    public static double triggerRange = 100.0D;          // 触发距离
    public static float triggerFov = 5.0f;               // 触发FOV（独立模式用，度数）
    public static int fireInterval = 100;                // 开火间隔（毫秒）
    public static boolean requireLineOfSight = true;     // 需要视线
    public static boolean wallFire = false;              // 隔墙开火
    
    // 连发设置
    public static int burstCount = 1;                    // 每次开火的子弹数（连发）
    public static int burstDelay = 50;                   // 连发间隔（毫秒）
    
    // 内部状态
    private static long lastFireTime = 0;
    private static Entity currentTarget = null;
    private static int burstShotsRemaining = 0;
    private static long lastBurstTime = 0;
    
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!enabled) return;
        
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.options == null) return;
        
        long currentTime = System.currentTimeMillis();
        
        // 处理连发逻辑
        if (burstShotsRemaining > 0) {
            if (currentTime - lastBurstTime >= burstDelay) {
                pressAttackKey(mc);
                burstShotsRemaining--;
                lastBurstTime = currentTime;
            }
            return;
        }
        
        // 检查开火间隔
        if (currentTime - lastFireTime < fireInterval) return;
        
        boolean shouldFire = false;
        
        if (fireMode == 0) {
            // 跟随自瞄模式：当Aimbot有目标时开火
            shouldFire = AimbotModule.enabled && AimbotModule.hasTarget;
        } else {
            // 独立触发模式：准星对准敌人时开火
            currentTarget = findTargetInCrosshair(mc.player);
            shouldFire = currentTarget != null;
        }
        
        if (shouldFire) {
            // 开始连发
            burstShotsRemaining = burstCount - 1; // 第一发立即打出
            lastFireTime = currentTime;
            lastBurstTime = currentTime;
            pressAttackKey(mc);
        }
    }
    
    /**
     * 查找准星对准的目标
     */
    private static Entity findTargetInCrosshair(Player player) {
        List<Entity> targets = getTargetsInRange(player, triggerRange);
        Entity bestTarget = null;
        double bestAngle = triggerFov;
        
        Vec3 lookVec = player.getLookAngle();
        Vec3 eyePos = player.getEyePosition();
        
        for (Entity target : targets) {
            // 获取目标位置（瞄准上半身）
            Vec3 targetPos = target.position().add(0, target.getEyeHeight() * 0.8, 0);
            Vec3 toTarget = targetPos.subtract(eyePos).normalize();
            
            // 计算角度
            double angle = Math.acos(Math.max(-1, Math.min(1, lookVec.dot(toTarget)))) * 180 / Math.PI;
            
            if (angle < bestAngle) {
                // 检查视线
                if (!wallFire && requireLineOfSight) {
                    if (!VisibilityUtils.canSee(player, target)) {
                        continue;
                    }
                }
                
                bestAngle = angle;
                bestTarget = target;
            }
        }
        
        return bestTarget;
    }
    
    /**
     * 获取范围内的目标列表
     */
    private static List<Entity> getTargetsInRange(Player player, double range) {
        List<Entity> list = new ArrayList<>();
        for (Entity e : player.level().getEntities(player, player.getBoundingBox().inflate(range))) {
            if (e instanceof LivingEntity && e != player && PlayerUtils.isValidTarget(e)) {
                list.add(e);
            }
        }
        return list;
    }
    
    /**
     * 模拟攻击按键
     */
    private static void pressAttackKey(Minecraft mc) {
        if (mc.options == null || mc.options.keyAttack == null) return;
        
        // 设置按键状态为按下
        mc.options.keyAttack.setDown(true);
        
        // 在下一tick释放（通过延迟释放）
        new Thread(() -> {
            try {
                Thread.sleep(10); // 短暂延迟后释放
                Minecraft.getInstance().execute(() -> {
                    if (Minecraft.getInstance().options != null) {
                        Minecraft.getInstance().options.keyAttack.setDown(false);
                    }
                });
            } catch (InterruptedException ignored) {}
        }).start();
    }
    
    /**
     * 重置状态
     */
    public static void reset() {
        currentTarget = null;
        lastFireTime = 0;
        burstShotsRemaining = 0;
    }
}
