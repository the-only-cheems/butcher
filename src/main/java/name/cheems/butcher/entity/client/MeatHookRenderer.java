
package name.cheems.butcher.entity.client;

import name.cheems.butcher.entity.MeatHookEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class MeatHookRenderer extends EntityRenderer<MeatHookEntity> {

    public MeatHookRenderer(EntityRendererFactory.Context context) {
        super(context);
    }

    @Override
    public Identifier getTexture(MeatHookEntity entity) {
        return Identifier.of("butcher", "textures/entity/meat_hook.png");
    }

    @Override
    public void render(MeatHookEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }
}
