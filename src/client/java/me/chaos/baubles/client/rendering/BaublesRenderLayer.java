package me.chaos.baubles.client.rendering;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.PlayerModelType;

import java.util.List;
import me.chaos.baubles.api.BaubleRenderContext;
import me.chaos.baubles.api.client.BaublesClientAPI;
import me.chaos.baubles.api.client.IBaubleRenderer;

public class BaublesRenderLayer extends RenderLayer<AvatarRenderState, PlayerModel> {

    private static final float BODY_OFFSET = 0.75F;

    public BaublesRenderLayer(RenderLayerParent<AvatarRenderState, PlayerModel> pRenderer) {
        super(pRenderer);
    }

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
		if(state.isInvisible || state.isInvisibleToPlayer)
			return;
		render(poseStack, submitNodeCollector, state);
	}

	@SuppressWarnings("unchecked")
	private <CTX extends BaubleRenderContext> void render(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, AvatarRenderState state) {
		List<BaublesClientAPI.RenderEntry> entries = state.getData(BaublesClientAPI.CONTEXT_BAUBLES);
		if(entries == null)
			return;
		entries.forEach((entry) -> {
			IBaubleRenderer<CTX> renderer = (IBaubleRenderer<CTX>)BaublesClientAPI.getRenderer(entry.itemId());
			if(renderer == null)
				return;
			CTX context = (CTX)entry.context();

			// Head
			poseStack.pushPose();
			ModelPart head = getParentModel().head;
			translateAndRotate(poseStack, head);
			if(isDebugRendering())
				IBaubleRenderer.Helper.renderPoseOriginMarker(submitNodeCollector, poseStack);
			renderer.renderHead(poseStack, submitNodeCollector, state, context);
			poseStack.popPose();

			// Body
			poseStack.pushPose();
			ModelPart body = getParentModel().body;
			translateAndRotate(poseStack, body);
			poseStack.translate(0, BODY_OFFSET, 0);
			if(isDebugRendering())
				IBaubleRenderer.Helper.renderPoseOriginMarker(submitNodeCollector, poseStack);
			renderer.renderBody(poseStack, submitNodeCollector, state, context);
			poseStack.popPose();

			// Arms
			dispatchArm(poseStack, submitNodeCollector, renderer, state, context, HumanoidArm.LEFT);
			dispatchArm(poseStack, submitNodeCollector, renderer, state, context, HumanoidArm.RIGHT);

			// Legs
			dispatchLeg(poseStack, submitNodeCollector, renderer, state, context, IBaubleRenderer.HumanoidLeg.LEFT);
			dispatchLeg(poseStack, submitNodeCollector, renderer, state, context, IBaubleRenderer.HumanoidLeg.RIGHT);
		});
	}

    private static final float ARM_Y_OFFSET = IBaubleRenderer.Helper.pixelToUnit(10);
    private static final float THIN_ARM_X_OFFSET = IBaubleRenderer.Helper.pixelToUnit(0.5F);
    private static final float THICK_ARM_X_OFFSET = IBaubleRenderer.Helper.pixelToUnit(1F);

    private <CTX extends BaubleRenderContext> void dispatchArm(PoseStack pose, SubmitNodeCollector collector, IBaubleRenderer<CTX> renderer, AvatarRenderState avatarState, CTX context, HumanoidArm arm) {
        ModelPart part = arm == HumanoidArm.RIGHT ? getParentModel().rightArm : getParentModel().leftArm;
        pose.pushPose();
        translateAndRotate(pose, part);
		boolean isThin = avatarState.skin.model() == PlayerModelType.SLIM;
        float xOffset = isThin ? (arm == HumanoidArm.RIGHT ? -THIN_ARM_X_OFFSET : THIN_ARM_X_OFFSET) : (arm == HumanoidArm.RIGHT ? -THICK_ARM_X_OFFSET : THICK_ARM_X_OFFSET);
        pose.translate(xOffset, ARM_Y_OFFSET, 0);
        if(isDebugRendering())
            IBaubleRenderer.Helper.renderPoseOriginMarker(collector, pose);
        renderer.renderArm(pose, collector, avatarState, context, arm, isThin);
        pose.popPose();
    }

    private static final float LEG_Y_OFFSET = IBaubleRenderer.Helper.pixelToUnit(12);

    private <CTX extends BaubleRenderContext> void dispatchLeg(PoseStack pose, SubmitNodeCollector collector, IBaubleRenderer<CTX> renderer, AvatarRenderState avatarState, CTX context, IBaubleRenderer.HumanoidLeg leg) {
        ModelPart part = leg == IBaubleRenderer.HumanoidLeg.RIGHT ? getParentModel().rightLeg : getParentModel().leftLeg;
        pose.pushPose();
        translateAndRotate(pose, part);
        pose.translate(0, LEG_Y_OFFSET, 0);
        if(isDebugRendering())
            IBaubleRenderer.Helper.renderPoseOriginMarker(collector, pose);
        renderer.renderLeg(pose, collector, avatarState, context, leg);
        pose.popPose();
    }

    /**
     * Moves the pose onto the given body part exactly like vanilla layers (held items, worn skulls) do: first the
     * model root, then the part itself, using the part's own transform so rotations happen in the same order.
     */
    private void translateAndRotate(PoseStack pose, ModelPart part) {
        getParentModel().root().translateAndRotate(pose);
        part.translateAndRotate(pose);
    }

    private boolean isDebugRendering() {
        return BaubleRenderers.renderDebugMode;
    }
}
