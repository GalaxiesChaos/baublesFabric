package me.chaos.baubles;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import me.chaos.baubles.api.Baubles;
import me.chaos.baubles.menu.ExpandedInventoryMenu;

/**
 * All registered objects of baubles 2. Replaces the NeoForge {@code DeferredRegister}s.
 */
public final class ModRegistry {

	private ModRegistry() { }

	/**
	 * The baubles inventory of an Avatar (player / mannequin): persistent, synced to the player itself and to all
	 * trackers (needed for rendering baubles on other players), and copied to the new player entity on death/respawn.
	 */
	public static final AttachmentType<BaublesData> ATTACHMENT_BAUBLES = AttachmentRegistry.create(
			Baubles.ID_ATTACHMENT_BAUBLES,
			builder -> builder
					.persistent(BaublesData.CODEC)
					.copyOnDeath()
					.initializer(BaublesData::empty)
					.syncWith(BaublesData.STREAM_CODEC, AttachmentSyncPredicate.all()));

	public static final MenuType<ExpandedInventoryMenu> MENU_EXPANDED_INVENTORY = new MenuType<>(ExpandedInventoryMenu::new, FeatureFlags.VANILLA_SET);

	/** Forces class loading and performs all registry registrations. */
	public static void init() {
		Registry.register(BuiltInRegistries.MENU, Baubles.id("baubles_inventory"), MENU_EXPANDED_INVENTORY);
		Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Baubles.id("bauble"), Baubles.COMPONENT_BAUBLE);
	}
}
