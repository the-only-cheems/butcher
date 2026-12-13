
package name.cheems.butcher.event;

import name.cheems.butcher.Butcher;
import name.cheems.butcher.block.ModBlocks;
import name.cheems.butcher.fluid.ModFluids;
import name.cheems.butcher.sound.ModSounds;
import net.minecraft.block.PointedDripstoneBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

public class BloodGrowthHandler {

    public static void trySpawnCreature(ServerWorld world, BlockPos dripstonePos) {

        BlockPos solidPos = dripstonePos.up();
        BlockPos bloodPos = solidPos.up();

        if (!world.getFluidState(bloodPos).isOf(ModFluids.STILL_BLOOD)) {
            return;
        }

        if (!world.getBlockState(solidPos).isSolidBlock(world, solidPos)) {
            return;
        }

        if (!PointedDripstoneBlock.canDrip(world.getBlockState(dripstonePos))) {
            return;
        }

        BlockPos fleshPos = dripstonePos.down(3);

        if (!world.getBlockState(fleshPos).isOf(ModBlocks.FLESH_BLOCK)) {
            return;
        }

        if (!world.isAir(fleshPos.up()) || !world.isAir(fleshPos.up(2))) {
            return;
        }

        Random random = world.getRandom();

        Butcher.LOGGER.info("BLOOD GROWTH CONDITIONS PASSED!");

        EntityType<?> entityType = switch (random.nextInt(5)) {
            case 0 -> EntityType.COW;
            case 1 -> EntityType.CHICKEN;
            case 2 -> EntityType.PIG;
            case 3 -> EntityType.SHEEP;
            default -> EntityType.VILLAGER;
        };

        var entity = entityType.create(world);

        if (entity == null) {
            return;
        }

        entity.refreshPositionAndAngles(fleshPos.getX() + 0.5, fleshPos.getY() - 1.0, fleshPos.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);

        if (world.spawnEntity(entity)) {
            MeatGrowthAnimation.start(entity, fleshPos);
        }
    }
}
