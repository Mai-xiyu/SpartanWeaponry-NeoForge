package org.xiyu.spartanweaponryunofficial.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.xiyu.spartanweaponryunofficial.ModSpartanWeaponry;
import org.xiyu.spartanweaponryunofficial.client.renderer.entity.ModelLayers;
import org.xiyu.spartanweaponryunofficial.init.ModItems;
import org.xiyu.spartanweaponryunofficial.item.QuiverBaseItem;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import java.util.function.Function;

public class CurioRenderer {
    public static void register() {
        ICurioRenderer.register(ModItems.SMALL_ARROW_QUIVER.get(), () -> new Renderer("arrow_small", ModelLayers.SMALL_ARROW_QUIVER, SmallArrowQuiverModel::new));
        ICurioRenderer.register(ModItems.MEDIUM_ARROW_QUIVER.get(), () -> new Renderer("arrow_medium", ModelLayers.MEDIUM_ARROW_QUIVER, MediumArrowQuiverModel::new));
        ICurioRenderer.register(ModItems.LARGE_ARROW_QUIVER.get(), () -> new Renderer("arrow_large", ModelLayers.LARGE_ARROW_QUIVER, LargeArrowQuiverModel::new));
        ICurioRenderer.register(ModItems.HUGE_ARROW_QUIVER.get(), () -> new Renderer("arrow_huge", ModelLayers.LARGE_ARROW_QUIVER, LargeArrowQuiverModel::new));
        ICurioRenderer.register(ModItems.SMALL_BOLT_QUIVER.get(), () -> new Renderer("bolt_small", ModelLayers.SMALL_BOLT_QUIVER, SmallBoltQuiverModel::new));
        ICurioRenderer.register(ModItems.MEDIUM_BOLT_QUIVER.get(), () -> new Renderer("bolt_medium", ModelLayers.MEDIUM_BOLT_QUIVER, MediumBoltQuiverModel::new));
        ICurioRenderer.register(ModItems.LARGE_BOLT_QUIVER.get(), () -> new Renderer("bolt_large", ModelLayers.LARGE_BOLT_QUIVER, LargeBoltQuiverModel::new));
        ICurioRenderer.register(ModItems.HUGE_BOLT_QUIVER.get(), () -> new Renderer("bolt_huge", ModelLayers.LARGE_BOLT_QUIVER, LargeBoltQuiverModel::new));
    }

    private static class Renderer implements ICurioRenderer {
        private final Identifier texture;
        private final ModelLayerLocation layer;
        private final Function<ModelPart, QuiverModelBase> factory;
        private EntityRendererProvider.Context lastContext;
        private QuiverModelBase model;

        private Renderer(String texture, ModelLayerLocation layer, Function<ModelPart, QuiverModelBase> factory) {
            this.texture = Identifier.fromNamespaceAndPath(ModSpartanWeaponry.ID, "textures/model/quiver_" + texture + ".png");
            this.layer = layer;
            this.factory = factory;
        }

        @Override
        public <S extends LivingEntityRenderState, M extends EntityModel<? super S>> void render(
                ItemStack stack, SlotContext slot, PoseStack poses, SubmitNodeCollector collector, int light,
                S state, RenderLayerParent<S, M> parent, EntityRendererProvider.Context context, float yRot, float xRot) {
            // Renderer contexts are replaced on reload; never retain baked models from an old model set.
            if (lastContext != context) {
                model = factory.apply(context.bakeLayer(layer));
                lastContext = context;
            }
            QuiverModelBase.RenderState quiverState = new QuiverModelBase.RenderState();
            quiverState.ammo = stack.getItem() instanceof QuiverBaseItem quiver ? quiver.getAmmoCount(stack) : 0;
            poses.pushPose();
            ICurioRenderer.translateIfSneaking(poses, slot.entity());
            ICurioRenderer.rotateIfSneaking(poses, slot.entity());
            collector.submitModel(model, quiverState, poses, texture, light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
            poses.popPose();
        }
    }
}
