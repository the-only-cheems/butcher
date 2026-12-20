package name.cheems.butcher;

import name.cheems.butcher.block.ModBlocks;
import name.cheems.butcher.block.ModCauldronBehaviours;
import name.cheems.butcher.block.entity.ModBlockEntities;
import name.cheems.butcher.commands.ModCommands;
import name.cheems.butcher.damage.ModDamageTypes;
import name.cheems.butcher.effect.ModEffects;
import name.cheems.butcher.entity.ModEntities;
import name.cheems.butcher.event.CorruptionDeathAnimation;
import name.cheems.butcher.event.CorruptionDeathHandler;
import name.cheems.butcher.event.MeatGrowthAnimation;
import name.cheems.butcher.fluid.ModFluids;
import name.cheems.butcher.item.ModItemGroups;
import name.cheems.butcher.item.ModItems;
import name.cheems.butcher.particle.ModParticles;
import name.cheems.butcher.recipe.ModRecipies;
import name.cheems.butcher.screen.ModScreenHandlers;
import name.cheems.butcher.sound.ModSounds;
import name.cheems.butcher.event.MeatPortalTeleport;
import name.cheems.butcher.util.ModTags;
import name.cheems.butcher.worldgen.KillingFloorFeature;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import net.minecraft.world.World;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



public class Butcher implements ModInitializer {

	//This is a test to see if comitting works

	public static final String MOD_ID = "butcher";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final RegistryKey<World> KILLING_FLOOR = RegistryKey.of(RegistryKeys.WORLD, Identifier.of(MOD_ID, "killing_floor"));

	public static final Feature<DefaultFeatureConfig> KILLING_FLOOR_FEATURE = new KillingFloorFeature();

	public static final Identifier FEATURE_ID = Identifier.of(MOD_ID, "killing_floor_corridor");

	public static final RegistryKey<net.minecraft.world.gen.feature.PlacedFeature> PLACED_FEATURE_REGISTRY_KEY =
			RegistryKey.of(RegistryKeys.PLACED_FEATURE, FEATURE_ID);


	@Override
	public void onInitialize() {
		ModItemGroups.registerItemGroups();
		MeatPortalTeleport.register();

		ModFluids.registerModFluids();
		ModItems.registerModItems();
		ModBlocks.registerModBlocks();
		ModEntityTags.registerEntityTags();
		ModDamageTypes.registerdamagetypes();
		ModEffects.registerEffects();
		ModParticles.registerParticles();
		ModSounds.registerSounds();
		ModCauldronBehaviours.registerModCauldronBehaviours();
		ModBlockEntities.registerBlockEntities();
		ModScreenHandlers.registerScreenHandlers();
		ModRecipies.registerRecipes();
		ModCommands.register();
		ModEntities.registerModEntities();
		MeatGrowthAnimation.register();
		CorruptionDeathHandler.register();
		CorruptionDeathAnimation.register();
		ModTags.registerModTags();

		//Killing floor shenanigans

		Registry.register(Registries.FEATURE, FEATURE_ID, KILLING_FLOOR_FEATURE);

		BiomeModifications.addFeature(context -> true, GenerationStep.Feature.SURFACE_STRUCTURES, PLACED_FEATURE_REGISTRY_KEY);
		LOGGER.info("Killing Floor world gen Registered!");

		BiomeModifications.addFeature(context -> {
					LOGGER.info("Biome modification applied: {}", context.getBiomeKey());
					return true;
				},
				GenerationStep.Feature.VEGETAL_DECORATION,
				PLACED_FEATURE_REGISTRY_KEY
		);

		//Freaky Deaky Corruption Shit
		CorruptionSync.registerCommon();

		ServerTickEvents.END_SERVER_TICK.register(server -> {
			CorruptionManager manager = CorruptionManager.get(server);

			for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
				manager.tickPlayer(player);
			}
		});

		ServerPlayConnectionEvents.DISCONNECT.register(
				(handler, server) -> {
					CorruptionManager.get(server).onPlayerLeave(handler.player.getUuid());
				}
		);

		EntitySleepEvents.STOP_SLEEPING.register((player, world) -> {
			if (player instanceof ServerPlayerEntity serverPlayer){
				CorruptionManager corruption = CorruptionManager.get(serverPlayer.getServer());

				if (corruption.getCorruption(player.getUuid()) > 0) {

					corruption.removeCorruption(serverPlayer.getUuid(), 10);

					//IDE is stupid, not you
					ServerPlayerEntity playerEntity = (ServerPlayerEntity) player;

					playerEntity.sendMessage(net.minecraft.text.Text.literal("The Corruption starts to fade. Current corruption: "
							+ corruption.getCorruption(player.getUuid())), true);
				}
			}
		});
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
