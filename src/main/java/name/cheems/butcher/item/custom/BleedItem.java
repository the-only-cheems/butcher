package name.cheems.butcher.item.custom;

import name.cheems.butcher.Butcher;
import name.cheems.butcher.CorruptionManager;
import name.cheems.butcher.ModEntityTags;
import name.cheems.butcher.effect.ModEffects;
import name.cheems.butcher.item.ModItems;
import name.cheems.butcher.particle.ModParticles;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.Objects;

public class BleedItem extends Item{

    public BleedItem(Item.Settings settings) {
        super(settings);
    }

    @Override
    public boolean postHit(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        return true;
    }

    @Override
    public void postDamageEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        stack.damage(1, attacker, EquipmentSlot.MAINHAND);

        target.addStatusEffect(new StatusEffectInstance(ModEffects.BLEED,
                120,
                0,
                false,
                false,
                true));

        if (target.getType().isIn(ModEntityTags.CAN_BE_BUTCHERED)) {

            if (attacker.isPlayer()){

                ServerPlayerEntity player = (ServerPlayerEntity) attacker;

                CorruptionManager corruption = CorruptionManager.get(Objects.requireNonNull(player.getServer()));

                int stage = corruption.getStage(player.getUuid());

                if (stage == 3 || stage == 2){

                    int random = (int)(Math.random() * 6);

                    if (random == 1){
                        target.dropItem(ModItems.RIB, 1);
                    } else {
                        target.dropItem(ModItems.MYSTERY_MEAT, 1);
                    }
                    return;
                }
            }

            target.dropItem(ModItems.MYSTERY_MEAT, 1);

        }
    }
}