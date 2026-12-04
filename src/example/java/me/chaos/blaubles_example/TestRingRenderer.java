package me.chaos.blaubles_example;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import me.chaos.blaubles.api.BlaubleRenderContext;
import me.chaos.blaubles.api.BlaubleType;
import me.chaos.blaubles.api.client.IBlaubleRenderer;

/**
 * Renders translucent white boxes as placeholder visuals for the example blaubles.
 */
public class TestRingRenderer implements IBlaubleRenderer<BlaubleRenderContext> {

	/** Packed ARGB: white at 50% alpha. */
	private static final int COLOUR = 0x80FFFFFF;

	@Override
	public void renderHead(PoseStack poseStack, SubmitNodeCollector nodeCollector, AvatarRenderState avatarState, BlaubleRenderContext ctx) {
		if (ctx.blaubleType() == BlaubleType.HEAD) {
			float width = Helper.pixelToUnit(8.5F);
			float downOffset = Helper.pixelToUnit(0.25F);
			poseStack.translate(-width / 2, downOffset, -width / 2);
			nodeCollector.submitCustomGeometry(poseStack, RenderTypes.debugFilledBox(), (pose, consumer) ->
					Helper.drawCuboid(consumer, pose, COLOUR, width, -width, width));
		}
	}

	@Override
	public void renderBody(PoseStack poseStack, SubmitNodeCollector nodeCollector, AvatarRenderState avatarState, BlaubleRenderContext ctx) {
		if (ctx.blaubleType() == BlaubleType.AMULET || ctx.blaubleType() == BlaubleType.BODY) {
			float width = Helper.pixelToUnit(8.5F);
			float depth = Helper.pixelToUnit(4.5F);
			float height = Helper.pixelToUnit(12.5F);
			float downOffset = Helper.pixelToUnit(0.25F);
			poseStack.translate(-width / 2, downOffset, -depth / 2);
			nodeCollector.submitCustomGeometry(poseStack, RenderTypes.debugFilledBox(), (pose, consumer) ->
					Helper.drawCuboid(consumer, pose, COLOUR, width, -height, depth));
		}
	}

	@Override
	public void renderArm(PoseStack pose, SubmitNodeCollector nodeCollector, AvatarRenderState avatarState, BlaubleRenderContext ctx, HumanoidArm arm, boolean isThin) {
		if ((ctx.blaubleType() == BlaubleType.RING_LEFT && arm == HumanoidArm.LEFT) || (ctx.blaubleType() == BlaubleType.RING_RIGHT && arm == HumanoidArm.RIGHT)) {
			renderModelPart(nodeCollector, pose, Helper.pixelToUnit(isThin ? 3.5F : 4.5F));
		}
	}

	@Override
	public void renderLeg(PoseStack pose, SubmitNodeCollector nodeCollector, AvatarRenderState avatarState, BlaubleRenderContext ctx, HumanoidLeg leg) {
		if (ctx.blaubleType() == BlaubleType.BELT) {
			renderModelPart(nodeCollector, pose, Helper.pixelToUnit(4.5F));
		}
	}

	private void renderModelPart(SubmitNodeCollector nodeCollector, PoseStack poseStack, float width) {
		float depth = Helper.pixelToUnit(4.5F);
		float height = Helper.pixelToUnit(12.5F);
		float downOffset = Helper.pixelToUnit(0.25F);
		poseStack.translate(-width / 2, downOffset, -depth / 2);
		nodeCollector.submitCustomGeometry(poseStack, RenderTypes.debugFilledBox(), (pose, consumer) ->
				Helper.drawCuboid(consumer, pose, COLOUR, width, -height, depth));
	}

	@Override
	public BlaubleRenderContext prepareRenderState(ItemStack stack, BlaubleType slot, Avatar avatar, Level level) {
		return BlaubleRenderContext.create(stack, slot);
	}
}
