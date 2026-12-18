package name.cheems.butcher.entity;

import name.cheems.butcher.Butcher;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {

    public static final EntityType<MeatHookEntity> MEAT_HOOK = Registry.register(Registries.ENTITY_TYPE, Identifier.of(Butcher.MOD_ID, "meat_hook"),
                    EntityType.Builder.<MeatHookEntity>create(MeatHookEntity::new, SpawnGroup.MISC)
                            .dimensions(0.25F, 0.25F).maxTrackingRange(8).trackingTickInterval(1).build());

    public static final EntityType<TestGeoEntity> TEST = Registry.register(Registries.ENTITY_TYPE, Identifier.of(Butcher.MOD_ID, "test"),
            EntityType.Builder.create(TestGeoEntity::new, SpawnGroup.MISC).dimensions(0.6f,1.8f).build());

    public static final EntityType<CorruptionVisualEntity> CORRUPTION_VISUAL = Registry.register(Registries.ENTITY_TYPE, Identifier.of(Butcher.MOD_ID, "corruption_visual"),
            EntityType.Builder.create(CorruptionVisualEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6f, 1.8f).maxTrackingRange(64).trackingTickInterval(1).build("butcher:corruption_visual"));

    public static void registerModEntities() {
        Butcher.LOGGER.info("Registering entities for " + Butcher.MOD_ID);
    }

    public static void registerAttributes() {
        FabricDefaultAttributeRegistry.register(TEST, ArmorStandEntity.createLivingAttributes().build());
    }
}
