package cn.qianzi.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import java.util.function.Supplier;

/**
 * AntiAim 视角同步包
 * 客户端 → 服务器：发送假视角
 * 
 * 只有当服务器也安装了此模组时才有效
 */
public class AntiAimPacket {
    
    public final float yaw;
    public final float pitch;
    
    public AntiAimPacket(float yaw, float pitch) {
        this.yaw = yaw;
        this.pitch = pitch;
    }
    
    public static void encode(AntiAimPacket msg, FriendlyByteBuf buf) {
        buf.writeFloat(msg.yaw);
        buf.writeFloat(msg.pitch);
    }
    
    public static AntiAimPacket decode(FriendlyByteBuf buf) {
        return new AntiAimPacket(buf.readFloat(), buf.readFloat());
    }
    
    public static void handle(AntiAimPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // 服务器端处理：修改玩家的服务器视角
            var player = ctx.get().getSender();
            if (player != null) {
                player.setYRot(msg.yaw);
                player.setXRot(msg.pitch);
                player.yHeadRot = msg.yaw;
                player.yBodyRot = msg.yaw;
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
