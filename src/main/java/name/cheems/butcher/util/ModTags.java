package name.cheems.butcher.util;

import name.cheems.butcher.Butcher;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public class ModTags {

    public static class Items {
        public static final TagKey<Item> MEATS = TagKey.of(RegistryKeys.ITEM, Identifier.of(Butcher.MOD_ID, "meats"));

    }

    public static void registerModTags() {
        Butcher.LOGGER.info("Registering Tags for " + Butcher.MOD_ID);
    }
}