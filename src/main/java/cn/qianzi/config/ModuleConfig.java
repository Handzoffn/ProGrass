package cn.qianzi.config;

import net.minecraft.network.chat.Component;
import java.awt.Color;

public class ModuleConfig {
    // ========== ESP 配置 ==========
    public static boolean espEnabled = false;
    public static double espRange = 100.0D;
    public static float[] espColor = new float[] {0f, 1f, 0f, 1f};
    public static boolean espShowNonPlayer = true;
    public static boolean espShowVisibility = true;

    // ========== Aimbot 配置 ==========
    public static boolean aimbotEnabled = false;
    public static double aimbotRange = 100.0D;
    public static float aimbotFovRadius = 50f;
    public static float aimbotSmoothFactor = 15f;
    public static float aimbotPredictionScale = 0.3f;
    public static float aimbotPointSmooth = 0.5f;
    public static boolean aimbotShowFovCircle = true;
    public static int aimbotAimPoint = 0;
    public static boolean aimbotCheckLineOfSight = true;
    public static boolean aimbotWallAim = false;
    public static float aimbotTrackingSpeed = 2.0f;
    public static float aimbotMovingPrediction = 0.5f;
    public static float aimbotLockStrength = 0.8f;
    public static boolean aimbotRequireRightClick = true;
    public static float cameraMoveThreshold = 15f;

    // ========== AutoFire 配置 ==========
    public static boolean autoFireEnabled = false;
    public static int autoFireMode = 0;
    public static double autoFireRange = 100.0D;
    public static float autoFireFov = 5.0f;
    public static int autoFireInterval = 100;
    public static boolean autoFireCheckLOS = true;
    public static boolean autoFireWallFire = false;
    public static int autoFireBurstCount = 1;
    public static int autoFireBurstDelay = 50;

    // ========== AntiAim 配置 ==========
    public static boolean antiAimEnabled = false;
    public static int antiAimMode = 1;
    public static float antiAimYawOffset = 180f;
    public static float antiAimPitch = 90f;
    public static float antiAimSpinSpeed = 25f;
    public static float antiAimJitter = 180f;
    public static boolean antiAimInvincible = true;

    // ========== 选项名称 ==========
    public static final String[] AIM_POINT_NAMES = {"头部", "胸部", "身体中心"};
    public static final String[] AUTOFIRE_MODE_NAMES = {"跟随自瞄", "独立触发"};
    public static final String[] ANTIAIM_MODE_NAMES = {"关闭", "静态", "旋转", "抖动", "CS低头旋转"};

    public static void setEspColor(int r, int g, int b, int a) {
        espColor[0] = r / 255f;
        espColor[1] = g / 255f;
        espColor[2] = b / 255f;
        espColor[3] = a / 255f;
    }

    public static int getEspColorARGB() {
        int r = (int)(espColor[0] * 255);
        int g = (int)(espColor[1] * 255);
        int b = (int)(espColor[2] * 255);
        int a = (int)(espColor[3] * 255);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void syncToModules() {
        // Aimbot
        cn.qianzi.modules.AimbotModule.enabled = aimbotEnabled;
        cn.qianzi.modules.AimbotModule.maxTargetRange = aimbotRange;
        cn.qianzi.modules.AimbotModule.fovRadius = aimbotFovRadius;
        cn.qianzi.modules.AimbotModule.smoothFactor = aimbotSmoothFactor;
        cn.qianzi.modules.AimbotModule.predictionScale = aimbotPredictionScale;
        cn.qianzi.modules.AimbotModule.aimPointSmooth = aimbotPointSmooth;
        cn.qianzi.modules.AimbotModule.showFovCircle = aimbotShowFovCircle;
        cn.qianzi.modules.AimbotModule.aimPoint = aimbotAimPoint;
        cn.qianzi.modules.AimbotModule.checkLineOfSight = aimbotCheckLineOfSight;
        cn.qianzi.modules.AimbotModule.wallAim = aimbotWallAim;
        cn.qianzi.modules.AimbotModule.trackingSpeedMultiplier = aimbotTrackingSpeed;
        cn.qianzi.modules.AimbotModule.movingTargetPrediction = aimbotMovingPrediction;
        cn.qianzi.modules.AimbotModule.lockStrength = aimbotLockStrength;
        // ESP
        cn.qianzi.modules.ESPModule.enabled = espEnabled;
        // AutoFire
        cn.qianzi.modules.AutoFireModule.enabled = autoFireEnabled;
        cn.qianzi.modules.AutoFireModule.fireMode = autoFireMode;
        cn.qianzi.modules.AutoFireModule.triggerRange = autoFireRange;
        cn.qianzi.modules.AutoFireModule.triggerFov = autoFireFov;
        cn.qianzi.modules.AutoFireModule.fireInterval = autoFireInterval;
        cn.qianzi.modules.AutoFireModule.requireLineOfSight = autoFireCheckLOS;
        cn.qianzi.modules.AutoFireModule.wallFire = autoFireWallFire;
        cn.qianzi.modules.AutoFireModule.burstCount = autoFireBurstCount;
        cn.qianzi.modules.AutoFireModule.burstDelay = autoFireBurstDelay;
        // AntiAim
        cn.qianzi.modules.AntiAimModule.enabled = antiAimEnabled;
        cn.qianzi.modules.AntiAimModule.mode = antiAimMode;
        cn.qianzi.modules.AntiAimModule.yawOffset = antiAimYawOffset;
        cn.qianzi.modules.AntiAimModule.fakePitch = antiAimPitch;
        cn.qianzi.modules.AntiAimModule.spinSpeed = antiAimSpinSpeed;
        cn.qianzi.modules.AntiAimModule.jitterAmount = antiAimJitter;
        cn.qianzi.modules.AntiAimModule.invincible = antiAimInvincible;
    }

    public static void syncFromModules() {
        // Aimbot
        aimbotEnabled = cn.qianzi.modules.AimbotModule.enabled;
        aimbotRange = cn.qianzi.modules.AimbotModule.maxTargetRange;
        aimbotFovRadius = cn.qianzi.modules.AimbotModule.fovRadius;
        aimbotSmoothFactor = cn.qianzi.modules.AimbotModule.smoothFactor;
        aimbotPredictionScale = cn.qianzi.modules.AimbotModule.predictionScale;
        aimbotPointSmooth = cn.qianzi.modules.AimbotModule.aimPointSmooth;
        aimbotShowFovCircle = cn.qianzi.modules.AimbotModule.showFovCircle;
        aimbotAimPoint = cn.qianzi.modules.AimbotModule.aimPoint;
        aimbotCheckLineOfSight = cn.qianzi.modules.AimbotModule.checkLineOfSight;
        aimbotWallAim = cn.qianzi.modules.AimbotModule.wallAim;
        aimbotTrackingSpeed = cn.qianzi.modules.AimbotModule.trackingSpeedMultiplier;
        aimbotMovingPrediction = cn.qianzi.modules.AimbotModule.movingTargetPrediction;
        aimbotLockStrength = cn.qianzi.modules.AimbotModule.lockStrength;
        // ESP
        espEnabled = cn.qianzi.modules.ESPModule.enabled;
        // AutoFire
        autoFireEnabled = cn.qianzi.modules.AutoFireModule.enabled;
        autoFireMode = cn.qianzi.modules.AutoFireModule.fireMode;
        autoFireRange = cn.qianzi.modules.AutoFireModule.triggerRange;
        autoFireFov = cn.qianzi.modules.AutoFireModule.triggerFov;
        autoFireInterval = cn.qianzi.modules.AutoFireModule.fireInterval;
        autoFireCheckLOS = cn.qianzi.modules.AutoFireModule.requireLineOfSight;
        autoFireWallFire = cn.qianzi.modules.AutoFireModule.wallFire;
        autoFireBurstCount = cn.qianzi.modules.AutoFireModule.burstCount;
        autoFireBurstDelay = cn.qianzi.modules.AutoFireModule.burstDelay;
        // AntiAim
        antiAimEnabled = cn.qianzi.modules.AntiAimModule.enabled;
        antiAimMode = cn.qianzi.modules.AntiAimModule.mode;
        antiAimYawOffset = cn.qianzi.modules.AntiAimModule.yawOffset;
        antiAimPitch = cn.qianzi.modules.AntiAimModule.fakePitch;
        antiAimSpinSpeed = cn.qianzi.modules.AntiAimModule.spinSpeed;
        antiAimJitter = cn.qianzi.modules.AntiAimModule.jitterAmount;
        antiAimInvincible = cn.qianzi.modules.AntiAimModule.invincible;
    }
}
