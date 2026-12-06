package name.cheems.butcher.entity;

import name.cheems.butcher.Butcher;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {

    public static final EntityType<MeatHookEntity> MEAT_HOOK = Registry.register(Registries.ENTITY_TYPE, Identifier.of(Butcher.MOD_ID, "meat_hook"),
                    EntityType.Builder.<MeatHookEntity>create(MeatHookEntity::new, SpawnGroup.MISC)
                            .dimensions(0.25F, 0.25F).maxTrackingRange(8).trackingTickInterval(1).build());

    public static void registerModEntities() {
        Butcher.LOGGER.info("Registering entities for " + Butcher.MOD_ID);
    }
}
