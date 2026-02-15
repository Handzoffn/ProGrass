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
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraft.client.gui.Font;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import cn.qianzi.ProGrassMod;
import cn.qianzi.util.VisibilityUtils;

@Mod.EventBusSubscriber(modid = ProGrassMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ESPModule {
    public static boolean enabled = false;
    public static double maxDistance = 64.0D;
    private static final int MAX_ITEM_ID_LENGTH = 24;

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<?, ?> event) {
        if (!enabled) return;
        Entity entity = event.getEntity();
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null) return;
        if (entity == mc.player || !(entity instanceof LivingEntity)) return;
        if (entity.distanceToSqr(mc.player) > maxDistance * maxDistance) return;
        
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder buffer = tesselator.getBuilder();
        Matrix4f mat = event.getPoseStack().last().pose();
        float hw = entity.getBbWidth() / 2f, h = entity.getBbHeight();
        
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.lineWidth(2f);
        buffer.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION_COLOR);
        
        boolean isVisible = VisibilityUtils.canSee(mc.player, entity);
        
        float r, g, b, a = 1f;
        if (isVisible) {
            r = 0f; g = 1f; b = 0f;
        } else {
            r = 1f; g = 0f; b = 0f;
        }
        
        line(buffer, mat, -hw, 0, -hw, hw, 0, -hw, r, g, b, a);
        line(buffer, mat, hw, 0, -hw, hw, 0, hw, r, g, b, a);
        line(buffer, mat, hw, 0, hw, -hw, 0, hw, r, g, b, a);
        line(buffer, mat, -hw, 0, hw, -hw, 0, -hw, r, g, b, a);
        line(buffer, mat, -hw, h, -hw, hw, h, -hw, r, g, b, a);
        line(buffer, mat, hw, h, -hw, hw, h, hw, r, g, b, a);
        line(buffer, mat, hw, h, hw, -hw, h, hw, r, g, b, a);
        line(buffer, mat, -hw, h, hw, -hw, h, -hw, r, g, b, a);
        line(buffer, mat, -hw, 0, -hw, -hw, h, -hw, r, g, b, a);
        line(buffer, mat, hw, 0, -hw, hw, h, -hw, r, g, b, a);
        line(buffer, mat, hw, 0, hw, hw, h, hw, r, g, b, a);
        line(buffer, mat, -hw, 0, hw, -hw, h, hw, r, g, b, a);
        tesselator.end();
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        
        if (entity instanceof Player player) {
            renderPlayerInfo(event, player);
        }
    }

    private static void line(BufferBuilder buffer, Matrix4f mat, float x1, float y1, float z1, float x2, float y2, float z2, float r, float g, float b, float a) {
        buffer.vertex(mat, x1, y1, z1).color(r, g, b, a).endVertex();
        buffer.vertex(mat, x2, y2, z2).color(r, g, b, a).endVertex();
    }
    
    private static void renderPlayerInfo(RenderLivingEvent.Post<?, ?> event, Player player) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;
        
        Font font = mc.font;
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
        
        float health = player.getHealth();
        float maxHealth = player.getMaxHealth();
        int displayHealth = Math.max(0, Math.round(health));
        int displayMax = Math.max(1, Math.round(maxHealth));
        String healthText = displayHealth + "/" + displayMax;
        
        ItemStack mainHand = player.getMainHandItem();
        String itemId = "";
        if (!mainHand.isEmpty()) {
            String rawId = BuiltInRegistries.ITEM.getKey(mainHand.getItem()).toString();
            itemId = truncate(rawId, MAX_ITEM_ID_LENGTH);
        }
        
        PoseStack poseStack = event.getPoseStack();
        
        poseStack.pushPose();
        poseStack.translate(0, player.getBbHeight() + 0.8f, 0);
        poseStack.mulPose(dispatcher.cameraOrientation());
        poseStack.scale(-0.025f, -0.025f, 0.025f);
        
        Matrix4f matrix4f = poseStack.last().pose();
        int packedLight = LightTexture.FULL_BRIGHT;
        
        RenderSystem.disableDepthTest();
        
        int healthColor = getHealthColor(displayHealth, displayMax);
        
        // 统一使用 drawInBatch，确保一致的渲染方式
        font.drawInBatch(healthText, -font.width(healthText) / 2f, 0, healthColor, 
            false, matrix4f, bufferSource, Font.DisplayMode.NORMAL, 0, packedLight);
        
        if (!itemId.isEmpty()) {
            font.drawInBatch(itemId, -font.width(itemId) / 2f, 10, 0xD0D0D0, 
                false, matrix4f, bufferSource, Font.DisplayMode.NORMAL, 0, packedLight);
        }
        
        // 关键：必须调用 endBatch() 才能渲染出来
        bufferSource.endBatch();
        
        poseStack.popPose();
        RenderSystem.enableDepthTest();
    }

    private static int getHealthColor(int health, int maxHealth) {
        if (maxHealth <= 0) return 0xFFFFFF;
        float ratio = Math.max(0f, Math.min(1f, (float) health / (float) maxHealth));
        if (ratio > 0.66f) return 0x55FF55;
        if (ratio > 0.33f) return 0xFFFF55;
        return 0xFF5555;
    }
    
    private static String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) return text == null ? "" : text;
        if (maxLength <= 3) return text.substring(0, Math.max(0, maxLength));
        return text.substring(0, maxLength - 3) + "...";
    }
}