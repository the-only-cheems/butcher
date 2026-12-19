package name.cheems.butcher.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class MeatHookEntity extends ThrownEntity {
    private LivingEntity hookedEntity;

    public MeatHookEntity(EntityType<? extends  MeatHookEntity> type, World world) {
        super(type, world);
    }

    public MeatHookEntity(World world, PlayerEntity owner) {
        super(ModEntities.MEAT_HOOK, world);
        this.setOwner(owner);
        this.setPosition(owner.getX(),owner.getEyeY() - 0.1 ,owner.getZ());
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);

        if (this.getWorld().isClient) return;

        if(entityHitResult.getEntity() instanceof LivingEntity target){

            boolean alreadyHooked = !this.getWorld().getEntitiesByClass(MeatHookEntity.class, target.getBoundingBox().expand(0.1), hook -> hook != this && hook.hookedEntity == target).isEmpty();

            if (alreadyHooked) {
                this.discard();
                return;
            }

            hookedEntity = target;

            this.setNoGravity(true);
            this.setVelocity(Vec3d.ZERO);
        }
    }

    @Override
    protected void onBlockHit(BlockHitResult blockHitResult) {
        super.onBlockHit(blockHitResult);

        if (!this.getWorld().isClient) {
            this.discard();
        }
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
    }

    @Override
    public void tick() {

        if (hookedEntity == null) {
            super.tick();
            return;
        }

        if (this.getWorld().isClient) {
            super.tick();
            return;
        }

        // This makes it so if target dies it dies
        if (!hookedEntity.isAlive() || !(this.getOwner() instanceof PlayerEntity player) || !player.isAlive()) {
            this.discard();
            return;
        }

        Vec3d direction = player.getPos().subtract(hookedEntity.getPos());

        double distance = direction.length();

        // Stop pulling if too close or too far
        if (distance < 1.5 || distance > 25) {
            this.discard();
            return;
        }

        Vec3d horizontalDirection = new Vec3d(direction.x, 0, direction.z).normalize();

        boolean blocked = !this.getWorld().isSpaceEmpty(hookedEntity, hookedEntity.getBoundingBox().offset(
                horizontalDirection.multiply(0.2)));

        if (blocked) {
            boolean canMoveUp = this.getWorld().isSpaceEmpty(hookedEntity, hookedEntity.getBoundingBox().offset(0, 0.25, 0));
            if (canMoveUp) {

                // Pull the entity upwards along the wall.
                hookedEntity.setVelocity(
                        horizontalDirection.x * 0.08,
                        Math.max(hookedEntity.getVelocity().y, 0.28),
                        horizontalDirection.z * 0.08
                );
            }else{

                hookedEntity.setVelocity(
                        horizontalDirection.x * 0.08,
                        hookedEntity.getVelocity().y,
                        horizontalDirection.z * 0.08
                );
            }
        } else {
            direction = direction.normalize();

            Vec3d pullVelocity = direction.multiply(0.08);

            hookedEntity.setVelocity(hookedEntity.getVelocity().add(pullVelocity));
        }

        hookedEntity.velocityModified = true;

        this.setPosition(
                hookedEntity.getX(),
                hookedEntity.getBodyY(0.5),
                hookedEntity.getZ()
        );
    }

    @Override
    protected double getGravity() {
        return 0.03F;
    }
}
