/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  software.bernie.geckolib.animatable.GeoAnimatable
 *  software.bernie.geckolib.animation.AnimationState
 *  software.bernie.geckolib.cache.object.GeoBone
 *  software.bernie.geckolib.model.DefaultedEntityGeoModel
 */
package com.swampwanderer.client;

import com.swampwanderer.entity.ForgottenSwampWandererEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class ForgottenSwampWandererModel
extends DefaultedEntityGeoModel<ForgottenSwampWandererEntity> {
    public ForgottenSwampWandererModel() {
        super(ResourceLocation.fromNamespaceAndPath((String)"swampwanderer", (String)"forgotten_swamp_wanderer"));
    }

    public void setCustomAnimations(ForgottenSwampWandererEntity entity, long instanceId, AnimationState<ForgottenSwampWandererEntity> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);
        if (entity.isDeadOrDying()) {
            return;
        }
        float netHeadYaw = Mth.clamp((float)Mth.wrapDegrees((float)(entity.yHeadRot - entity.yBodyRot)), (float)-40.0f, (float)40.0f);
        float headPitch = Mth.clamp((float)Mth.wrapDegrees((float)entity.getXRot()), (float)-25.0f, (float)25.0f);
        entity.smoothedHeadYaw = Mth.rotLerp((float)0.15f, (float)entity.smoothedHeadYaw, (float)netHeadYaw);
        entity.smoothedHeadPitch = Mth.lerp((float)0.15f, (float)entity.smoothedHeadPitch, (float)headPitch);
        float yawRad = entity.smoothedHeadYaw * ((float)Math.PI / 180);
        float pitchRad = -entity.smoothedHeadPitch * ((float)Math.PI / 180);
        boolean hasActiveAnim = !entity.getActiveAnim().isEmpty();
        GeoBone neckHead = this.getAnimationProcessor().getBone("neck_head");
        if (neckHead != null) {
            float headWeight = hasActiveAnim ? 0.35f : 0.75f;
            float pitchWeight = hasActiveAnim ? 0.4f : 1.0f;
            neckHead.setRotY(neckHead.getInitialSnapshot().getRotY() + yawRad * headWeight);
            neckHead.setRotX(neckHead.getInitialSnapshot().getRotX() + pitchRad * pitchWeight);
        }
    }
}

