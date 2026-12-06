package name.cheems.butcher.item.custom;

import name.cheems.butcher.entity.MeatHookEntity;
import name.cheems.butcher.sound.ModSounds;
import net.minecraft.client.sound.SoundEngine;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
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

            world.playSound(null, BlockPos.ofFloored(user.getPos()), SoundEvents.ENTITY_FISHING_BOBBER_THROW, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }

        return TypedActionResult.success(stack, world.isClient);
    }
}
