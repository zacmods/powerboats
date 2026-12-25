package com.zacmods.powerboats;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A powerboat item. Placing it works like a vanilla boat. If the item carried fuel from a broken
 * boat, the placed boat gets that fuel instead of a new boat's starter fuel.
 *
 * <p>On 1.20.6 the vanilla boat item can only place vanilla boats (it picks a wood type, not an
 * entity type), so this item does the placing itself, with the same checks.
 */
public class PowerBoatItem extends Item {
	private final EntityType<? extends Boat> boatType;

	public PowerBoatItem(EntityType<? extends Boat> boatType, Properties properties) {
		super(properties);
		this.boatType = boatType;
	}

	public EntityType<? extends Boat> boatType() {
		return this.boatType;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
		if (hit.getType() != HitResult.Type.BLOCK) {
			return InteractionResultHolder.pass(stack);
		}

		// Don't place a boat while looking through something the player is standing in, such as another boat.
		Vec3 view = player.getViewVector(1.0F);
		List<Entity> nearby = level.getEntities(player, player.getBoundingBox().expandTowards(view.scale(5.0)).inflate(1.0),
				EntitySelector.NO_SPECTATORS.and(Entity::isPickable));
		Vec3 eye = player.getEyePosition();
		for (Entity entity : nearby) {
			if (entity.getBoundingBox().inflate(entity.getPickRadius()).contains(eye)) {
				return InteractionResultHolder.pass(stack);
			}
		}

		Boat boat = this.boatType.create(level);
		if (boat == null) {
			return InteractionResultHolder.fail(stack);
		}
		Vec3 at = hit.getLocation();
		boat.setPos(at.x, at.y, at.z);
		boat.setYRot(player.getYRot());
		if (!level.noCollision(boat, boat.getBoundingBox())) {
			return InteractionResultHolder.fail(stack);
		}

		if (level instanceof ServerLevel serverLevel) {
			prepare(boat, serverLevel, stack, player);
			serverLevel.addFreshEntity(boat);
			serverLevel.gameEvent(player, GameEvent.ENTITY_PLACE, at);
			stack.consume(1, player);
		}
		player.awardStat(Stats.ITEM_USED.get(this));
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}

	/** Copies the item's custom name and entity data onto a new boat, and any fuel the item carried. */
	static void prepare(Boat boat, ServerLevel level, ItemStack stack, Player player) {
		EntityType.<Boat>createDefaultStackConfig(level, stack, player).accept(boat);
		StoredFuel stored = stack.get(PowerBoats.STORED_FUEL);
		if (stored != null && boat instanceof PowerBoat powerBoat) {
			powerBoat.setFuel(stored.fuel());
		}
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		StoredFuel stored = stack.get(PowerBoats.STORED_FUEL);
		if (stored != null) {
			stored.addToTooltip(tooltip::add);
		}
	}
}
