package com.zacmods.powerboats.forge;

import com.zacmods.powerboats.PowerBoats;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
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
 * <p>Forge 52 (1.21.1) uses the older event bus: mod-loading events go on the mod's bus, game
 * events on {@link MinecraftForge#EVENT_BUS}. The stored-fuel tooltip comes from the item itself.
 */
@Mod(PowerBoats.MOD_ID)
public final class PowerBoatsForge {
	public PowerBoatsForge() {
		// Forge 51 and the first Forge 52 builds can't pass the context to the constructor, so ask for it.
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		modBus.addListener(PowerBoatsForge::register);
		modBus.addListener(PowerBoatsForge::commonSetup);
		modBus.addListener(PowerBoatsForge::addToVanillaTab);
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

	private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
		InteractionResult result = PowerBoats.onUseItem(event.getEntity(), event.getHand());
		if (result != null) {
			event.setCancellationResult(result);
			event.setCanceled(true);
		}
	}
}
