package name.cheems.butcher.entity;

import name.cheems.butcher.Butcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.EntityTrackerEntry;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.UUID;

public class CorruptionVisualEntity extends Entity implements GeoEntity {

    private static final TrackedData<String> OWNER_UUID = DataTracker.registerData(CorruptionVisualEntity.class, TrackedDataHandlerRegistry.STRING);

    private static final RawAnimation FALL_APPART = RawAnimation.begin().thenPlay("fall_appart");

    private static final RawAnimation REAPPEAR = RawAnimation.begin().thenPlay("reappear");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public CorruptionVisualEntity(EntityType<? extends CorruptionVisualEntity> type, World world){
        super(type,world);
        setNoGravity(true);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder){
        builder.add(OWNER_UUID, "");
    }

    public void setOwnerUuid(UUID uuid){
        getDataTracker().set(OWNER_UUID, uuid.toString());
    }

    public UUID getOwnerUuid() {
        String value = getDataTracker().get(OWNER_UUID);

        if(value.isEmpty()){
            return null;
        }

        try {
            return UUID.fromString(value);
        } catch (IllegalArgumentException exception){
            return null;
        }
    }

    public void playFallAppart() {
        triggerAnim("main", "fall_appart");
    }

    public void playReappear() {
        triggerAnim("main", "reappear");
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(
                new AnimationController<>(
                        this, "main", 0, state -> PlayState.STOP)
                        .triggerableAnim("fall_appart", FALL_APPART).triggerableAnim("reappear", REAPPEAR)
        );
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache(){
        return cache;
    }

    @Override
    public void tick() {
        super.tick();
        setVelocity(Vec3d.ZERO);

        /*if (getWorld().isClient && age % 20 == 0) {
            Butcher.LOGGER.info("[Butcher CLIENT] Visual yaw = {}, previous yaw = {}", getYaw(), prevYaw);
        }*/
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt){
        if (nbt.contains("OwnerUUID")){
            setOwnerUuid(UUID.fromString(nbt.getString("OwnerUUID")));
        }
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        UUID owner = getOwnerUuid();

        if (owner!=null) {
            nbt.putString("OwnerUUID", owner.toString());
        }

    }
}
