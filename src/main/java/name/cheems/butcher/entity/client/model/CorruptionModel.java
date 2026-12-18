package name.cheems.butcher.entity.client.model;

import name.cheems.butcher.Butcher;
import name.cheems.butcher.entity.CorruptionVisualEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

import java.util.UUID;

public class CorruptionModel extends GeoModel<CorruptionVisualEntity> {

    private static final Identifier WIDE_MODEL = Identifier.of(Butcher.MOD_ID,"geo/entity/corruption.geo.json");

    private static final Identifier SLIM_MODEL = Identifier.of(Butcher.MOD_ID,"geo/entity/corruption_slim.geo.json");

    private static final Identifier ANIMATION = Identifier.of(Butcher.MOD_ID,"animations/entity/corruption.animation.json");

    private SkinTextures getSkin(CorruptionVisualEntity entity){
        UUID owner = entity.getOwnerUuid();

        if(owner == null){
            return null;
        }

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.getNetworkHandler() != null){
            PlayerListEntry entry = client.getNetworkHandler().getPlayerListEntry(owner);

            if (entry != null){
                return entry.getSkinTextures();
            }
        }

        return null;
    }

    @Override
    public Identifier getModelResource(CorruptionVisualEntity entity){
        SkinTextures skin = getSkin(entity);

        if (skin != null && skin.model() == SkinTextures.Model.SLIM){
            return SLIM_MODEL;
        }

        return WIDE_MODEL;
    }

    @Override
    public Identifier getTextureResource(CorruptionVisualEntity entity){
        SkinTextures skin = getSkin(entity);

        if (skin != null){
            return skin.texture();
        }

        return DefaultSkinHelper.getTexture();
    }

    @Override
    public Identifier getAnimationResource(CorruptionVisualEntity entity){
        return ANIMATION;
    }

    @Override
    public void setCustomAnimations(CorruptionVisualEntity entity, long instanceId, AnimationState<CorruptionVisualEntity> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);
    }
}
