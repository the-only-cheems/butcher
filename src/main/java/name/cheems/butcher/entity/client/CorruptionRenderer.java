package name.cheems.butcher.entity.client;

import name.cheems.butcher.entity.client.model.CorruptionModel;
import name.cheems.butcher.entity.CorruptionVisualEntity;

import net.minecraft.client.render.entity.EntityRendererFactory;

import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CorruptionRenderer extends GeoEntityRenderer<CorruptionVisualEntity> {

    public CorruptionRenderer(EntityRendererFactory.Context context) {
        super(context, new CorruptionModel());
        this.shadowRadius = 0.0f;
    }

    @Override
    protected void applyRotations(CorruptionVisualEntity animatable, MatrixStack poseStack, float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        super.applyRotations(animatable, poseStack, ageInTicks, animatable.getYaw(), partialTick, nativeScale);
    }
}