package cn.qianzi.client;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraft.client.Minecraft;
import cn.qianzi.ProGrassMod;
import cn.qianzi.modules.ESPModule;
import cn.qianzi.modules.AutoFireModule;
import cn.qianzi.modules.AntiAimModule;
import net.minecraft.network.chat.Component;
import cn.qianzi.modules.AimbotModule;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEvents {
    
    private static boolean isRightMouseDown(Minecraft mc) {
        if (mc == null) return false;
        return mc.options != null && mc.options.keyUse.isDown();
    }
    
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) return;

        // Aimbot
        if (ClientKeyBindings.TOGGLE_AIM != null && ClientKeyBindings.TOGGLE_AIM.consumeClick()) {
            AimbotModule.enabled = !AimbotModule.enabled;
            ProGrassMod.LOGGER.info("Aimbot toggled: {}", AimbotModule.enabled);
            mc.player.displayClientMessage(Component.literal("§a[ProGrass] §fAimbot " + (AimbotModule.enabled ? "§a启用" : "§c禁用")), false);
        }

        // ESP
        if (ClientKeyBindings.TOGGLE_ESP != null && ClientKeyBindings.TOGGLE_ESP.consumeClick()) {
            ESPModule.enabled = !ESPModule.enabled;
            ProGrassMod.LOGGER.info("ESP toggled: {}", ESPModule.enabled);
            mc.player.displayClientMessage(Component.literal("§a[ProGrass] §fESP " + (ESPModule.enabled ? "§a启用" : "§c禁用")), false);
        }

        // AutoFire
        if (ClientKeyBindings.TOGGLE_AUTOFIRE != null && ClientKeyBindings.TOGGLE_AUTOFIRE.consumeClick()) {
            AutoFireModule.enabled = !AutoFireModule.enabled;
            ProGrassMod.LOGGER.info("AutoFire toggled: {}", AutoFireModule.enabled);
            mc.player.displayClientMessage(Component.literal("§a[ProGrass] §fAutoFire " + (AutoFireModule.enabled ? "§a启用" : "§c禁用")), false);
        }

        // AutoFire 模式切换
        if (ClientKeyBindings.AUTOFIRE_MODE != null && ClientKeyBindings.AUTOFIRE_MODE.consumeClick()) {
            AutoFireModule.fireMode = (AutoFireModule.fireMode + 1) % AutoFireModule.MODE_NAMES.length;
            ProGrassMod.LOGGER.info("AutoFire mode: {}", AutoFireModule.MODE_NAMES[AutoFireModule.fireMode]);
            mc.player.displayClientMessage(Component.literal("§a[ProGrass] §fAutoFire 模式: §e" + AutoFireModule.MODE_NAMES[AutoFireModule.fireMode]), false);
        }

        // AntiAim
        if (ClientKeyBindings.TOGGLE_ANTIAIM != null && ClientKeyBindings.TOGGLE_ANTIAIM.consumeClick()) {
            boolean wasEnabled = AntiAimModule.enabled;
            AntiAimModule.enabled = !AntiAimModule.enabled;
            
            if (wasEnabled && !AntiAimModule.enabled) {
                AntiAimModule.onDisable(mc.player);
                // 清除无敌标记
                mc.player.getPersistentData().putBoolean("prograss_antiaim", false);
            }
            
            String status = AntiAimModule.enabled ? "§a启用" : "§c禁用";
            if (AntiAimModule.enabled && AntiAimModule.invincible) {
                status += " §c(无敌)";
            }
            ProGrassMod.LOGGER.info("AntiAim toggled: {}", AntiAimModule.enabled);
            mc.player.displayClientMessage(Component.literal("§a[ProGrass] §fAntiAim " + status), false);
        }

        // AntiAim 模式切换
        if (ClientKeyBindings.ANTIAIM_MODE != null && ClientKeyBindings.ANTIAIM_MODE.consumeClick()) {
            AntiAimModule.mode = (AntiAimModule.mode + 1) % AntiAimModule.MODE_NAMES.length;
            if (AntiAimModule.mode == 0) AntiAimModule.mode = 1; // 跳过"关闭"选项
            ProGrassMod.LOGGER.info("AntiAim mode: {}", AntiAimModule.MODE_NAMES[AntiAimModule.mode]);
            mc.player.displayClientMessage(Component.literal("§a[ProGrass] §fAntiAim 模式: §e" + AntiAimModule.MODE_NAMES[AntiAimModule.mode]), false);
        }

        // 配置界面
        if (ClientKeyBindings.OPEN_CONFIG != null && ClientKeyBindings.OPEN_CONFIG.consumeClick()) {
            mc.setScreen(new VanillaConfigScreen(mc.screen));
        }

        // 模块更新
        boolean rightMouseDown = isRightMouseDown(mc);
        
        // Aimbot 更新
        boolean allowAutoFireFollow = AutoFireModule.enabled && AutoFireModule.fireMode == 0;
        if (AimbotModule.enabled && (rightMouseDown || allowAutoFireFollow)) {
            boolean ignoreRightClick = !rightMouseDown && allowAutoFireFollow;
            AimbotModule.clientTick(mc.player, mc.getDeltaFrameTime(), ignoreRightClick);
        } else {
            AimbotModule.hasTarget = false;
            AimbotModule.clearTarget();
        }

        // AntiAim 更新
        if (AntiAimModule.enabled) {
            AntiAimModule.updateFakeAngles(mc.player);
        }
    }
    
    @SubscribeEvent
    public static void onMouseInput(InputEvent.MouseButton event) {
        if (event.getAction() == GLFW.GLFW_PRESS && event.getButton() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            if (AntiAimModule.isActive()) {
                AntiAimModule.onAttack();
            }
        }
    }
}
