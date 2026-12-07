package org.xiyu.spartanweaponryunofficial.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.object.projectile.ArrowModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;
import org.xiyu.spartanweaponryunofficial.entity.projectile.BoltEntity;

public class BoltRenderer<T extends BoltEntity> extends EntityRenderer<T, SWArrowRenderState> {
    private final ArrowModel model;

    public BoltRenderer(EntityRendererProvider.Context rendererProvider) {
        super(rendererProvider);
        this.model = new ArrowModel(rendererProvider.bakeLayer(net.minecraft.client.model.geom.ModelLayers.ARROW));
    }

    @Override
    public @NotNull SWArrowRenderState createRenderState() {
        return new SWArrowRenderState();
    }

    @Override
    public void extractRenderState(T entity, SWArrowRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.xRot = entity.getXRot(partialTick);
        state.yRot = entity.getYRot(partialTick);
        state.shake = entity.shakeTime - partialTick;
        state.texture = entity.getTexture();
    }

    protected @NotNull Identifier getTextureLocation(SWArrowRenderState state) {
        return state.texture;
    }

    @Override
    public void submit(SWArrowRenderState state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        poses.pushPose();
        poses.mulPose(Axis.YP.rotationDegrees(state.yRot - 90));
        poses.mulPose(Axis.ZP.rotationDegrees(state.xRot));
        // The native 26.1 arrow mesh has the same UVs and scale as the legacy bolt geometry.
        poses.translate(0.2F, 0, 0);
        collector.submitModel(model, state, poses, getTextureLocation(state), state.lightCoords,
                OverlayTexture.NO_OVERLAY, state.outlineColor, null);
        poses.popPose();
        super.submit(state, poses, collector, camera);
    }
}
