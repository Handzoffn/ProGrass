package cn.qianzi.util;

import net.minecraft.world.phys.Vec3;

public class RotationUtils {
    public static float[] getLookRotation(Vec3 from, Vec3 to) {
        Vec3 diff = to.subtract(from);
        double dx = diff.x;
        double dy = diff.y;
        double dz = diff.z;
        double dist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0F);
        float pitch = (float) (-(Math.toDegrees(Math.atan2(dy, dist))));
        return new float[]{yaw, pitch};
    }
}
