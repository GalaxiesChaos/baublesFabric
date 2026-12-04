package me.chaos.blaubles.client.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelType;

import java.util.List;
import me.chaos.blaubles.api.BlaubleRenderContext;
import me.chaos.blaubles.api.client.BlaublesClientAPI;
import me.chaos.blaubles.api.client.IBlaubleRenderer;

public class BlaublesRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    private static final float BODY_OFFSET = 0.75F;

    public BlaublesRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> pRenderer) {
        super(pRenderer);
    }

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
		if(state.isInvisible || state.isInvisibleToPlayer)
			return;
		render(poseStack, submitNodeCollector, state);
	}

	@SuppressWarnings("unchecked")
	private <CTX extends BlaubleRenderContext> void render(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, AvatarRenderState state) {
		List<BlaublesClientAPI.RenderEntry> entries = state.getData(BlaublesClientAPI.CONTEXT_BLAUBLES);
		if(entries == null)
			return;
		entries.forEach((entry) -> {
			IBlaubleRenderer<CTX> renderer = (IBlaubleRenderer<CTX>)BlaublesClientAPI.getRenderer(entry.itemId());
			if(renderer == null)
				return;
			CTX context = (CTX)entry.context();

			// Head
			poseStack.pushPose();
			ModelPart head = getParentModel().head;
			translateAndRotate(poseStack, head);
			if(isDebugRendering())
				IBlaubleRenderer.Helper.renderPoseOriginMarker(submitNodeCollector, poseStack);
			renderer.renderHead(poseStack, submitNodeCollector, state, context);
			poseStack.popPose();

			// Body
			poseStack.pushPose();
			ModelPart body = getParentModel().body;
			translateAndRotate(poseStack, body);
			poseStack.translate(0, BODY_OFFSET, 0);
			if(isDebugRendering())
				IBlaubleRenderer.Helper.renderPoseOriginMarker(submitNodeCollector, poseStack);
			renderer.renderBody(poseStack, submitNodeCollector, state, context);
			poseStack.popPose();

			// Arms
			dispatchArm(poseStack, submitNodeCollector, renderer, state, context, HumanoidArm.LEFT);
			dispatchArm(poseStack, submitNodeCollector, renderer, state, context, HumanoidArm.RIGHT);

			// Legs
			dispatchLeg(poseStack, submitNodeCollector, renderer, state, context, IBlaubleRenderer.HumanoidLeg.LEFT);
			dispatchLeg(poseStack, submitNodeCollector, renderer, state, context, IBlaubleRenderer.HumanoidLeg.RIGHT);
		});
	}

    private static final float ARM_Y_OFFSET = IBlaubleRenderer.Helper.pixelToUnit(10);
    private static final float THIN_ARM_X_OFFSET = IBlaubleRenderer.Helper.pixelToUnit(0.5F);
    private static final float THICK_ARM_X_OFFSET = IBlaubleRenderer.Helper.pixelToUnit(1F);

    private <CTX extends BlaubleRenderContext> void dispatchArm(PoseStack pose, SubmitNodeCollector collector, IBlaubleRenderer<CTX> renderer, AvatarRenderState avatarState, CTX context, HumanoidArm arm) {
        ModelPart part = arm == HumanoidArm.RIGHT ? getParentModel().rightArm : getParentModel().leftArm;
        pose.pushPose();
        translateAndRotate(pose, part);
		boolean isThin = avatarState.skin.model() == PlayerModelType.SLIM;
        float xOffset = isThin ? (arm == HumanoidArm.RIGHT ? -THIN_ARM_X_OFFSET : THIN_ARM_X_OFFSET) : (arm == HumanoidArm.RIGHT ? -THICK_ARM_X_OFFSET : THICK_ARM_X_OFFSET);
        pose.translate(xOffset, ARM_Y_OFFSET, 0);
        if(isDebugRendering())
            IBlaubleRenderer.Helper.renderPoseOriginMarker(collector, pose);
        renderer.renderArm(pose, collector, avatarState, context, arm, isThin);
        pose.popPose();
    }

    private static final float LEG_Y_OFFSET = IBlaubleRenderer.Helper.pixelToUnit(12);

    private <CTX extends BlaubleRenderContext> void dispatchLeg(PoseStack pose, SubmitNodeCollector collector, IBlaubleRenderer<CTX> renderer, AvatarRenderState avatarState, CTX context, IBlaubleRenderer.HumanoidLeg leg) {
        ModelPart part = leg == IBlaubleRenderer.HumanoidLeg.RIGHT ? getParentModel().rightLeg : getParentModel().leftLeg;
        pose.pushPose();
        translateAndRotate(pose, part);
        pose.translate(0, LEG_Y_OFFSET, 0);
        if(isDebugRendering())
            IBlaubleRenderer.Helper.renderPoseOriginMarker(collector, pose);
        renderer.renderLeg(pose, collector, avatarState, context, leg);
        pose.popPose();
    }

    private void translateAndRotate(PoseStack pose, ModelPart part) {
        pose.translate(part.x / 16.0F, part.y / 16.0F, part.z / 16.0F);
        if (part.xRot != 0.0F || part.yRot != 0.0F || part.zRot != 0.0F) {
            // Equivalent to the former Quaternionf().rotationZYX(zRot, yRot, xRot)
            pose.rotate(Axis.XP, part.xRot);
            pose.rotate(Axis.YP, part.yRot);
            pose.rotate(Axis.ZP, part.zRot);
        }
    }

    private boolean isDebugRendering() {
        return BlaubleRenderers.renderDebugMode;
    }
}
