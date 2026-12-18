package name.cheems.butcher.event;

import name.cheems.butcher.Butcher;
import name.cheems.butcher.CorruptionManager;
import name.cheems.butcher.entity.CorruptionVisualEntity;
import name.cheems.butcher.entity.ModEntities;
import name.cheems.butcher.particle.ModParticles;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CorruptionDeathAnimation {

    private static final int FALL_APART_DURATION = 241;
    private static final int TRAVEL_DURATION = 128;
    private static final int RISE_DURATION = 100;

    private static final int ESCAPE_RADIUS = 50;

    private static final Map<UUID, Animation> ANIMATIONS = new HashMap<>();

    private CorruptionDeathAnimation() {}

    private static class Animation {
        ServerWorld world;

        double startX;
        double startY;
        double startZ;

        double destinationX;
        double destinationY;
        double destinationZ;

        float yaw;
        float pitch;

        int tick = 0;

        boolean wasInvisible;
        boolean hadNoGravity;
        boolean wasInvulnerable;

        CorruptionVisualEntity visual;

        Animation(ServerPlayerEntity player, BlockPos destination) {
            this.world = player.getServerWorld();

            this.startX = player.getX();
            this.startY = player.getY();
            this.startZ = player.getZ();

            this.destinationX = destination.getX() + 0.5;
            this.destinationY = destination.getY();
            this.destinationZ = destination.getZ() + 0.5;

            this.yaw = player.getYaw();
            this.pitch = player.getPitch();

            this.wasInvisible = player.isInvisible();
            this.hadNoGravity = player.hasNoGravity();
            this.wasInvulnerable = player.isInvulnerable();
        }
    }

    public static void register() {
        Butcher.LOGGER.info("Registering Corruption Death Animation for " + Butcher.MOD_ID);
        ServerTickEvents.END_SERVER_TICK.register(CorruptionDeathAnimation::tick);
    }

    public static boolean start(ServerPlayerEntity player) {

        UUID uuid = player.getUuid();

        if (ANIMATIONS.containsKey(uuid)) {
            return false;
        }

        BlockPos destination = findSafeDestination(player.getServerWorld(), player.getBlockPos());

        if (destination == null) {
            return false;
        }

        Animation animation = new Animation(player, destination);

        CorruptionVisualEntity visual = spawnVisual(
                animation.world,
                uuid,
                animation.startX,
                animation.startY,
                animation.startZ,
                animation.yaw,
                true);

        if (visual == null) {
            return false;
        }

        CorruptionManager manager = CorruptionManager.get(player.getServer());

        if (!manager.activateCorruptionTotem(player)) {
            visual.discard();
            return false;
        }

        animation.visual = visual;

        ANIMATIONS.put(uuid, animation);

        player.setInvisible(true);
        player.setNoGravity(true);
        player.setInvulnerable(true);
        player.setVelocity(Vec3d.ZERO);
        player.setHealth(1.0F);

        spawnBloodBurst(player);

        return true;
    }

    private static void tick(MinecraftServer server) {

        var iterator = ANIMATIONS.entrySet().iterator();

        while (iterator.hasNext()) {

            Map.Entry<UUID, Animation> entry = iterator.next();

            ServerPlayerEntity player = server.getPlayerManager().getPlayer(entry.getKey());

            Animation animation = entry.getValue();

            if (player == null || !player.isAlive()) {

                if (animation.visual != null) {
                    animation.visual.discard();
                }

                iterator.remove();
                continue;
            }

            animation.tick++;

            player.setVelocity(Vec3d.ZERO);
            player.velocityModified = true;
            player.setSprinting(false);
            player.setSneaking(false);

            player.setInvisible(true);
            player.setVelocity(Vec3d.ZERO);
            player.setOnGround(true);

            //Fall appart
            if (animation.tick <= FALL_APART_DURATION) {

                double progress = (double) animation.tick / FALL_APART_DURATION;

                double y = animation.startY - progress * 1.25;

                spawnBloodTrail(
                        animation.world,
                        animation.startX,
                        y,
                        animation.startZ
                );
            }

            //Move
            else if (animation.tick <= FALL_APART_DURATION + TRAVEL_DURATION) {

                if (animation.tick == FALL_APART_DURATION + 1) {

                    if (animation.visual != null) {
                        animation.visual.discard();
                        animation.visual = null;
                    }
                }

                travel(player, animation);
            }

            //Reappear
            else if (animation.tick <= FALL_APART_DURATION + TRAVEL_DURATION + RISE_DURATION) {

                if (animation.tick == FALL_APART_DURATION + TRAVEL_DURATION + 1) {

                    double undergroundY = animation.destinationY - 2.0625;

                    animation.visual = spawnVisual(
                            animation.world,
                            player.getUuid(),
                            animation.destinationX,
                            undergroundY,
                            animation.destinationZ,
                            animation.yaw,
                            false
                    );

                    if (animation.visual == null) {
                        finish(player, animation);
                        iterator.remove();
                        continue;
                    }
                }
                reappear(animation);

                spawnBloodTrail(
                        animation.world,
                        animation.destinationX,
                        animation.destinationY - 1.0,
                        animation.destinationZ);
            }
            else {

                finish(player, animation);
                iterator.remove();
            }
        }
    }

    private static CorruptionVisualEntity spawnVisual(ServerWorld world, UUID owner,
                                                      double x, double y, double z,
                                                      float yaw, boolean fallAppart){

        CorruptionVisualEntity visual = new CorruptionVisualEntity(ModEntities.CORRUPTION_VISUAL, world);

        visual.setOwnerUuid(owner);

        visual.refreshPositionAndAngles(x,y,z, yaw, 0.0F);

        //Butcher.LOGGER.info("requested yaw = " + yaw + ", entity yaw = " + visual.getYaw() + ", previous yaw = " + visual.prevYaw);

        if (!world.spawnEntity(visual)){
            return null;
        }

        if (fallAppart){
            visual.playFallAppart();
        } else{
            visual.playReappear();
        }

        return visual;
    }

    // Travel

    private static void travel(ServerPlayerEntity player, Animation animation) {

        int travelTick = animation.tick - FALL_APART_DURATION;

        double progress = (double) travelTick / TRAVEL_DURATION;

        progress = progress * progress * (3.0 - 2.0 * progress);

        double startY = animation.startY - 1.25;
        double destinationY = animation.destinationY - 1.25;

        //I'm lerping so hard rn
        double x = lerp(animation.startX, animation.destinationX, progress);

        double y = lerp(startY, destinationY, progress);

        double z = lerp(animation.startZ, animation.destinationZ, progress);

        teleport(player, animation, x, y, z);

        player.setInvisible(true);

        spawnBloodTrail(animation.world, x, y + 0.5, z);
    }

    private static void reappear(Animation animation) {
        if (animation.visual == null || animation.visual.isRemoved()) {
            return;
        }

        float progress = Math.min(1.0f, (float) (animation.tick - FALL_APART_DURATION - TRAVEL_DURATION) / RISE_DURATION);

        float eased = 1.0f - (1.0f - progress) * (1.0f - progress);

        double undergroundY = animation.destinationY - 2.0625;
        double y = undergroundY + 2.0625 * eased;

        animation.visual.setPosition(animation.destinationX, y, animation.destinationZ);
    }

    private static void finish(ServerPlayerEntity player, Animation animation) {

        if (animation.visual != null) {
            animation.visual.discard();
            animation.visual = null;
        }

        teleport(player, animation, animation.destinationX, animation.destinationY, animation.destinationZ);

        player.setInvisible(animation.wasInvisible);
        player.setNoGravity(animation.hadNoGravity);
        player.setInvulnerable(animation.wasInvulnerable);

        player.setVelocity(Vec3d.ZERO);
        player.setHealth(1.0F);

        player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.REGENERATION,
                900,
                1
        ));

        player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.ABSORPTION,
                100,
                1
        ));

        player.addStatusEffect(new StatusEffectInstance(
                StatusEffects.FIRE_RESISTANCE,
                800,
                0
        ));

        spawnBloodBurst(player);
    }

    private static void teleport(ServerPlayerEntity player, Animation animation, double x, double y, double z) {

        player.teleport(
                animation.world,
                x,
                y,
                z,
                Set.of(),
                animation.yaw,
                animation.pitch
        );
    }

    //Blood!

    private static void spawnBloodTrail(ServerWorld world, double x, double y, double z) {

        world.spawnParticles(
                ModParticles.BLOOD_PARTICLE, x, y+1, z,
                4,
                0.15,
                0.25,
                0.15,
                0.02
        );
    }

    //More Blood!

    private static void spawnBloodBurst(ServerPlayerEntity player) {

        player.getServerWorld().spawnParticles(
                ModParticles.BLOOD_PARTICLE,
                player.getX(),
                player.getY() + 0.8,
                player.getZ(),
                35,
                0.5,
                0.8,
                0.5,
                0.12
        );
    }

    //Makes sure the block is safe

    private static BlockPos findSafeDestination(ServerWorld world, BlockPos origin) {

        var random = world.getRandom();

        for (int attempt = 0; attempt < 60; attempt++) {

            int offsetX = random.nextInt(ESCAPE_RADIUS * 2 + 1) - ESCAPE_RADIUS;

            int offsetZ = random.nextInt(ESCAPE_RADIUS * 2 + 1) - ESCAPE_RADIUS;

            if (offsetX * offsetX + offsetZ * offsetZ < 51) {
                continue;
            }

            int x = origin.getX() + offsetX;
            int z = origin.getZ() + offsetZ;

            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);

            BlockPos feet = new BlockPos(x, y, z);
            BlockPos head = feet.up();
            BlockPos ground = feet.down();

            if (!world.getWorldBorder().contains(feet)) {
                continue;
            }

            if (!world.getBlockState(ground).isSolidBlock(world, ground)) {
                continue;
            }

            if (!world.getBlockState(feet).isAir()
                    || !world.getBlockState(head).isAir()) {
                continue;
            }

            if (!world.getFluidState(feet).isEmpty()
                    || !world.getFluidState(head).isEmpty()) {
                continue;
            }

            return feet;
        }

        return null;
    }

    private static double lerp(double start, double end, double progress) {
        return start + (end - start) * progress;
    }
}
