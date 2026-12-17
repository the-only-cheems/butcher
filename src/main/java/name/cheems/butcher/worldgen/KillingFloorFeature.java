package name.cheems.butcher.worldgen;

import com.mojang.serialization.Codec;
import name.cheems.butcher.Butcher;
import net.minecraft.block.Block;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;
import org.apache.logging.log4j.message.StructuredDataId;

import java.util.List;
import java.util.Optional;

public class KillingFloorFeature extends Feature<DefaultFeatureConfig> {

    private static final int CORRIDOR_X = 0;
    private static final int FLOOR_Y = 1;

    private static final List<Identifier> CORRIDORS = List.of(
            Identifier.of(Butcher.MOD_ID, "kf_boxes"),
            Identifier.of(Butcher.MOD_ID, "kf_meat"),
            Identifier.of(Butcher.MOD_ID, "kf_blank"),
            Identifier.of(Butcher.MOD_ID, "kf_drains"),
            Identifier.of(Butcher.MOD_ID, "kf_blood_tank"),
            Identifier.of(Butcher.MOD_ID, "kf_bone"),
            Identifier.of(Butcher.MOD_ID, "kf_house")
    );

    public KillingFloorFeature() {
        super(DefaultFeatureConfig.CODEC);
    }

    @Override
    public boolean generate(FeatureContext<DefaultFeatureConfig> context) {

        StructureWorldAccess world = context.getWorld();

        // ONLY IN KILLING FLOOR DIMENSION
        if (!world.toServerWorld().getRegistryKey().equals(Butcher.KILLING_FLOOR)){
            Butcher.LOGGER.info("Wrong dimension: {}", world.toServerWorld().getRegistryKey());
            return false;
        }

        BlockPos origin = context.getOrigin();

        ChunkPos chunkPos = new ChunkPos(origin);

        if (chunkPos.x != CORRIDOR_X){
            return false;
        }

        int sectionZ = chunkPos.z;

        long seed = world.getSeed();

        long sectionSeed = seed ^ ((long) sectionZ * 341873128712L) ^ 987234911L;

        Random random = Random.create(sectionSeed);

        StructureTemplateManager manager = world.getServer().getStructureTemplateManager();

        Identifier structureId = CORRIDORS.get(random.nextInt(CORRIDORS.size()));

        Butcher.LOGGER.info("Selected corridor: {}", structureId);

        Optional<StructureTemplate> template = manager.getTemplate(structureId);

        if (template.isEmpty()) {
            Butcher.LOGGER.error("Unable to load corridor section: {}", structureId);
            return false;
        }

        StructureTemplate structure = template.get();

        BlockPos placementPos = new BlockPos(0, FLOOR_Y, chunkPos.getStartZ());

        StructurePlacementData placementData = new StructurePlacementData();

        boolean placed = structure.place(
                world,
                placementPos,
                placementPos,
                placementData,
                random,
                Block.NOTIFY_LISTENERS
        );

        Butcher.LOGGER.info("Structure placement result: {}", placed);

        return placed;
    }
}
