package me.chaos.blaubles;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import me.chaos.blaubles.api.Blaubles;
import me.chaos.blaubles.menu.ExpandedInventoryMenu;

/**
 * All registered objects of blaubles 2. Replaces the NeoForge {@code DeferredRegister}s.
 */
public final class ModRegistry {

	private ModRegistry() { }

	/**
	 * The blaubles inventory of an Avatar (player / mannequin): persistent, synced to the player itself and to all
	 * trackers (needed for rendering blaubles on other players), and copied to the new player entity on death/respawn.
	 */
	public static final AttachmentType<BlaublesData> ATTACHMENT_BLAUBLES = AttachmentRegistry.create(
			Blaubles.ID_ATTACHMENT_BLAUBLES,
			builder -> builder
					.persistent(BlaublesData.CODEC)
					.copyOnDeath()
					.initializer(BlaublesData::empty)
					.syncWith(BlaublesData.STREAM_CODEC, AttachmentSyncPredicate.all()));

	public static final MenuType<ExpandedInventoryMenu> MENU_EXPANDED_INVENTORY = new MenuType<>(ExpandedInventoryMenu::new, FeatureFlags.VANILLA_SET);

	/** Forces class loading and performs all registry registrations. */
	public static void init() {
		Registry.register(BuiltInRegistries.MENU, Blaubles.id("blaubles_inventory"), MENU_EXPANDED_INVENTORY);
		Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Blaubles.id("blauble"), Blaubles.COMPONENT_BLAUBLE);
	}
}
