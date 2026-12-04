package me.chaos.blaubles.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import me.chaos.blaubles.api.blaubles;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import me.chaos.blaubles.networking.ServerboundOpenblaublesInvPacket;

public class blaublesButton extends AbstractButton {

    private static final Component TEXT_NORMAL = Component.translatable("button.blaubles.normal");
    private static final Component TEXT_blaubles = Component.translatable("button.blaubles.blaubles");

    private final AbstractContainerScreen<?> parent;

    public blaublesButton(AbstractContainerScreen<?> parent, int pX, int pY, boolean isBauble) {
        super(pX + parent.width, pY + parent.height, 10, 10, isBauble ? TEXT_NORMAL : TEXT_blaubles );
        this.parent = parent;
    }

	@Override
	public void onPress(InputWithModifiers input) {
		if(parent instanceof ExpandedInventoryScreen) {
			Minecraft.getInstance().setScreenAndShow(new InventoryScreen(Minecraft.getInstance().player));
		} else {
			ClientPlayNetworking.send(new ServerboundOpenblaublesInvPacket());
		}
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int i, int i1, float v) {
		if (this.visible) {
			graphics.pose().pushMatrix();
			if (isHovered()) {
				graphics.blit(RenderPipelines.GUI_TEXTURED, blaubles.Textures.UI_blaubles_BUTTON, getX(), getY(), 10, 0, 10, 10, 20, 10);
				graphics.centeredText(Minecraft.getInstance().font, getMessage(), getX() + 5, getY() + getHeight(), 0xFFFFFF);
			} else {
				graphics.blit(RenderPipelines.GUI_TEXTURED,blaubles.Textures.UI_blaubles_BUTTON, getX(), getY(), 0, 0, 10, 10, 20, 10);
			}
			graphics.pose().popMatrix();
		}
	}

	@Override
    protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput) {
        this.defaultButtonNarrationText(pNarrationElementOutput);
    }
}