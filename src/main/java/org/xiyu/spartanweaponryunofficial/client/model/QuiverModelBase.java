package org.xiyu.spartanweaponryunofficial.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public abstract class QuiverModelBase extends Model<EntityRenderState> {
    protected int arrowsToRender = 0;

    public QuiverModelBase(ModelPart rootModel) {
        super(rootModel, RenderTypes::entityCutout);
    }

//    public abstract void rotate(HumanoidModel<LivingEntity> model);

    public void setArrowsToRender(int arrowsToRender) {
        this.arrowsToRender = arrowsToRender;
    }

    public static class RenderState extends EntityRenderState {
        public int ammo;
    }

    @Override
    public void setupAnim(EntityRenderState state) {
        super.setupAnim(state);
        int ammo = state instanceof RenderState quiver ? quiver.ammo : arrowsToRender;
        for (int i = 1; i <= 5; i++)
            for (int part = 1; part <= 2; part++) {
                String name = "arrow_" + i + "_" + part;
                if (root.hasChild(name)) root.getChild(name).visible = i <= ammo;
            }
    }

    protected abstract void renderArrows(int arrows, PoseStack mStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color);
}
