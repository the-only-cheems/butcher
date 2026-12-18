
package name.cheems.butcher.entity.client;

import name.cheems.butcher.client.model.TestGeoModel;
import name.cheems.butcher.entity.TestGeoEntity;

import net.minecraft.client.render.entity.EntityRendererFactory;

import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class TestGeoRenderer extends GeoEntityRenderer<TestGeoEntity> {

    public TestGeoRenderer(EntityRendererFactory.Context context) {
        super(context, new TestGeoModel());
    }
}
