package com.zacmods.powerboats.neoforge;

import com.zacmods.powerboats.PowerBoats;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.tooltip.TooltipAppender;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.RegisterTooltipAppendersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * NeoForge entry point. NeoForge only accepts new game objects during its RegisterEvent, which
 * fires once per registry in vanilla order (sounds, then entity types, then items, ...).
 */
@Mod(PowerBoats.MOD_ID)
public class PowerBoatsNeoForge {
	public PowerBoatsNeoForge(IEventBus modBus) {
		modBus.addListener(PowerBoatsNeoForge::register);
		modBus.addListener(PowerBoatsNeoForge::commonSetup);
		modBus.addListener(PowerBoatsNeoForge::addToVanillaTab);
		modBus.addListener(PowerBoatsNeoForge::registerTooltips);
		NeoForge.EVENT_BUS.addListener(PowerBoatsNeoForge::onRightClickItem);
		PowerBoats.logLoaded("NeoForge");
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
			PowerBoats.items().forEach(event::accept);
		}
	}

	private static void registerTooltips(RegisterTooltipAppendersEvent event) {
		event.registerComponentAppenderAfterAll(PowerBoats.STORED_FUEL, TooltipAppender.createComponentAppender(PowerBoats.STORED_FUEL));
	}

	private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		InteractionResult result = PowerBoats.onUseItem(event.getEntity(), event.getHand());
		if (result != null) {
			event.setCancellationResult(result);
			event.setCanceled(true);
		}
	}
}
