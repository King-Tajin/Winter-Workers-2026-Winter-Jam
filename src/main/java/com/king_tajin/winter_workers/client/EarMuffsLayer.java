package com.king_tajin.winter_workers.client;

import com.king_tajin.winter_workers.WinterWorkers;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.animal.golem.CopperGolemModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.CopperGolemRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class EarMuffsLayer extends RenderLayer<CopperGolemRenderState, CopperGolemModel> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WinterWorkers.MODID, "textures/entity/copper_golem/winter_worker_ear_muffs.png");

    public EarMuffsLayer(RenderLayerParent<CopperGolemRenderState, CopperGolemModel> renderer) {
        super(renderer);
    }

    @Override
    public void submit(@NonNull PoseStack poseStack, @NonNull SubmitNodeCollector submitNodeCollector, int lightCoords, CopperGolemRenderState state, float yRot, float xRot) {
        if (state.getRenderData(WorkerRenderData.WORKER) == null || state.isInvisible) {
            return;
        }

        CopperGolemModel model = this.getParentModel();
        submitNodeCollector.submitModel(model, state, poseStack, model.renderType(TEXTURE), lightCoords, LivingEntityRenderer.getOverlayCoords(state, 0.0F), state.outlineColor);
    }
}
