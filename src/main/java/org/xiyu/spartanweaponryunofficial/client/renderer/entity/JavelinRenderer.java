package org.xiyu.spartanweaponryunofficial.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import org.xiyu.spartanweaponryunofficial.entity.projectile.JavelinEntity;

public class JavelinRenderer<T extends JavelinEntity> extends ThrowingWeaponRenderer<T> {
    private float scale = 1.5f;

    public JavelinRenderer(EntityRendererProvider.Context rendererProvider) {
        super(rendererProvider);
    }

    @Override
    protected ItemDisplayContext prepareItemRender(PoseStack matrixStack) {
        // Keep the projectile's size and alignment independent of the dropped item transform.
        matrixStack.translate(0.0f, 4.25f / 16.0f, 0.0f);
        matrixStack.scale(1.125f, 1.125f, 0.5625f);
        return ItemDisplayContext.NONE;
    }

    @Override
    protected void doRenderTransformations(T entity, float partialTicks, PoseStack matrixStack) {
        this.scale = 1.5f;
        matrixStack.scale(this.scale, this.scale, this.scale);
        matrixStack.mulPose(
                Axis.YP.rotationDegrees(
                        Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0f));
        matrixStack.mulPose(
                Axis.ZP.rotationDegrees(
                        Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()) - 45.0f));

        matrixStack.translate(-0.45f, -0.35f, 0.0f);
    }
}
