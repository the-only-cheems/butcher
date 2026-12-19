package name.cheems.butcher.item.custom;

import name.cheems.butcher.Butcher;
import name.cheems.butcher.CorruptionManager;
import name.cheems.butcher.effect.ModEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class SyringeItem extends Item {
    public SyringeItem(Settings settings) {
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
            entity.addStatusEffect(new StatusEffectInstance(ModEffects.ITCHING,
                    200,
                    0,
                    false,
                    false,
                    true));

            user.getItemCooldownManager().set(this, 400);

            CorruptionManager corruption = CorruptionManager.get(user.getServer());

            corruption.removeCorruption(user.getUuid(), 1);

            stack.damage(1, user, LivingEntity.getSlotForHand(hand));
        }

        return ActionResult.SUCCESS;
    }

}
