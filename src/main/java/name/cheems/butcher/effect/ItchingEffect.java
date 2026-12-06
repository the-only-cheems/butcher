package name.cheems.butcher.effect;

import name.cheems.butcher.Butcher;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.w3c.dom.Entity;

public class ItchingEffect extends StatusEffect {
    public ItchingEffect(StatusEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public boolean applyUpdateEffect(LivingEntity entity, int amplifier) {

        if (entity instanceof PlayerEntity player && !player.getWorld().isClient()) {

            // Stupid maths I don't really understand but it works
            double angle = player.getRandom().nextDouble() * Math.PI * 2;

            Vec3d direction = new Vec3d(Math.cos(angle), 0, Math.sin(angle));

            double strength = 0.4;

            player.setVelocity(direction.x * strength, 0.2, direction.z * strength);

            player.velocityModified = true;

            Butcher.LOGGER.info("Player hit");

            return super.applyUpdateEffect(entity, amplifier);
        } else if (!entity.getWorld().isClient()) {
            double angle = entity.getRandom().nextDouble() * Math.PI * 2;

            Vec3d direction = new Vec3d(Math.cos(angle), 0, Math.sin(angle));

            double strength = 0.4;

            entity.setVelocity(direction.x * strength, 0.2, direction.z * strength);

            entity.velocityModified = true;

            Butcher.LOGGER.info("Entity hit");

            return super.applyUpdateEffect(entity, amplifier);
        }
        return false;
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        int interval = Math.max(1, 100 - (amplifier * 5));
        return duration % interval == 0;
    }
}
