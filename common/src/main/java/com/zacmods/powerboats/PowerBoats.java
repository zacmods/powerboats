package com.zacmods.powerboats;

import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Everything the mod adds, shared by the loader versions.
 *
 * <p>The game objects are created here, but each loader decides when to register them: NeoForge
 * does it when it fires its registration event. That's why the fields below are filled in by the
 * {@code register*} methods rather than when the class loads. Each loader calls those methods in
 * the order they appear here.
 */
public final class PowerBoats {
	public static final String MOD_ID = "powerboats";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	//                                                    seats  top   grip  turn   rev   tank   use   pitch stern
	public static final BoatSpec RUNABOUT_SPEC = new BoatSpec(2, 1.00, 0.30, 0.00F, 0.30, 16000, 1.0F, 1.00F, 1.3);
	public static final BoatSpec HYDROPLANE_SPEC = new BoatSpec(1, 1.45, 0.12, -0.35F, 0.20, 12000, 1.5F, 1.25F, 1.3);
	public static final BoatSpec JET_SKI_SPEC = new BoatSpec(1, 0.90, 0.55, 0.30F, 0.35, 9600, 0.8F, 1.45F, 0.85);
	public static final BoatSpec CARGO_SPEC = new BoatSpec(1, 0.65, 0.40, -0.20F, 0.40, 24000, 0.7F, 0.75F, 1.7);

	public static SoundEvent ENGINE_SOUND;
	/** Fuel kept on a powerboat item after its boat was broken. */
	public static DataComponentType<StoredFuel> STORED_FUEL;

	public static EntityType<MotorBoat> RUNABOUT;
	public static EntityType<MotorBoat> HYDROPLANE;
	public static EntityType<MotorBoat> JET_SKI;
	public static EntityType<CargoMotorBoat> CARGO_MOTORBOAT;

	public static PowerBoatItem RUNABOUT_ITEM;
	public static PowerBoatItem HYDROPLANE_ITEM;
	public static PowerBoatItem JET_SKI_ITEM;
	public static PowerBoatItem CARGO_MOTORBOAT_ITEM;

	public static final ResourceLocation TAB_ID = id("powerboats");

	/** The entity needs to know its item (what it drops) before the item exists. */
	private static final DelayedItem RUNABOUT_DROP = new DelayedItem();
	private static final DelayedItem HYDROPLANE_DROP = new DelayedItem();
	private static final DelayedItem JET_SKI_DROP = new DelayedItem();
	private static final DelayedItem CARGO_DROP = new DelayedItem();

	private PowerBoats() {
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}

	/** Hands one game object to the loader's registry. */
	@FunctionalInterface
	public interface Registrar<T> {
		void register(ResourceLocation id, T value);
	}

	public static void registerSounds(Registrar<SoundEvent> registrar) {
		ResourceLocation engineId = id("engine");
		ENGINE_SOUND = SoundEvent.createVariableRangeEvent(engineId);
		registrar.register(engineId, ENGINE_SOUND);
	}

	public static void registerDataComponents(Registrar<DataComponentType<?>> registrar) {
		STORED_FUEL = DataComponentType.<StoredFuel>builder().persistent(StoredFuel.CODEC).networkSynchronized(StoredFuel.STREAM_CODEC).build();
		registrar.register(id("stored_fuel"), STORED_FUEL);
	}

	public static void registerEntityTypes(Registrar<EntityType<?>> registrar) {
		RUNABOUT = boatType(registrar, "runabout", item -> (type, level) -> new MotorBoat(type, level, item, RUNABOUT_SPEC), RUNABOUT_DROP, "boat");
		HYDROPLANE = boatType(registrar, "hydroplane", item -> (type, level) -> new MotorBoat(type, level, item, HYDROPLANE_SPEC), HYDROPLANE_DROP, "boat");
		JET_SKI = boatType(registrar, "jet_ski", item -> (type, level) -> new MotorBoat(type, level, item, JET_SKI_SPEC), JET_SKI_DROP, "boat");
		CARGO_MOTORBOAT = boatType(registrar, "cargo_motorboat", item -> (type, level) -> new CargoMotorBoat(type, level, item, CARGO_SPEC), CARGO_DROP, "chest_boat");
	}

	/** Call after {@link #registerEntityTypes}. */
	public static void registerItems(Registrar<Item> registrar) {
		RUNABOUT_ITEM = boatItem(registrar, "runabout", RUNABOUT, RUNABOUT_DROP);
		HYDROPLANE_ITEM = boatItem(registrar, "hydroplane", HYDROPLANE, HYDROPLANE_DROP);
		JET_SKI_ITEM = boatItem(registrar, "jet_ski", JET_SKI, JET_SKI_DROP);
		CARGO_MOTORBOAT_ITEM = boatItem(registrar, "cargo_motorboat", CARGO_MOTORBOAT, CARGO_DROP);
	}

	/** Lets dispensers place the boats. Call after {@link #registerItems}. */
	public static void registerDispenserBehaviors() {
		for (PowerBoatItem item : List.of(RUNABOUT_ITEM, HYDROPLANE_ITEM, JET_SKI_ITEM, CARGO_MOTORBOAT_ITEM)) {
			DispenserBlock.registerBehavior(item, new PowerBoatDispenseBehavior(item.boatType()));
		}
	}

	/** All the boat items, in creative-tab order. Call after {@link #registerItems}. */
	public static List<Item> items() {
		return List.of(RUNABOUT_ITEM, HYDROPLANE_ITEM, JET_SKI_ITEM, CARGO_MOTORBOAT_ITEM);
	}

	/**
	 * Sets the mod's creative tab title and icon. Each loader makes the builder (they differ in
	 * how) and adds the items itself, because plain Minecraft hides the type that receives them.
	 */
	public static CreativeModeTab.Builder setUpTab(CreativeModeTab.Builder builder) {
		return builder
				.title(Component.translatable("itemGroup.powerboats"))
				.icon(() -> new ItemStack(RUNABOUT_ITEM));
	}

	/**
	 * While driving, right-click with fuel in hand to top up the tank without getting out.
	 *
	 * @return the result to stop the click with, or null to let it carry on as normal
	 */
	public static InteractionResult onUseItem(Player player, InteractionHand hand) {
		if (player.getVehicle() instanceof PowerBoat boat && boat.engine() != null) {
			return boat.engine().tryRefuel(player, hand);
		}
		return null;
	}

	public static void logLoaded(String loader) {
		LOGGER.info("Powerboats loaded on {}: runabout, hydroplane, water scooter and cargo motorboat.", loader);
	}

	/**
	 * @param vanillaName the vanilla boat this one saves like. On 1.21.1 the name given to
	 *                    {@code build} is only used to look the entity up in the data fixer, which
	 *                    logs "No data fixer registered" as an error for any modded name. Powerboats
	 *                    save the same data as the vanilla boat (plus fuel), so look that one up.
	 */
	private static <T extends Boat> EntityType<T> boatType(Registrar<EntityType<?>> registrar, String name,
			Function<Supplier<Item>, EntityType.EntityFactory<T>> factory, DelayedItem dropItem, String vanillaName) {
		EntityType<T> type = EntityType.Builder.of(factory.apply(dropItem), MobCategory.MISC)
				.sized(1.375F, 0.5625F)
				.eyeHeight(0.5625F)
				.clientTrackingRange(10)
				.build(ResourceLocation.withDefaultNamespace(vanillaName).toString());
		registrar.register(id(name), type);
		return type;
	}

	private static PowerBoatItem boatItem(Registrar<Item> registrar, String name, EntityType<? extends Boat> type, DelayedItem dropItem) {
		PowerBoatItem item = new PowerBoatItem(type, new Item.Properties().stacksTo(1));
		registrar.register(id(name), item);
		dropItem.item = item;
		return item;
	}

	private static final class DelayedItem implements Supplier<Item> {
		private Item item = Items.AIR;

		@Override
		public Item get() {
			return this.item;
		}
	}
}
