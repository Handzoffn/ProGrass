package cn.qianzi.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import java.util.HashSet;
import java.util.Set;

public class VisibilityUtils {
    
    // 可穿透的方块（不视为障碍）
    private static final Set<Block> PASSABLE_BLOCKS = new HashSet<>();
    
    static {
        // 空气和植物
        PASSABLE_BLOCKS.add(Blocks.AIR);
        PASSABLE_BLOCKS.add(Blocks.GRASS);
        PASSABLE_BLOCKS.add(Blocks.TALL_GRASS);
        PASSABLE_BLOCKS.add(Blocks.FERN);
        PASSABLE_BLOCKS.add(Blocks.LARGE_FERN);
        PASSABLE_BLOCKS.add(Blocks.DEAD_BUSH);
        PASSABLE_BLOCKS.add(Blocks.VINE);
        PASSABLE_BLOCKS.add(Blocks.LILY_PAD);
        PASSABLE_BLOCKS.add(Blocks.SNOW);
        
        // 玻璃类
        PASSABLE_BLOCKS.add(Blocks.GLASS);
        PASSABLE_BLOCKS.add(Blocks.GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.WHITE_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.ORANGE_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.MAGENTA_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.LIGHT_BLUE_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.YELLOW_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.LIME_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.PINK_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.GRAY_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.LIGHT_GRAY_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.CYAN_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.PURPLE_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.BLUE_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.BROWN_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.GREEN_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.RED_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.BLACK_STAINED_GLASS);
        PASSABLE_BLOCKS.add(Blocks.WHITE_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.ORANGE_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.MAGENTA_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.YELLOW_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.LIME_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.PINK_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.GRAY_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.CYAN_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.PURPLE_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.BLUE_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.BROWN_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.GREEN_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.RED_STAINED_GLASS_PANE);
        PASSABLE_BLOCKS.add(Blocks.BLACK_STAINED_GLASS_PANE);
        
        // 其他透明方块
        PASSABLE_BLOCKS.add(Blocks.SUGAR_CANE);
        PASSABLE_BLOCKS.add(Blocks.COBWEB);
        PASSABLE_BLOCKS.add(Blocks.WATER);
        PASSABLE_BLOCKS.add(Blocks.SEAGRASS);
        PASSABLE_BLOCKS.add(Blocks.TALL_SEAGRASS);
        PASSABLE_BLOCKS.add(Blocks.KELP);
        PASSABLE_BLOCKS.add(Blocks.KELP_PLANT);
        
        // 所有树叶
        PASSABLE_BLOCKS.add(Blocks.OAK_LEAVES);
        PASSABLE_BLOCKS.add(Blocks.SPRUCE_LEAVES);
        PASSABLE_BLOCKS.add(Blocks.BIRCH_LEAVES);
        PASSABLE_BLOCKS.add(Blocks.JUNGLE_LEAVES);
        PASSABLE_BLOCKS.add(Blocks.ACACIA_LEAVES);
        PASSABLE_BLOCKS.add(Blocks.DARK_OAK_LEAVES);
        PASSABLE_BLOCKS.add(Blocks.AZALEA_LEAVES);
        PASSABLE_BLOCKS.add(Blocks.FLOWERING_AZALEA_LEAVES);
        PASSABLE_BLOCKS.add(Blocks.MANGROVE_LEAVES);
        PASSABLE_BLOCKS.add(Blocks.CHERRY_LEAVES);
    }
    
    /**
     * 检测玩家是否能看见目标实体（忽略透明方块）
     * @param player 观察者
     * @param target 目标实体
     * @return 是否可见
     */
    public static boolean canSee(Player player, Entity target) {
        return canSee(player, target, 0);
    }
    
    /**
     * 检测玩家是否能看见目标实体的指定高度
     * @param player 观察者
     * @param target 目标实体
     * @param heightOffset 高度偏移（0=脚部, eyeHeight=眼睛, bbHeight=头顶）
     * @return 是否可见
     */
    public static boolean canSee(Player player, Entity target, double heightOffset) {
        Vec3 eyePos = player.getEyePosition();
        Vec3 targetPos = target.position().add(0, heightOffset == 0 ? target.getEyeHeight() : heightOffset, 0);
        return hasLineOfSight(player, eyePos, targetPos);
    }
    
    /**
     * 检测两点之间是否有视线（忽略透明方块）
     * @param player 观察者（用于获取世界）
     * @param from 起点
     * @param to 终点
     * @return 是否有视线
     */
    public static boolean hasLineOfSight(Player player, Vec3 from, Vec3 to) {
        ClipContext context = new ClipContext(
            from,
            to,
            ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE,
            player
        );
        
        BlockHitResult result = player.level().clip(context);
        
        // 没有击中任何方块
        if (result.getType() == HitResult.Type.MISS) {
            return true;
        }
        
        // 击中方块，检查是否可穿透
        if (result.getType() == HitResult.Type.BLOCK) {
            Block hitBlock = player.level().getBlockState(result.getBlockPos()).getBlock();
            
            // 树叶特殊处理
            if (hitBlock instanceof LeavesBlock) {
                return true;
            }
            
            // 在可穿透列表中
            if (PASSABLE_BLOCKS.contains(hitBlock)) {
                return true;
            }
            
            // 检查碰撞箱是否为空
            try {
                var state = player.level().getBlockState(result.getBlockPos());
                if (state.getCollisionShape(player.level(), result.getBlockPos()).isEmpty()) {
                    return true;
                }
            } catch (Exception ignored) {
            }
        }
        
        return false;
    }
    
    /**
     * 检测方块是否可穿透
     * @param block 方块
     * @return 是否可穿透
     */
    public static boolean isPassable(Block block) {
        return block instanceof LeavesBlock || PASSABLE_BLOCKS.contains(block);
    }
}
