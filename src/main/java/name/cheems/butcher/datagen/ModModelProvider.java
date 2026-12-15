package name.cheems.butcher.datagen;

import name.cheems.butcher.block.ModBlocks;
import name.cheems.butcher.fluid.ModFluids;
import name.cheems.butcher.item.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.client.*;
import net.minecraft.util.Identifier;

public class ModModelProvider extends FabricModelProvider {
    public ModModelProvider(FabricDataOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockStateModelGenerator blockStateModelGenerator) {
    }

    @Override
    public void generateItemModels(ItemModelGenerator itemModelGenerator) {
        itemModelGenerator.register(ModItems.MYSTERY_MEAT, Models.GENERATED);
        itemModelGenerator.register(ModItems.MYSTERY_MEAT_COOKED, Models.GENERATED);
        itemModelGenerator.register(ModItems.RAZOR, Models.HANDHELD);
        itemModelGenerator.register(ModItems.CLEAVER, Models.HANDHELD);
        itemModelGenerator.register(ModItems.BONE_SAW, Models.HANDHELD);
        itemModelGenerator.register(ModItems.STEAK_KNIFE, Models.HANDHELD);
        itemModelGenerator.register(ModItems.SKINNING_KNIFE, Models.HANDHELD);
        itemModelGenerator.register(ModItems.MEAT_INJECTOR, Models.HANDHELD);
        itemModelGenerator.register(ModFluids.BLOOD_BUCKET, Models.GENERATED);
        itemModelGenerator.register(ModItems.MEAT_HOOK, Models.HANDHELD);
        itemModelGenerator.register(ModItems.STUN_GUN, Models.HANDHELD);
        itemModelGenerator.register(ModItems.RIB, Models.GENERATED);



    }
}
