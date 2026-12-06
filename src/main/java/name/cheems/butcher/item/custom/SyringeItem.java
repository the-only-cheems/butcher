package name.cheems.butcher.item.custom;

import name.cheems.butcher.Butcher;
import name.cheems.butcher.effect.ModEffects;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class SyringeItem extends Item {
    public SyringeItem(Settings settings) {
        super(settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        World world = user.getWorld();

        if (!world.isClient && !user.getItemCooldownManager().isCoolingDown(this)){
            entity.addStatusEffect(new StatusEffectInstance(ModEffects.ITCHING,
                    200,
                    0,
                    false,
                    false,
                    true));

            user.getItemCooldownManager().set(this, 400);

            stack.damage(1, user, LivingEntity.getSlotForHand(hand));
        }

        return ActionResult.SUCCESS;
    }

}
