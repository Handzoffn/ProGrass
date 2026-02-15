package cn.qianzi.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientKeyBindings {
    public static KeyMapping TOGGLE_AIM;
    public static KeyMapping TOGGLE_ESP;
    public static KeyMapping TOGGLE_AUTOFIRE;
    public static KeyMapping AUTOFIRE_MODE;
    public static KeyMapping TOGGLE_ANTIAIM;
    public static KeyMapping ANTIAIM_MODE;
    public static KeyMapping OPEN_CONFIG;

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        // Aimbot: C 键
        TOGGLE_AIM = new KeyMapping("key.prograss.toggle_aim", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, "key.categories.prograss");
        // ESP: V 键
        TOGGLE_ESP = new KeyMapping("key.prograss.toggle_esp", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.prograss");
        // AutoFire: B 键
        TOGGLE_AUTOFIRE = new KeyMapping("key.prograss.toggle_autofire", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, "key.categories.prograss");
        // AutoFire 模式切换: N 键
        AUTOFIRE_MODE = new KeyMapping("key.prograss.autofire_mode", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "key.categories.prograss");
        // AntiAim: Y 键
        TOGGLE_ANTIAIM = new KeyMapping("key.prograss.toggle_antiaim", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_Y, "key.categories.prograss");
        // AntiAim 模式切换: H 键
        ANTIAIM_MODE = new KeyMapping("key.prograss.antiaim_mode", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, "key.categories.prograss");
        // 配置界面: K 键
        OPEN_CONFIG = new KeyMapping("key.prograss.open_config", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.prograss");
        
        event.register(TOGGLE_AIM);
        event.register(TOGGLE_ESP);
        event.register(TOGGLE_AUTOFIRE);
        event.register(AUTOFIRE_MODE);
        event.register(TOGGLE_ANTIAIM);
        event.register(ANTIAIM_MODE);
        event.register(OPEN_CONFIG);
    }
}
