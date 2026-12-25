package com.zacmods.powerboats;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Fuel carried by a powerboat item after the boat was broken, so placing it again gives the
 * fuel back. Shown on the item's tooltip.
 *
 * <p>1.20.2 has no item data components, so this is kept in the item's NBT under
 * {@code PowerboatFuel} ({@code {fuel, tank}}).
 *
 * @param fuel fuel left, in furnace burn ticks
 * @param tank the boat's tank size, for the percentage on the tooltip
 */
public record StoredFuel(int fuel, int tank) {
	private static final String TAG = "PowerboatFuel";

	/** The fuel stored on an item, or null if it has none. */
	public static StoredFuel get(ItemStack stack) {
		CompoundTag tag = stack.getTag();
		if (tag == null || !tag.contains(TAG, Tag.TAG_COMPOUND)) {
			return null;
		}
		CompoundTag fuel = tag.getCompound(TAG);
		return new StoredFuel(fuel.getInt("fuel"), fuel.getInt("tank"));
	}

	/** Stores this fuel on an item. */
	public void set(ItemStack stack) {
		CompoundTag fuel = new CompoundTag();
		fuel.putInt("fuel", this.fuel);
		fuel.putInt("tank", this.tank);
		stack.getOrCreateTag().put(TAG, fuel);
	}

	public int percent() {
		return this.tank <= 0 ? 0 : Math.round(100.0F * this.fuel / this.tank);
	}

	public void addToTooltip(Consumer<Component> tooltip) {
		int percent = this.percent();
		ChatFormatting color = percent <= 20 ? ChatFormatting.RED : percent <= 50 ? ChatFormatting.YELLOW : ChatFormatting.GREEN;
		tooltip.accept(Component.translatable("tooltip.powerboats.fuel", percent).withStyle(color));
	}
}
