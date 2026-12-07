/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 *  org.joml.Matrix4f
 */
package com.swampwanderer.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Matrix4f;

public class SimpleProjectileRenderer<T extends Entity>
extends EntityRenderer<T> {
    private static final ResourceLocation WHITE_TEX = ResourceLocation.withDefaultNamespace((String)"textures/misc/white.png");
    private final int r;
    private final int g;
    private final int b;
    private final float scale;

    public SimpleProjectileRenderer(EntityRendererProvider.Context ctx, int rgb, float scale) {
        super(ctx);
        this.r = rgb >> 16 & 0xFF;
        this.g = rgb >> 8 & 0xFF;
        this.b = rgb & 0xFF;
        this.scale = scale;
    }

    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        poseStack.translate(0.0f, this.scale * 0.5f, 0.0f);
        poseStack.scale(this.scale, this.scale, this.scale);
        VertexConsumer vc = buffer.getBuffer(RenderType.entitySolid((ResourceLocation)WHITE_TEX));
        Matrix4f m = poseStack.last().pose();
        float h = 0.5f;
        this.quad(vc, m, -h, -h, -h, h, -h, -h, h, h, -h, -h, h, -h, 0.0f, 0.0f, -1.0f, packedLight);
        this.quad(vc, m, h, -h, h, -h, -h, h, -h, h, h, h, h, h, 0.0f, 0.0f, 1.0f, packedLight);
        this.quad(vc, m, -h, -h, h, -h, -h, -h, -h, h, -h, -h, h, h, -1.0f, 0.0f, 0.0f, packedLight);
        this.quad(vc, m, h, -h, -h, h, -h, h, h, h, h, h, h, -h, 1.0f, 0.0f, 0.0f, packedLight);
        this.quad(vc, m, -h, h, -h, h, h, -h, h, h, h, -h, h, h, 0.0f, 1.0f, 0.0f, packedLight);
        this.quad(vc, m, -h, -h, h, h, -h, h, h, -h, -h, -h, -h, -h, 0.0f, -1.0f, 0.0f, packedLight);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void quad(VertexConsumer vc, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, float nx, float ny, float nz, int light) {
        vc.addVertex(m, x1, y1, z1).setColor(this.r, this.g, this.b, 255).setUv(0.0f, 0.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x2, y2, z2).setColor(this.r, this.g, this.b, 255).setUv(1.0f, 0.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x3, y3, z3).setColor(this.r, this.g, this.b, 255).setUv(1.0f, 1.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
        vc.addVertex(m, x4, y4, z4).setColor(this.r, this.g, this.b, 255).setUv(0.0f, 1.0f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(nx, ny, nz);
    }

    public ResourceLocation getTextureLocation(T entity) {
        return WHITE_TEX;
    }
}

