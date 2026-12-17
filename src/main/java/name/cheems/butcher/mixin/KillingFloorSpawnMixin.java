package name.cheems.butcher.mixin;

import name.cheems.butcher.Butcher;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.SpawnHelper;
import net.minecraft.world.chunk.WorldChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpawnHelper.class)
public class KillingFloorSpawnMixin {

    @Inject(method = "spawn", at = @At("HEAD"), cancellable = true)
    private static void butcher$disableNaturalSpawning(ServerWorld world, WorldChunk chunk, SpawnHelper.Info info, boolean spawnAnimals, boolean spawnMonsters, boolean rareSpawn, CallbackInfo ci) {
        if (world.getRegistryKey().equals(Butcher.KILLING_FLOOR)) {
            ci.cancel();
        }
    }
}
