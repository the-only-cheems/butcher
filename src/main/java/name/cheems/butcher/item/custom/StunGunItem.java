package name.cheems.butcher.item.custom;

import name.cheems.butcher.sound.ModSounds;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StunGunItem extends Item {
    public StunGunItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        World world = user.getWorld();

        if (!world.isClient && !user.getItemCooldownManager().isCoolingDown(this)){
            entity.addStatusEffect(
                    new StatusEffectInstance(
                            StatusEffects.BLINDNESS,
                            200,
                            0
                    )
            );

            user.getItemCooldownManager().set(this, 600);

            stack.damage(1, user, LivingEntity.getSlotForHand(hand));

            world.playSound(null, BlockPos.ofFloored(user.getPos()), ModSounds.STUN_GUN, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }

        return ActionResult.SUCCESS;
    }
}
