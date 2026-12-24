package com.zacmods.powerboats;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

/**
 * Dispensers place powerboats onto water in front of them, like vanilla boats, and hand over any
 * fuel the item carried. Anywhere else the item is just dropped, as with vanilla boats.
 *
 * <p>On 1.20.1 vanilla's boat dispenser behaviour can only make vanilla boats, so this places them itself.
 */
public final class PowerBoatDispenseBehavior extends DefaultDispenseItemBehavior {
	private final DefaultDispenseItemBehavior dropItem = new DefaultDispenseItemBehavior();
	private final EntityType<? extends Boat> boatType;

	public PowerBoatDispenseBehavior(EntityType<? extends Boat> boatType) {
		this.boatType = boatType;
	}

	@Override
	protected ItemStack execute(BlockSource source, ItemStack stack) {
		Direction facing = source.getBlockState().getValue(DispenserBlock.FACING);
		ServerLevel level = source.getLevel();
		Vec3 centre = new Vec3(source.x(), source.y(), source.z());
		double reach = 0.5625 + this.boatType.getWidth() / 2.0;
		double x = centre.x() + facing.getStepX() * reach;
		double y = centre.y() + facing.getStepY() * 1.125;
		double z = centre.z() + facing.getStepZ() * reach;

		BlockPos front = source.getPos().relative(facing);
		double lift;
		if (level.getFluidState(front).is(FluidTags.WATER)) {
			lift = 1.0;
		} else if (level.getBlockState(front).isAir() && level.getFluidState(front.below()).is(FluidTags.WATER)) {
			lift = 0.0;
		} else {
			return this.dropItem.dispense(source, stack);
		}

		Boat boat = this.boatType.create(level);
		if (boat == null) {
			return this.dropItem.dispense(source, stack);
		}
		boat.setPos(x, y + lift, z);
		boat.setYRot(facing.toYRot());
		PowerBoatItem.prepare(boat, level, stack, null);
		level.addFreshEntity(boat);
		stack.shrink(1);
		return stack;
	}

	@Override
	protected void playSound(BlockSource source) {
		source.getLevel().levelEvent(1000, source.getPos(), 0);
	}
}
