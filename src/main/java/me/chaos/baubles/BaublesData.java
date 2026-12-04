package me.chaos.blaubles;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import me.chaos.blaubles.api.IblaublesHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The raw value stored in the {@code blaubles:blaubles} Fabric data attachment.
 * <p>
 * Fabric only synchronises an attachment when the stored <em>object</em> changes (it compares by identity), so
 * every modification creates a new {@link blaublesData} instance that shares the (live) {@link ItemStack} objects
 * with its predecessor. See {@link blaublesHolderAttachment}.
 */
public final class blaublesData {

	private record Entry(int slot, ItemStack stack) {
		static final Codec<Entry> CODEC = RecordCodecBuilder.create(i -> i.group(
				Codec.intRange(0, IblaublesHolder.INVENTORY_SIZE - 1).fieldOf("slot").forGetter(Entry::slot),
				ItemStack.CODEC.fieldOf("item").forGetter(Entry::stack)
		).apply(i, Entry::new));
	}

	/** Persistent codec: only non-empty slots are written (as slot index + item). */
	public static final Codec<blaublesData> CODEC = Entry.CODEC.listOf().xmap(
			entries -> {
				ItemStack[] stacks = emptyArray();
				for (Entry e : entries)
					stacks[e.slot()] = e.stack();
				return new blaublesData(stacks);
			},
			data -> {
				List<Entry> entries = new ArrayList<>();
				for (int i = 0; i < data.stacks.length; i++)
					if (!data.stacks[i].isEmpty())
						entries.add(new Entry(i, data.stacks[i]));
				return entries;
			});

	/** Network codec used by the attachment sync (empty slots included). */
	public static final StreamCodec<RegistryFriendlyByteBuf, blaublesData> STREAM_CODEC =
			ItemStack.OPTIONAL_STREAM_CODEC.apply(ByteBufCodecs.list(IblaublesHolder.INVENTORY_SIZE)).map(
					list -> {
						ItemStack[] stacks = emptyArray();
						for (int i = 0; i < Math.min(list.size(), stacks.length); i++)
							stacks[i] = list.get(i);
						return new blaublesData(stacks);
					},
					blaublesData::stacksView);

	private final ItemStack[] stacks;

	private blaublesData(ItemStack[] stacks) {
		this.stacks = stacks;
	}

	public static blaublesData empty() {
		return new blaublesData(emptyArray());
	}

	private static ItemStack[] emptyArray() {
		ItemStack[] stacks = new ItemStack[IblaublesHolder.INVENTORY_SIZE];
		java.util.Arrays.fill(stacks, ItemStack.EMPTY);
		return stacks;
	}

	/** Returns the live stack of the slot (never null, may be empty). */
	public ItemStack get(int slot) {
		return stacks[slot];
	}

	/** Returns a new instance sharing all stacks with this one except for the given slot. */
	public blaublesData with(int slot, ItemStack stack) {
		ItemStack[] copy = stacks.clone();
		copy[slot] = stack.isEmpty() ? ItemStack.EMPTY : stack;
		return new blaublesData(copy);
	}

	/** Returns a new, equal instance sharing all stacks with this one. Used to force a re-sync after in-place stack changes. */
	public blaublesData touch() {
		return new blaublesData(stacks.clone());
	}

	public boolean isEmpty() {
		for (ItemStack stack : stacks)
			if (!stack.isEmpty())
				return false;
		return true;
	}

	public ItemStack[] toArray() {
		return stacks.clone();
	}

	private List<ItemStack> stacksView() {
		return Collections.unmodifiableList(java.util.Arrays.asList(stacks));
	}
}
