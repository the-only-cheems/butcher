package name.cheems.butcher.event;

import name.cheems.butcher.Butcher;
import name.cheems.butcher.particle.ModParticles;
import name.cheems.butcher.sound.ModSounds;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class MeatGrowthAnimation {

    private static final int ANIMATION_TICKS = 24;
    private static final double ANIMATION_DISTANCE = 1.2;

    private static final List<GrowthAnimation> ACTIVE_ANIMATIONS = new ArrayList<>();

    public static void register() {

        Butcher.LOGGER.info("Registering meat growth animations for " + Butcher.MOD_ID);

        ServerTickEvents.END_SERVER_TICK.register(server -> {

            Iterator<GrowthAnimation> iterator = ACTIVE_ANIMATIONS.iterator();

            while (iterator.hasNext()) {

                GrowthAnimation animation = iterator.next();

                if (animation.tick()) {
                    iterator.remove();
                }
            }
        });
    }

    public static void start(Entity entity, BlockPos fleshPos) {

        for (GrowthAnimation animation : ACTIVE_ANIMATIONS) {
            if (animation.entity == entity) {
                return;
            }
        }

        ACTIVE_ANIMATIONS.add(new GrowthAnimation(entity, fleshPos));
    }

    private static class GrowthAnimation {

        private final Entity entity;

        private int tick = 0;

        private final double x;
        private final double y;
        private final double z;

        private final boolean originalNoClip;
        private final boolean originalNoGravity;

        private GrowthAnimation(Entity entity, BlockPos fleshPos) {

            this.entity = entity;

            this.x = fleshPos.getX() + 0.5;
            this.y = fleshPos.getY() + 1.0;
            this.z = fleshPos.getZ() + 0.5;

            this.originalNoClip = entity.noClip;
            this.originalNoGravity = entity.hasNoGravity();

            entity.setPosition(x, y - ANIMATION_DISTANCE, z);

            entity.noClip = true;
            entity.setNoGravity(true);
            entity.setVelocity(0, 0, 0);
            entity.fallDistance = 0;

            ServerWorld world = (ServerWorld) entity.getWorld();

            world.playSound(null, fleshPos, ModSounds.MEAT_PORTAL_TELEPORT, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }

        private boolean tick() {

            if (!entity.isAlive()) {
                restoreEntity();
                return true;
            }

            entity.setVelocity(0, 0, 0);
            entity.fallDistance = 0;

            double progress = (double) tick / ANIMATION_TICKS;

            // Ease out
            double eased = 1.0 - ((1.0 - progress) * (1.0 - progress));

            double currentY = y - ANIMATION_DISTANCE + (eased * ANIMATION_DISTANCE);

            entity.setPosition(x, currentY, z);

            spawnParticles();

            tick++;

            if (tick >= ANIMATION_TICKS) {

                entity.setPosition(x, y, z);

                restoreEntity();

                return true;
            }

            return false;
        }

        private void restoreEntity() {

            entity.noClip = originalNoClip;
            entity.setNoGravity(originalNoGravity);

            entity.setVelocity(0, 0, 0);
            entity.fallDistance = 0;
        }

        private void spawnParticles() {

            ServerWorld world = (ServerWorld) entity.getWorld();

            double px = entity.getX();
            double py = entity.getY();
            double pz = entity.getZ();

            world.spawnParticles(ModParticles.BLOOD_PARTICLE, px, py, pz, 10, 0.2, 0.1, 0.2, 0);
        }
    }
}