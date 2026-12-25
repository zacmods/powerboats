package com.zacmods.powerboats.forge;

import java.util.List;

import com.zacmods.powerboats.PowerBoats;
import com.zacmods.powerboats.StoredFuel;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Forge entry point. Forge only accepts new game objects during its RegisterEvent, which fires
 * once per registry in vanilla order (sounds, then entity types, then items, ...).
 *
 * <p>Forge 55 (1.21.5) uses the older event bus: mod-loading events go on the mod's bus, game
 * events on {@link MinecraftForge#EVENT_BUS}. The stored-fuel tooltip comes from the item itself.
 */
@Mod(PowerBoats.MOD_ID)
public final class PowerBoatsForge {
	public PowerBoatsForge(FMLJavaModLoadingContext context) {
		IEventBus modBus = context.getModEventBus();
		modBus.addListener(PowerBoatsForge::register);
		modBus.addListener(PowerBoatsForge::commonSetup);
		modBus.addListener(PowerBoatsForge::addToVanillaTab);
		MinecraftForge.EVENT_BUS.addListener(PowerBoatsForge::addFuelTooltip);
		MinecraftForge.EVENT_BUS.addListener(PowerBoatsForge::onRightClickItem);

		if (FMLEnvironment.dist == Dist.CLIENT) {
			PowerBoatsForgeClient.init(modBus);
		}
		PowerBoats.logLoaded("Forge");
	}

	private static void register(RegisterEvent event) {
		event.register(Registries.SOUND_EVENT, helper -> PowerBoats.registerSounds(helper::register));
		event.register(Registries.DATA_COMPONENT_TYPE, helper -> PowerBoats.registerDataComponents(helper::register));
		event.register(Registries.ENTITY_TYPE, helper -> PowerBoats.registerEntityTypes(helper::register));
		event.register(Registries.ITEM, helper -> PowerBoats.registerItems(helper::register));
		event.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(PowerBoats.TAB_ID, PowerBoats.setUpTab(CreativeModeTab.builder())
				.displayItems((parameters, output) -> PowerBoats.items().forEach(output::accept))
				.build()));
	}

	/** The dispenser behaviour table isn't thread-safe, so fill it on the main thread. */
	private static void commonSetup(FMLCommonSetupEvent event) {
		event.enqueueWork(PowerBoats::registerDispenserBehaviors);
	}

	private static void addToVanillaTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			for (Item item : PowerBoats.items()) {
				event.accept(item);
			}
		}
	}

	/** Fuel left in a broken boat's item, shown right under the item's name like on Fabric. */
	private static void addFuelTooltip(ItemTooltipEvent event) {
		StoredFuel stored = event.getItemStack().get(PowerBoats.STORED_FUEL);
		if (stored != null) {
			List<Component> lines = event.getToolTip();
			int[] at = {Math.min(1, lines.size())};
			// Forge 1.21.5's tooltip event has no context; the fuel line doesn't need one.
			stored.addToTooltip(Item.TooltipContext.EMPTY, line -> lines.add(at[0]++, line), event.getFlags(), event.getItemStack());
		}
	}

	private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		InteractionResult result = PowerBoats.onUseItem(event.getEntity(), event.getHand());
		if (result != null) {
			event.setCancellationResult(result);
			event.setCanceled(true);
		}
	}
}
