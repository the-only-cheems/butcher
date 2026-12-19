package name.cheems.butcher.item.custom;

import name.cheems.butcher.CorruptionManager;
import name.cheems.butcher.sound.ModSounds;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StunGunItem extends Item {
    public StunGunItem(Settings settings) {
        super(settings);
    }

    private boolean canUse(PlayerEntity player) {
        if (!(player instanceof ServerPlayerEntity serverPlayer)) {
            return true;
        }

        CorruptionManager corruption = CorruptionManager.get(serverPlayer.getServer());

        return corruption.getCorruption(serverPlayer.getUuid()) >= 25;
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        World world = user.getWorld();

        if (world instanceof ServerWorld && !canUse(user)) {
            user.sendMessage(net.minecraft.text.Text.literal("You do not have the power to do this."), true);

            return ActionResult.FAIL;
        }

        if (!world.isClient && !user.getItemCooldownManager().isCoolingDown(this)){
            entity.addStatusEffect(
                    new StatusEffectInstance(
                            StatusEffects.BLINDNESS,
                            200,
                            0
                    )
            );

            CorruptionManager corruption = CorruptionManager.get(user.getServer());

            corruption.removeCorruption(user.getUuid(), 1);

            user.getItemCooldownManager().set(this, 600);

            stack.damage(1, user, LivingEntity.getSlotForHand(hand));

            world.playSound(null, BlockPos.ofFloored(user.getPos()), ModSounds.STUN_GUN, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }

        return ActionResult.SUCCESS;
    }
}
