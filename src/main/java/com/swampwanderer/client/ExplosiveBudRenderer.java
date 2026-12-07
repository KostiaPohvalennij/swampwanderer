package com.swampwanderer.client;

import com.swampwanderer.entity.ExplosiveBudEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ExplosiveBudRenderer extends GeoEntityRenderer<ExplosiveBudEntity> {
    public ExplosiveBudRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new ExplosiveBudModel());
        this.shadowRadius = 0.6f;
    }

    @Override
    public RenderType getRenderType(ExplosiveBudEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
