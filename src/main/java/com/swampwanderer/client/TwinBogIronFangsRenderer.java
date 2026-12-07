/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.DefaultedItemGeoModel
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoItemRenderer
 */
package com.swampwanderer.client;

import com.swampwanderer.item.TwinBogIronFangsItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class TwinBogIronFangsRenderer
extends GeoItemRenderer<TwinBogIronFangsItem> {
    public TwinBogIronFangsRenderer() {
        super((GeoModel)new DefaultedItemGeoModel(ResourceLocation.fromNamespaceAndPath((String)"swampwanderer", (String)"twin_bog_iron_fangs")));
    }
}
