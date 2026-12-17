package name.cheems.butcher.event;

import name.cheems.butcher.Butcher;
import name.cheems.butcher.CorruptionManager;
import name.cheems.butcher.particle.ModParticles;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class CorruptionDeathAnimation {

    private static final int SINK_DURATION = 8;
    private static final int TRAVEL_DURATION = 128;
    private static final int RISE_DURATION = 8;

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

        CorruptionManager manager = CorruptionManager.get(player.getServer());

        if (!manager.activateCorruptionTotem(player)) {
            return false;
        }

        Animation animation = new Animation(player, destination);

        ANIMATIONS.put(uuid, animation);

        // Prevent movement and damage during the animation.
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
                iterator.remove();
                continue;
            }

            animation.tick++;

            player.setVelocity(Vec3d.ZERO);

            if (animation.tick <= SINK_DURATION) {

                sink(player, animation);

            } else if (animation.tick <= SINK_DURATION + TRAVEL_DURATION) {

                travel(player, animation);

            } else if (animation.tick <= SINK_DURATION + TRAVEL_DURATION + RISE_DURATION) {

                rise(player, animation);

            } else {

                finish(player, animation);
                iterator.remove();

            }
        }
    }

    //Sink into the ground

    private static void sink(ServerPlayerEntity player, Animation animation) {

        double progress = (double) animation.tick / SINK_DURATION;

        double y = animation.startY - (progress * 1.25);

        teleport(player, animation, animation.startX, y, animation.startZ);

        spawnBloodTrail(animation.world, animation.startX, y, animation.startZ);
    }

    // Travel

    private static void travel(ServerPlayerEntity player, Animation animation) {

        player.setInvisible(true);

        int travelTick = animation.tick - SINK_DURATION;

        double progress = (double) travelTick / TRAVEL_DURATION;

        progress = progress * progress * (3.0 - 2.0 * progress);

        double startY = animation.startY - 1.25;
        double destinationY = animation.destinationY - 1.25;

        double x = lerp(animation.startX, animation.destinationX, progress);
        double y = lerp(startY, destinationY, progress);
        double z = lerp(animation.startZ, animation.destinationZ, progress);

        teleport(player, animation, x, y, z);

        spawnBloodTrail(animation.world, x, y + 0.5, z);
    }

    //Rise from the ground

    private static void rise(ServerPlayerEntity player, Animation animation) {

        player.setInvisible(animation.wasInvisible);
        player.setInvisible(false);

        int riseTick = animation.tick - SINK_DURATION - TRAVEL_DURATION;

        double progress = (double) riseTick / RISE_DURATION;

        double y = animation.destinationY - 1.25 + (progress * 1.25);

        teleport(player, animation, animation.destinationX, y, animation.destinationZ);

        spawnBloodTrail(animation.world, animation.destinationX, y, animation.destinationZ);
    }

    private static void finish(ServerPlayerEntity player, Animation animation) {

        teleport(player, animation, animation.destinationX, animation.destinationY, animation.destinationZ);

        player.setNoGravity(animation.hadNoGravity);
        player.setInvulnerable(animation.wasInvulnerable);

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
