package com.swampwanderer.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;

public class ForgottenCrownMaskCurioRenderer
implements ICurioRenderer {
    @Override
    public <T extends LivingEntity, M extends EntityModel<T>> void render(
        ItemStack stack,
        SlotContext slotContext,
        PoseStack poseStack,
        RenderLayerParent<T, M> renderLayerParent,
        MultiBufferSource renderTypeBuffer,
        int light,
        float limbSwing,
        float limbSwingAmount,
        float partialTicks,
        float ageInTicks,
        float netHeadYaw,
        float headPitch
    ) {
        M model = renderLayerParent.getModel();
        if (!(model instanceof HumanoidModel<?> humanoidModel)) {
            return;
        }
        LivingEntity entity = slotContext.entity();
        poseStack.pushPose();
        boolean appliedEpicFight = net.neoforged.fml.ModList.get().isLoaded("epicfight")
            && com.swampwanderer.compat.EpicFightClientCompat.applyEpicFightHeadTransform(entity, poseStack);
        if (!appliedEpicFight) {
            humanoidModel.head.translateAndRotate(poseStack);
        }
        poseStack.translate(0.0, -0.235, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0f));
        poseStack.scale(0.84f, -0.84f, -0.84f);
        Minecraft.getInstance().getItemRenderer().renderStatic(
            stack,
            ItemDisplayContext.HEAD,
            light,
            OverlayTexture.NO_OVERLAY,
            poseStack,
            renderTypeBuffer,
            entity.level(),
            0
        );
        poseStack.popPose();
    }
}
