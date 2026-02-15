package cn.qianzi.modules;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import cn.qianzi.ProGrassMod;
import cn.qianzi.util.PlayerUtils;
import cn.qianzi.util.VisibilityUtils;
import cn.qianzi.config.ModuleConfig;
import java.util.List;
import java.util.ArrayList;

@Mod.EventBusSubscriber(modid = ProGrassMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class AimbotModule {
    public static boolean enabled = false;
    public static double maxTargetRange = 100.0D;
    public static float fovRadius = 50f;
    public static float smoothFactor = 15f;
    public static float predictionScale = 0.3f;
    public static boolean hasTarget = false;
    public static float aimPointSmooth = 0.5f;
    public static boolean showFovCircle = true;
    public static int aimPoint = 0;
    
    // 视线与隔墙自瞄配置
    public static boolean checkLineOfSight = true;
    public static boolean wallAim = false;  // 隔墙自瞄（开启后无视视线检测）
    
    // 其他配置
    public static float trackingSpeedMultiplier = 2.0f;
    public static float movingTargetPrediction = 0.5f;
    public static float lockStrength = 0.8f;
    
    private static Entity currentTarget = null;
    private static int lastSwitchTick = 0;
    private static Vec3 smoothedAimPoint = null;
    private static float lastYaw = 0f;
    private static float lastPitch = 0f;
    private static Vec3 lastTargetPos = null;
    private static double targetSpeed = 0;
    private static int lockCounter = 0;

    public static void clearTarget() { 
        currentTarget = null; 
        smoothedAimPoint = null; 
        lastTargetPos = null;
        targetSpeed = 0;
        lockCounter = 0;
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiOverlayEvent.Post event) {
        if (!enabled || !showFovCircle) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getWindow() == null) return;
        float centerX = mc.getWindow().getGuiScaledWidth() / 2f;
        float centerY = mc.getWindow().getGuiScaledHeight() / 2f;
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.lineWidth(1.5F);
        buffer.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        PoseStack poseStack = event.getGuiGraphics().pose();
        Matrix4f mat = poseStack.last().pose();
        float r = hasTarget ? 1f : 1f, g = hasTarget ? 0f : 1f, b = hasTarget ? 0f : 1f, a = 0.6f;
        for (int i = 0; i <= 64; i++) {
            float angle = (float) (2 * Math.PI * i / 64);
            buffer.vertex(mat, centerX + (float)Math.cos(angle) * fovRadius, centerY + (float)Math.sin(angle) * fovRadius, 0).color(r, g, b, a).endVertex();
        }
        tesselator.end();
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
    }

    public static void clientTick(Player player, double delta, boolean ignoreRightClick) {
        if (!player.level().isClientSide) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;
        
        // 检测右键是否按住（如果配置需要）
        if (!ignoreRightClick && ModuleConfig.aimbotRequireRightClick) {
            if (mc.options == null || !mc.options.keyUse.isDown()) {
                hasTarget = false;
                clearTarget();
                return;
            }
        }

        // 检测相机移动：如果玩家有较大视角移动，则取消锁定
        float currentYaw = player.getYRot();
        float currentPitch = player.getXRot();
        float camDY = wrapDegrees(currentYaw - lastYaw);
        float camDP = wrapDegrees(currentPitch - lastPitch);
        float camMove = (float) Math.sqrt(camDY * camDY + camDP * camDP);
        if (camMove > ModuleConfig.cameraMoveThreshold && currentTarget != null) {
            clearTarget();
            lastYaw = currentYaw;
            lastPitch = currentPitch;
            return;
        }
        
        // 检查当前目标是否仍然有效
        boolean currentValid = false;
        if (currentTarget != null && currentTarget.isAlive()) {
            double dist = currentTarget.distanceTo(player);
            if (dist <= maxTargetRange) {
                // 隔墙自瞄开启时跳过视线检测
                if (wallAim) {
                    currentValid = true;
                } else if (checkLineOfSight) {
                    // 检测视线
                    currentValid = VisibilityUtils.canSee(player, currentTarget);
                } else {
                    currentValid = true;
                }
            }
        }
        
        // 只有当前目标无效时才选择新目标
        if (!currentValid) {
            List<Entity> targets = getTargetsInRange(player, maxTargetRange);
            Entity newTarget = selectBestTarget(player, targets);
            if (newTarget != null) {
                currentTarget = newTarget;
                smoothedAimPoint = null;
                lastTargetPos = null;
                lastSwitchTick = player.tickCount;
                lockCounter = 0;
            } else {
                currentTarget = null;
                smoothedAimPoint = null;
                lastTargetPos = null;
                lockCounter = 0;
            }
        }
        
        hasTarget = currentTarget != null;
        lastYaw = player.getYRot();
        lastPitch = player.getXRot();
        
        if (currentTarget != null) {
            lockCounter++;
            updateTargetSpeed(currentTarget);
            aimAtTarget(player, currentTarget, delta);
        }
    }
    
    private static void updateTargetSpeed(Entity target) {
        Vec3 currentPos = target.position();
        if (lastTargetPos != null) {
            targetSpeed = currentPos.distanceTo(lastTargetPos);
        }
        lastTargetPos = currentPos;
    }

    private static void aimAtTarget(Player player, Entity target, double delta) {
        Vec3 pos = target.position(), vel = target.getDeltaMovement();
        double h = aimPoint == 0 ? target.getEyeHeight() : (aimPoint == 1 ? target.getEyeHeight() * 0.7 : target.getBbHeight() * 0.5);
        
        // 根据目标移动速度调整预测
        float dynamicPrediction = (float) (predictionScale + targetSpeed * movingTargetPrediction);
        
        Vec3 raw = new Vec3(
            pos.x + vel.x * dynamicPrediction,
            pos.y + h + vel.y * dynamicPrediction * 0.5,
            pos.z + vel.z * dynamicPrediction
        );
        
        // 计算当前误差
        Vec3 eye = player.getEyePosition();
        double dx = raw.x - eye.x, dy = raw.y - eye.y, dz = raw.z - eye.z;
        double dxz = Math.sqrt(dx * dx + dz * dz);
        float targetYaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90);
        float targetPitch = (float)(-Math.toDegrees(Math.atan2(dy, dxz)));
        float currentYaw = player.getYRot(), currentPitch = player.getXRot();
        float errorYaw = wrapDegrees(targetYaw - currentYaw);
        float errorPitch = wrapDegrees(targetPitch - currentPitch);
        float errorMagnitude = (float) Math.sqrt(errorYaw * errorYaw + errorPitch * errorPitch);
        
        // 动态平滑
        float dynamicAimSmooth;
        if (errorMagnitude > 20f) {
            dynamicAimSmooth = 0.8f;
        } else if (errorMagnitude > 5f) {
            dynamicAimSmooth = 0.5f;
        } else {
            dynamicAimSmooth = 0.3f;
        }
        
        if (targetSpeed > 0.1) {
            dynamicAimSmooth = Math.min(0.95f, dynamicAimSmooth + (float) targetSpeed * 0.5f);
        }
        
        if (smoothedAimPoint == null) {
            smoothedAimPoint = raw;
        } else {
            smoothedAimPoint = new Vec3(
                smoothedAimPoint.x + (raw.x - smoothedAimPoint.x) * dynamicAimSmooth,
                smoothedAimPoint.y + (raw.y - smoothedAimPoint.y) * dynamicAimSmooth,
                smoothedAimPoint.z + (raw.z - smoothedAimPoint.z) * dynamicAimSmooth
            );
        }
        
        // 重新计算平滑后的目标角度
        dx = smoothedAimPoint.x - eye.x;
        dy = smoothedAimPoint.y - eye.y;
        dz = smoothedAimPoint.z - eye.z;
        dxz = Math.sqrt(dx * dx + dz * dz);
        float desiredYaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90);
        float desiredPitch = (float)(-Math.toDegrees(Math.atan2(dy, dxz)));
        
        float deltaYaw = wrapDegrees(desiredYaw - currentYaw);
        float deltaPitch = wrapDegrees(desiredPitch - currentPitch);
        
        // 动态速度计算
        float baseSpeed = smoothFactor * trackingSpeedMultiplier;
        
        float lockBonus = Math.min(1.0f, lockCounter * 0.02f);
        float effectiveStrength = lockStrength + (1.0f - lockStrength) * lockBonus;
        
        float speedMultiplier;
        if (errorMagnitude > 30f) {
            speedMultiplier = 3.0f;
        } else if (errorMagnitude > 15f) {
            speedMultiplier = 2.0f;
        } else if (errorMagnitude > 5f) {
            speedMultiplier = 1.2f;
        } else {
            speedMultiplier = 0.8f;
        }
        
        if (targetSpeed > 0.15) {
            speedMultiplier *= 1.5f;
        }
        
        float finalSpeed = baseSpeed * speedMultiplier * effectiveStrength;
        
        float maxChange = finalSpeed * (float) delta;
        if (maxChange <= 0f) maxChange = finalSpeed * 0.05f;
        
        float newYaw = currentYaw + clamp(deltaYaw, -maxChange, maxChange);
        float newPitch = currentPitch + clamp(deltaPitch, -maxChange, maxChange);
        
        // 强制锁定模式
        if (errorMagnitude < 3f && lockCounter > 10) {
            newYaw = desiredYaw;
            newPitch = desiredPitch;
        }
        
        player.setYRot(newYaw);
        player.setXRot(newPitch);
    }

    private static List<Entity> getTargetsInRange(Player player, double range) {
        List<Entity> list = new ArrayList<>();
        for (Entity e : player.level().getEntities(player, player.getBoundingBox().inflate(range)))
            if (e instanceof LivingEntity && e != player && PlayerUtils.isValidTarget(e)) list.add(e);
        return list;
    }

    private static Entity selectBestTarget(Player player, List<Entity> targets) {
        if (targets.isEmpty()) return null;
        Entity best = null;
        double bestScore = Double.MAX_VALUE;
        Vec3 look = player.getLookAngle(), eyes = player.getEyePosition();
        
        for (Entity t : targets) {
            Vec3 targetPos = t.position().add(0, t.getEyeHeight(), 0);
            double dist = targetPos.distanceTo(eyes);
            if (dist > maxTargetRange) continue;
            
            double angle = Math.acos(Math.max(-1, Math.min(1, look.dot(targetPos.subtract(eyes).normalize())))) * 180 / Math.PI;
            if (angle > fovRadius) continue;
            
            // 视线检测
            if (!wallAim && checkLineOfSight) {
                // 隔墙自瞄关闭时，没有视线的目标直接跳过
                if (!VisibilityUtils.canSee(player, t)) {
                    continue;
                }
            }
            
            // 评分：角度优先，距离次之
            double score = angle * 2.0;
            score += dist * 0.05;
            
            if (score < bestScore) { 
                bestScore = score; 
                best = t; 
            }
        }
        return best;
    }

    private static float wrapDegrees(float v) { v %= 360; if (v >= 180) v -= 360; else if (v < -180) v += 360; return v; }
    private static float clamp(float v, float min, float max) { return v < min ? min : (v > max ? max : v); }
}
