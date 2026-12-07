/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 *  software.bernie.geckolib.cache.object.BakedGeoModel
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoEntityRenderer
 */
package com.swampwanderer.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.swampwanderer.client.ForgottenSwampWandererModel;
import com.swampwanderer.entity.ForgottenSwampWandererEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class ForgottenSwampWandererRenderer
extends GeoEntityRenderer<ForgottenSwampWandererEntity> {
    public ForgottenSwampWandererRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, (GeoModel)new ForgottenSwampWandererModel());
        this.shadowRadius = 0.9f;
    }

    public RenderType getRenderType(ForgottenSwampWandererEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull((ResourceLocation)texture);
    }

    @Override
    protected float getDeathMaxRotation(ForgottenSwampWandererEntity animatable) {
        return 0.0f;
    }

    protected void applyRotations(ForgottenSwampWandererEntity animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick, float nativeScale) {
        int savedHurtTime = animatable.hurtTime;
        animatable.hurtTime = 0;
        super.applyRotations(animatable, poseStack, ageInTicks, rotationYaw, partialTick, nativeScale);
        animatable.hurtTime = savedHurtTime;
    }

    public void preRender(PoseStack poseStack, ForgottenSwampWandererEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, int colour) {
        boolean transitioning = "phase2_transition".equals(animatable.getActiveAnim());
        if (transitioning) {
            // Let phase2_transition keyframe scales handle rib-to-hand dagger draw smoothly
            model.getBone("dagger_rose").ifPresent(b -> b.setHidden(false));
            model.getBone("dagger_amber").ifPresent(b -> b.setHidden(false));
            model.getBone("hand_dagger_rose").ifPresent(b -> b.setHidden(false));
            model.getBone("hand_dagger_amber").ifPresent(b -> b.setHidden(false));
        } else {
            boolean p2 = animatable.isPhase2();
            model.getBone("dagger_rose").ifPresent(b -> b.setHidden(p2));
            model.getBone("dagger_amber").ifPresent(b -> b.setHidden(p2));
            model.getBone("hand_dagger_rose").ifPresent(b -> b.setHidden(!p2));
            model.getBone("hand_dagger_amber").ifPresent(b -> b.setHidden(!p2));
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, colour);
    }
}

