/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoItemRenderer
 */
package com.swampwanderer.client;

import com.swampwanderer.item.TwinBogIronFangsOffhandItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class TwinBogIronFangsOffhandRenderer
extends GeoItemRenderer<TwinBogIronFangsOffhandItem> {
    private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath((String)"swampwanderer", (String)"geo/item/twin_bog_iron_fangs_offhand.geo.json");
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"swampwanderer", (String)"textures/item/twin_bog_iron_fangs.png");
    private static final ResourceLocation ANIM = ResourceLocation.fromNamespaceAndPath((String)"swampwanderer", (String)"animations/item/twin_bog_iron_fangs.animation.json");

    public TwinBogIronFangsOffhandRenderer() {
        super((GeoModel)new GeoModel<TwinBogIronFangsOffhandItem>(){

            public ResourceLocation getModelResource(TwinBogIronFangsOffhandItem animatable) {
                return MODEL;
            }

            public ResourceLocation getTextureResource(TwinBogIronFangsOffhandItem animatable) {
                return TEXTURE;
            }

            public ResourceLocation getAnimationResource(TwinBogIronFangsOffhandItem animatable) {
                return ANIM;
            }
        });
    }
}

