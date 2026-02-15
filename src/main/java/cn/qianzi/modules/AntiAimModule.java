package cn.qianzi.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import java.util.Random;

/**
反自瞄，转圈圈，做个样子
 */
public class AntiAimModule {
    
    public static boolean enabled = false;
    
    // 模式
    public static int mode = 1;
    
    // 参数
    public static float yawOffset = 180f;
    public static float fakePitch = 90f;
    public static float spinSpeed = 25f;
    public static float jitterAmount = 180f;
    public static boolean invincible = true;
    
    // 假视角
    public static float fakeYaw = 0f;
    public static float fakePitchValue = 0f;
    
    // 状态
    private static float currentSpinYaw = 0f;
    private static final Random random = new Random();
    private static long lastAttackTime = 0;
    private static int tickCounter = 0;
    private static float lastRandomYaw = 0f;
    private static float lastRandomPitch = 0f;
    
    public static final String[] MODE_NAMES = {
        "关闭", 
        "后视镜", 
        "疯狂旋转",
        "癫痫抖动",
        "鬼畜乱转",
        "低头装死", 
        "仰天长啸", 
        "正弦波浪",
        "螺旋升天",
        "鬼影闪现",
        "头部爆炸",
        "CS低头旋转"
    };

    public static void updateFakeAngles(LocalPlayer clientPlayer) {
        if (clientPlayer == null || !enabled) return;
        
        tickCounter++;
        
        // 更新旋转角度
        currentSpinYaw += spinSpeed;
        if (currentSpinYaw >= 360) currentSpinYaw -= 360;
        
        // 计算假视角
        float realYaw = clientPlayer.getYRot();
        float realPitch = clientPlayer.getXRot();
        fakeYaw = calculateFakeYaw(realYaw);
        fakePitchValue = calculateFakePitch(realPitch);
        
        Minecraft mc = Minecraft.getInstance();
        
        // 添加无敌效果和标记
        applyInvincibility(clientPlayer, mc);
        
        if (mc.isSingleplayer()) {
            applyToServerPlayer(clientPlayer, mc);
        } else {
            sendToServer();
        }
    }
    
    /**
     * 给玩家添加无敌效果和标记
     */
    private static void applyInvincibility(LocalPlayer player, Minecraft mc) {
        if (!invincible) {
            if (mc.isSingleplayer()) {
                MinecraftServer server = mc.getSingleplayerServer();
                if (server != null) {
                    String playerName = player.getGameProfile().getName();
                    ServerPlayer serverPlayer = server.getPlayerList().getPlayerByName(playerName);
                    if (serverPlayer != null) {
                        serverPlayer.getPersistentData().putBoolean("ProGrassAntiAim", false);
                    }
                }
            }
            return;
        }
        // 客户端效果
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 4, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, false, false));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 2, false, false));
        
        // LAN 模式：设置服务器端标记和效果
        if (mc.isSingleplayer()) {
            MinecraftServer server = mc.getSingleplayerServer();
            if (server != null) {
                String playerName = player.getGameProfile().getName();
                ServerPlayer serverPlayer = server.getPlayerList().getPlayerByName(playerName);
                if (serverPlayer != null) {
                    // 设置无敌标记（ServerEventHandler 会检查这个标记）
                    serverPlayer.getPersistentData().putBoolean("ProGrassAntiAim", true);
                    
                    // 服务器端效果
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 4, false, false));
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 40, 0, false, false));
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 2, false, false));
                }
            }
        }
    }
    
    private static void applyToServerPlayer(LocalPlayer clientPlayer, Minecraft mc) {
        if (System.currentTimeMillis() - lastAttackTime < 300) return;
        if (clientPlayer.isUsingItem()) return;
        
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) return;
        
        String playerName = clientPlayer.getGameProfile().getName();
        ServerPlayer serverPlayer = server.getPlayerList().getPlayerByName(playerName);
        
        if (serverPlayer != null) {
            // 设置假视角
            serverPlayer.setYRot(fakeYaw);
            serverPlayer.setXRot(fakePitchValue);
            serverPlayer.yHeadRot = fakeYaw;
            serverPlayer.yBodyRot = fakeYaw;
            
            // 保持无敌标记
            serverPlayer.getPersistentData().putBoolean("ProGrassAntiAim", invincible);
        }
    }
    
    private static void sendToServer() {
        if (System.currentTimeMillis() - lastAttackTime < 300) return;
    }
    
    public static void onAttack() {
        lastAttackTime = System.currentTimeMillis();
    }
    
    /**
     * 关闭时清除无敌标记
     */
    public static void onDisable(LocalPlayer player) {
        if (player == null) return;
        
        Minecraft mc = Minecraft.getInstance();
        if (mc.isSingleplayer()) {
            MinecraftServer server = mc.getSingleplayerServer();
            if (server != null) {
                String playerName = player.getGameProfile().getName();
                ServerPlayer serverPlayer = server.getPlayerList().getPlayerByName(playerName);
                if (serverPlayer != null) {
                    // 清除无敌标记
                    serverPlayer.getPersistentData().putBoolean("ProGrassAntiAim", false);
                }
            }
        }
    }
    
    public static float calculateFakeYaw(float realYaw) {
        if (!enabled || mode == 0) return realYaw;
        
        switch (mode) {
            case 1: return wrapDegrees(realYaw + yawOffset);
            case 2: return wrapDegrees(realYaw + currentSpinYaw * 3);
            case 3: return wrapDegrees(realYaw + (random.nextFloat() - 0.5f) * 360f);
            case 4:
                if (tickCounter % 3 == 0) {
                    lastRandomYaw = random.nextFloat() * 720f - 360f;
                }
                return wrapDegrees(lastRandomYaw);
            case 5:
            case 6: return realYaw;
            case 7: return wrapDegrees(realYaw + (float) Math.sin(System.currentTimeMillis() * 0.01) * 180f);
            case 8: return wrapDegrees(realYaw + currentSpinYaw * 2);
            case 9:
                if (tickCounter % 2 == 0) {
                    lastRandomYaw = random.nextFloat() * 360f - 180f;
                }
                return lastRandomYaw;
            case 10:
                float jitter = (float) Math.sin(System.currentTimeMillis() * 0.05) * 180f;
                return wrapDegrees(realYaw + currentSpinYaw * 4 + jitter);
            case 11: return wrapDegrees(realYaw + currentSpinYaw * 3);
            default: return realYaw;
        }
    }
    
    public static float calculateFakePitch(float realPitch) {
        if (!enabled || mode == 0) return realPitch;
        
        switch (mode) {
            case 5: return 90f;
            case 6: return -90f;
            case 3: return clampPitch((random.nextFloat() - 0.5f) * 180f);
            case 4:
                if (tickCounter % 3 == 0) {
                    lastRandomPitch = random.nextFloat() * 180f - 90f;
                }
                return lastRandomPitch;
            case 7: return clampPitch((float) Math.cos(System.currentTimeMillis() * 0.01) * 90f);
            case 8: return clampPitch((float) Math.sin(System.currentTimeMillis() * 0.02) * 90f);
            case 9:
                if (tickCounter % 2 == 0) {
                    lastRandomPitch = random.nextFloat() * 180f - 90f;
                }
                return lastRandomPitch;
            case 10: return clampPitch((float) Math.cos(System.currentTimeMillis() * 0.03) * 90f + (random.nextFloat() - 0.5f) * 45f);
            case 11: return 90f;
            default: return realPitch;
        }
    }
    
    public static boolean isActive() {
        return enabled && mode > 0;
    }
    
    private static float clampPitch(float pitch) {
        return Math.max(-90, Math.min(90, pitch));
    }
    
    private static float wrapDegrees(float value) {
        value = value % 360;
        if (value >= 180) value -= 360;
        if (value < -180) value += 360;
        return value;
    }
}
