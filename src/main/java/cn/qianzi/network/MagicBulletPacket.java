package cn.qianzi.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import java.util.function.Supplier;

/**
 * 魔法子弹网络包
 * 客户端 → 服务器：发送目标ID和伤害值
 */
public class MagicBulletPacket {
    
    public final int targetEntityId;
    public final float damage;
    
    public MagicBulletPacket(int targetEntityId, float damage) {
        this.targetEntityId = targetEntityId;
        this.damage = damage;
    }
    
    public static void encode(MagicBulletPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.targetEntityId);
        buf.writeFloat(msg.damage);
    }
    
    public static MagicBulletPacket decode(FriendlyByteBuf buf) {
        return new MagicBulletPacket(buf.readInt(), buf.readFloat());
    }
    
    public static void handle(MagicBulletPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;
            
            // 获取目标实体
            Entity target = player.level().getEntity(msg.targetEntityId);
            if (target instanceof LivingEntity livingTarget) {
                // 造成伤害
                DamageSource source = player.damageSources().playerAttack(player);
                livingTarget.hurt(source, msg.damage);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
