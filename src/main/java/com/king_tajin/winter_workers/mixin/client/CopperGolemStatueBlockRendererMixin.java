package com.king_tajin.winter_workers.mixin.client;

import com.king_tajin.winter_workers.ModAttachments;
import com.king_tajin.winter_workers.ModBlockStates;
import com.king_tajin.winter_workers.WinterWorkers;
import com.king_tajin.winter_workers.client.StatueEarMuffsModel;
import com.king_tajin.winter_workers.client.WorkerRenderData;
import com.king_tajin.winter_workers.client.WorkerStatueRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.statue.CopperGolemStatueModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.CopperGolemStatueBlockRenderer;
import net.minecraft.client.renderer.blockentity.state.CopperGolemStatueRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.CopperGolemStatueBlock;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(CopperGolemStatueBlockRenderer.class)
public abstract class CopperGolemStatueBlockRendererMixin {
    @Unique
    private static final Identifier winter_workers$EAR_MUFFS = Identifier.fromNamespaceAndPath(WinterWorkers.MODID, "textures/entity/copper_golem/winter_worker_ear_muffs.png");

    @Shadow
    @Final
    private Map<CopperGolemStatueBlock.Pose, CopperGolemStatueModel> models;

    @Unique
    private StatueEarMuffsModel winter_workers$earMuffs;

    @Unique
    private ItemModelResolver winter_workers$itemModelResolver;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void winter_workers$bake(BlockEntityRendererProvider.Context context, CallbackInfo ci) {
        this.winter_workers$earMuffs = new StatueEarMuffsModel(context.entityModelSet().bakeLayer(StatueEarMuffsModel.LAYER));
        this.winter_workers$itemModelResolver = context.itemModelResolver();
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/level/block/entity/CopperGolemStatueBlockEntity;Lnet/minecraft/client/renderer/blockentity/state/CopperGolemStatueRenderState;FLnet/minecraft/world/phys/Vec3;Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V", at = @At("TAIL"))
    private void winter_workers$extractWorker(CopperGolemStatueBlockEntity blockEntity, CopperGolemStatueRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.CrumblingOverlay breakProgress, CallbackInfo ci) {
        boolean worker = blockEntity.getBlockState().getValue(ModBlockStates.WINTER_WORKER);
        ItemStackRenderState tool = null;

        if (worker) {
            tool = new ItemStackRenderState();
            this.winter_workers$itemModelResolver.updateForTopItem(tool, blockEntity.getData(ModAttachments.STATUE_TOOL), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, blockEntity.getLevel(), null, (int) blockEntity.getBlockPos().asLong());
        }

        ((WorkerStatueRenderState) state).winter_workers$setWorker(worker, tool);
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/CopperGolemStatueRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("TAIL"))
    private void winter_workers$submitWorker(CopperGolemStatueRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
        WorkerStatueRenderState workerState = (WorkerStatueRenderState) state;

        if (!workerState.winter_workers$isWorker()) {
            return;
        }

        CopperGolemStatueModel model = this.models.get(state.pose);
        model.setupAnim(Unit.INSTANCE);
        ModelPart root = model.root();
        ModelPart body = root.getChild("body");

        poseStack.pushPose();
        poseStack.mulPose(CopperGolemStatueBlockRenderer.modelTransformation(state.direction));
        root.translateAndRotate(poseStack);
        body.translateAndRotate(poseStack);

        poseStack.pushPose();
        body.getChild("head").translateAndRotate(poseStack);
        switch (state.pose) {
            case SITTING -> poseStack.translate(0.0F, 2.0F / 16.0F, -2.325F / 16.0F);
            case RUNNING -> poseStack.translate(0.0F, -0.1F / 16.0F, 0.0F);
            default -> {
            }
        }
        submitNodeCollector.submitModel(this.winter_workers$earMuffs, Unit.INSTANCE, poseStack, winter_workers$EAR_MUFFS, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        poseStack.popPose();

        ItemStackRenderState tool = workerState.winter_workers$getTool();

        if (tool != null && !tool.isEmpty()) {
            ModelPart arm = body.getChild("right_arm");
            arm.translateAndRotate(poseStack);

            if (arm.hasChild("right_arm_r1")) {
                arm.getChild("right_arm_r1").translateAndRotate(poseStack);
            }

            if (state.pose == CopperGolemStatueBlock.Pose.STAR) {
                poseStack.translate(1.5F / 16.0F, -4.0F / 16.0F, 0.0F);
            }

            poseStack.rotateDegrees(Axis.YP, -90.0F);
            poseStack.translate(0.0F, 0.0F, 0.125F);
            poseStack.rotateDegrees(Axis.XP, -90.0F);
            poseStack.rotateDegrees(Axis.YP, 180.0F);
            poseStack.translate(1.0F / 16.0F, 0.125F, -0.625F);
            poseStack.scale(WorkerRenderData.TOOL_SCALE, WorkerRenderData.TOOL_SCALE, WorkerRenderData.TOOL_SCALE);
            tool.submit(poseStack, submitNodeCollector, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
        }

        poseStack.popPose();
    }
}
