
package name.cheems.butcher;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class CorruptionSync {

    private static final Map<UUID, Integer> LAST_SENT_CORRUPTION = new HashMap<>();

    private CorruptionSync() {
    }

    public static void registerCommon() {
        PayloadTypeRegistry.playS2C().register(CorruptionStagePayload.ID, CorruptionStagePayload.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.player;

            CorruptionManager manager = CorruptionManager.get(server);

            int corruption = manager.getCorruption(player.getUuid());
            int stage = manager.getStage(player.getUuid());

            LAST_SENT_CORRUPTION.put(player.getUuid(), corruption);

            ServerPlayNetworking.send(player, new CorruptionStagePayload(stage, corruption));
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            CorruptionManager manager = CorruptionManager.get(server);

            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {

                UUID playerId = player.getUuid();

                int corruption = manager.getCorruption(playerId);

                Integer previous = LAST_SENT_CORRUPTION.put(playerId, corruption);

                if (previous == null || previous != corruption) {

                    int stage = manager.getStage(playerId);

                    ServerPlayNetworking.send(player, new CorruptionStagePayload(stage, corruption));
                }
            }
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> LAST_SENT_CORRUPTION.remove(handler.player.getUuid()));
    }
}
