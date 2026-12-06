package name.cheems.butcher.item.custom;

import name.cheems.butcher.entity.MeatHookEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class MeatHookItem extends Item {

    public MeatHookItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(
            World world,
            PlayerEntity user,
            net.minecraft.util.Hand hand) {

        ItemStack stack = user.getStackInHand(hand);

        if (!world.isClient) {

            MeatHookEntity hook = new MeatHookEntity(world, user);

            hook.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, 1.5F, 0.5F);

            world.spawnEntity(hook);

            user.getItemCooldownManager().set(this, 300);

            stack.damage(1, user, LivingEntity.getSlotForHand(hand));
        }

        return TypedActionResult.success(stack, world.isClient);
    }
}
