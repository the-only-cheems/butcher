package name.cheems.butcher.event;

import name.cheems.butcher.Butcher;
import name.cheems.butcher.CorruptionManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.server.network.ServerPlayerEntity;

public class CorruptionDeathHandler {

    public static void register(){
        Butcher.LOGGER.info("Registering Corruption Death for " + Butcher.MOD_ID);

        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, damagetSource, damageAmmount) ->{
            if (!(entity instanceof ServerPlayerEntity player)){
                return true;
            }

            CorruptionManager manager = CorruptionManager.get(player.getServer());

            if (manager.getCorruption(player.getUuid()) < CorruptionManager.MAX_CORRUPTION){
                return true;
            }

            if (!CorruptionDeathAnimation.start(player)){
                return true;
            }

            return false;
        });
    }
}
