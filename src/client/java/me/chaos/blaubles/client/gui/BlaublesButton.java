package me.chaos.blaubles.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import me.chaos.blaubles.api.Blaubles;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import me.chaos.blaubles.networking.ServerboundOpenBlaublesInvPacket;

public class BlaublesButton extends AbstractButton {

    private static final Component TEXT_NORMAL = Component.translatable("button.blaubles.normal");
    private static final Component TEXT_BLAUBLES = Component.translatable("button.blaubles.blaubles");

    private final AbstractContainerScreen<?> parent;
    private final int offsetX;
    private final int offsetY;

    /** {@code pX}/{@code pY} are relative to the top left corner of the inventory panel, not the window. */
    public BlaublesButton(AbstractContainerScreen<?> parent, int pX, int pY, boolean isBlauble) {
        super(parent.leftPos + pX, parent.topPos + pY, 10, 10, isBlauble ? TEXT_NORMAL : TEXT_BLAUBLES);
        this.parent = parent;
        this.offsetX = pX;
        this.offsetY = pY;
    }

	@Override
	public void onPress(InputWithModifiers input) {
		if (parent instanceof ExpandedInventoryScreen)
			switchToNormalInventory();
		else
			ClientPlayNetworking.send(new ServerboundOpenBlaublesInvPacket());
	}

	/** Leaves the Blaubles inventory for the vanilla one (the creative "Inventory" tab when in creative mode). */
	private static void switchToNormalInventory() {
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null)
			return;

		// Tell the server the Blaubles menu is closed, like pressing Esc would. The screen is replaced directly instead of
		// being closed first, so there is no frame without a screen in between.
		player.connection.send(new ServerboundContainerClosePacket(player.containerMenu.containerId));
		player.containerMenu = player.inventoryMenu;

		if (player.hasInfiniteMaterials()) {
			CreativeModeInventoryScreen screen = new CreativeModeInventoryScreen(player, player.connection.enabledFeatures(),
					minecraft.options.operatorItemsTab().get());
			minecraft.gui.setScreen(screen);
			// Otherwise the creative screen opens on whichever item tab was last used.
			CreativeModeTabs.allTabs().stream()
					.filter(tab -> tab.getType() == CreativeModeTab.Type.INVENTORY)
					.findFirst()
					.ifPresent(screen::setSelectedTab);
		} else {
			InventoryScreen screen = new InventoryScreen(player);
			// InventoryScreen only stores the mouse position after drawing the player, so its first frame would make the
			// player model look at the top left corner. Hand it the current position so the model keeps facing the cursor.
			screen.xMouse = (float) minecraft.mouseHandler.getScaledXPos(minecraft.getWindow());
			screen.yMouse = (float) minecraft.mouseHandler.getScaledYPos(minecraft.getWindow());
			minecraft.gui.setScreen(screen);
		}
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int i, int i1, float v) {
		if (this.visible) {
			// The panel moves when the recipe book is opened or closed, so follow it.
			setPosition(parent.leftPos + offsetX, parent.topPos + offsetY);
			graphics.pose().pushMatrix();
			if (isHovered()) {
				graphics.blit(RenderPipelines.GUI_TEXTURED, Blaubles.Textures.UI_BLAUBLES_BUTTON, getX(), getY(), 10, 0, 10, 10, 20, 10);
				graphics.centeredText(Minecraft.getInstance().font, getMessage(), getX() + 5, getY() + getHeight(), 0xFFFFFFFF);
			} else {
				graphics.blit(RenderPipelines.GUI_TEXTURED,Blaubles.Textures.UI_BLAUBLES_BUTTON, getX(), getY(), 0, 0, 10, 10, 20, 10);
			}
			graphics.pose().popMatrix();
		}
	}

	@Override
    protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput) {
        this.defaultButtonNarrationText(pNarrationElementOutput);
    }
}