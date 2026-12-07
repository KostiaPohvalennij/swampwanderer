package com.swampwanderer.client;

import com.swampwanderer.entity.ExplosiveBudEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class ExplosiveBudModel extends DefaultedEntityGeoModel<ExplosiveBudEntity> {
    public ExplosiveBudModel() {
        super(ResourceLocation.fromNamespaceAndPath("swampwanderer", "explosive_bud"));
    }
}
