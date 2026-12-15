package name.cheems.butcher.block;

import com.mojang.serialization.MapCodec;
import name.cheems.butcher.block.custom.*;
import name.cheems.butcher.sound.ModSounds;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import name.cheems.butcher.Butcher;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;

public class ModBlocks {

    public static final Block FLESH_BLOCK = registerBlock("flesh_block",
            new Block(AbstractBlock.Settings.create().strength(0.5f).sounds(ModSounds.FLESH_BLOCK_SOUNDS)));

    public static final Block MEAT_PORTAL = registerBlock("meat_portal",
            new MeatPortalBlock(AbstractBlock.Settings.create().strength(1f).sounds(ModSounds.FLESH_BLOCK_SOUNDS)));

    public static final Block FLESH_LAYER = registerBlock("flesh_layer",
            new FleshLayerBlock(AbstractBlock.Settings.create().strength(0.5f).sounds(ModSounds.FLESH_BLOCK_SOUNDS)));

    public static final Block BLOOD_CAULDRON_BLOCK = registerBlock("blood_cauldron",
            new BloodCauldronBlock(AbstractBlock.Settings.create()));

    public static final Block MEAT_GRINDER = registerBlock("meat_grinder",
            new MeatGrinderBlock(AbstractBlock.Settings.create().strength(1f).nonOpaque()));

    public static final Block SHOP_BELL = registerBlock("shop_bell",
            new ShopBellBlock(AbstractBlock.Settings.create().nonOpaque()));

    public static final Block TOOL_RACK = registerBlock("tool_rack",
            new ToolRackBlock(AbstractBlock.Settings.create().nonOpaque()));

    public static final Block FLESH_LANTERN = registerBlock("flesh_lantern",
            new LanternBlock(AbstractBlock.Settings.create()
                    .mapColor(MapColor.DARK_RED).solid().strength(3.5F)
                    .sounds(ModSounds.FLESH_BLOCK_SOUNDS).luminance(state -> 15)
                    .nonOpaque().pistonBehavior(PistonBehavior.DESTROY)));

    private static Block registerBlock(String name, Block block) {
        registerBlockItem(name, block);
        return Registry.register(Registries.BLOCK, Identifier.of(Butcher.MOD_ID, name), block);
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(Registries.ITEM, Identifier.of(Butcher.MOD_ID, name),
                new BlockItem(block, new Item.Settings()));
    }

    public static void registerModBlocks() {
        Butcher.LOGGER.info("Registering blocks for "+ Butcher.MOD_ID);
    }
}
