
package name.cheems.butcher.entity.client;

import name.cheems.butcher.entity.MeatHookEntity;
import name.cheems.butcher.item.ModItems;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class MeatHookRenderer extends EntityRenderer<MeatHookEntity> {

    private final ItemRenderer itemRenderer;

    public MeatHookRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(MeatHookEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();

        matrices.multiply(net.minecraft.util.math.RotationAxis.POSITIVE_Y.rotationDegrees(yaw));

        matrices.scale(0.8F, 0.8F, 0.8F);

        itemRenderer.renderItem(new ItemStack(ModItems.MEAT_HOOK), ModelTransformationMode.GROUND, light, OverlayTexture.DEFAULT_UV, matrices, vertexConsumers, entity.getWorld(), entity.getId());

        matrices.pop();

        renderChain(entity, tickDelta, matrices, vertexConsumers);

        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    @Override
    public Identifier getTexture(MeatHookEntity entity) {
        return Identifier.of("butcher", "textures/entity/meat_hook.png");
    }

    private void renderChain(MeatHookEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers){
        if (!(entity.getOwner() instanceof PlayerEntity player)){
            return;
        }

        Vec3d hookPos = entity.getLerpedPos(tickDelta);
        Vec3d playerPos = player.getLerpedPos(tickDelta).add(0, player.getStandingEyeHeight() * 0.7, 0);
        Vec3d start = playerPos.subtract(hookPos);

        Vec3d end = Vec3d.ZERO;

        VertexConsumer vertexConsumer = vertexConsumers.getBuffer(RenderLayer.getLines());

        MatrixStack.Entry entry = matrices.peek();

        vertexConsumer.vertex(entry, (float) start.x, (float) start.y, (float) start.z)
                .color(65, 55, 45, 255).normal(entry, 0, 1, 0);

        vertexConsumer.vertex(entry, (float) end.x, (float) end.y, (float) end.z)
                .color(65, 55, 45, 255).normal(entry, 0, 1, 0);
    }
}
