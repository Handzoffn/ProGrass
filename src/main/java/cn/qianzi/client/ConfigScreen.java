package cn.qianzi.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public class ConfigScreen {
    
    public static Screen create(Minecraft minecraft, Screen parentScreen) {
        return new VanillaConfigScreen(parentScreen);
    }
}