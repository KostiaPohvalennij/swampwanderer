package com.swampwanderer.client;

import com.swampwanderer.item.ForgottenCrownMaskItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class ForgottenCrownMaskRenderer
extends GeoItemRenderer<ForgottenCrownMaskItem> {
    public ForgottenCrownMaskRenderer() {
        super(new DefaultedItemGeoModel<>(ResourceLocation.fromNamespaceAndPath("swampwanderer", "forgotten_crown_mask")));
    }
}
