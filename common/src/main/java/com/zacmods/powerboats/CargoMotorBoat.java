package com.zacmods.powerboats;

import java.util.function.Supplier;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;

/**
 * Cargo motorboat: a single-seat workboat with two chests at the stern that share one
 * 54-slot hold (sneak + right-click to open). Built on the vanilla chest boat.
 */
public class CargoMotorBoat extends ChestBoat implements PowerBoat {
	private static final EntityDataAccessor<Integer> DATA_FUEL = SynchedEntityData.defineId(CargoMotorBoat.class, EntityDataSerializers.INT);

	/** Two chests' worth of slots (a vanilla chest boat has 27). */
	public static final int HOLD_SIZE = 54;

	private final Supplier<Item> dropItem;
	private final BoatSpec spec;
	private final PowerBoatEngine engine;
	private NonNullList<ItemStack> hold;

	public CargoMotorBoat(EntityType<? extends ChestBoat> type, Level level, Supplier<Item> dropItem, BoatSpec spec) {
		super(type, level);
		this.dropItem = dropItem;
		this.spec = spec;
		this.engine = new PowerBoatEngine(this, this);
		this.setFuel(spec.starterFuel());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_FUEL, 0);
	}

	/** The powerboat item, not a wooden boat (on 1.20.6 vanilla picks the drop by wood type). */
	@Override
	public Item getDropItem() {
		return this.dropItem.get();
	}

	@Override
	public BoatSpec spec() {
		return this.spec;
	}

	@Override
	public PowerBoatEngine engine() {
		return this.engine;
	}

	@Override
	public boolean isEngineAuthority() {
		return PowerBoatEngine.isAuthority(this);
	}

	@Override
	public int getFuel() {
		return this.entityData.get(DATA_FUEL);
	}

	@Override
	public void setFuel(int fuel) {
		this.entityData.set(DATA_FUEL, Mth.clamp(fuel, 0, this.spec.tankSize()));
	}

	@Override
	public void tick() {
		this.engine.beforeTick();
		super.tick();
		this.engine.afterTick();
	}

	@Override
	public void setInput(boolean left, boolean right, boolean up, boolean down) {
		super.setInput(left, right, up, down);
		if (this.engine != null) {
			this.engine.setInput(left, right, up, down);
		}
	}

	/** Motorboats have no paddles: hide them and their splashing while the engine has fuel. */
	@Override
	public void setPaddleState(boolean left, boolean right) {
		if (this.engine != null && this.getFuel() > 0) {
			super.setPaddleState(false, false);
		} else {
			super.setPaddleState(left, right);
		}
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		if (this.spec.seats() == 1 && !(passenger instanceof Player)) {
			return false; // mobs must not steal the only seat
		}
		return this.getPassengers().size() < this.spec.seats() && !this.isUnderWater();
	}

	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
		return this.engine.dismountLocation(passenger, super.getDismountLocationForPassenger(passenger));
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		InteractionResult refuel = this.engine.tryRefuel(player, hand);
		return refuel != null ? refuel : super.interact(player, hand);
	}

	/** Same as vanilla, but the dropped item keeps the boat's fuel. */
	@Override
	public void destroy(Item dropItem) {
		this.kill();
		if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
			ItemStack stack = new ItemStack(dropItem);
			stack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
			stack.set(PowerBoats.STORED_FUEL, new StoredFuel(this.getFuel(), this.spec.tankSize()));
			this.spawnAtLocation(stack);
		}
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("PowerboatFuel", this.getFuel());
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.setFuel(tag.getInt("PowerboatFuel"));
	}

	// ---- 54-slot hold: replaces the vanilla chest boat's 27-slot inventory ----

	@Override
	public int getContainerSize() {
		return HOLD_SIZE;
	}

	@Override
	public NonNullList<ItemStack> getItemStacks() {
		if (this.hold == null) {
			this.hold = NonNullList.withSize(HOLD_SIZE, ItemStack.EMPTY);
		}
		return this.hold;
	}

	@Override
	public void clearItemStacks() {
		this.hold = NonNullList.withSize(HOLD_SIZE, ItemStack.EMPTY);
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
		if (player.isSpectator()) {
			return null;
		}
		return ChestMenu.sixRows(containerId, inventory, this);
	}
}
