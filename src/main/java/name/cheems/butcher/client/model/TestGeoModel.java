
package name.cheems.butcher.client.model;

import name.cheems.butcher.Butcher;
import name.cheems.butcher.entity.TestGeoEntity;

import net.minecraft.util.Identifier;

import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class TestGeoModel extends DefaultedEntityGeoModel<TestGeoEntity> {

    public TestGeoModel() {
        super(Identifier.of(Butcher.MOD_ID, "test"));
    }
}
