package com.zacmods.powerboats.fabric;

import com.zacmods.powerboats.PowerBoats;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.item.v1.ItemComponentTooltipProviderRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTabs;

/** Fabric entry point. Fabric lets mods register straight into the game's registries. */
public class PowerBoatsFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		PowerBoats.registerSounds((id, value) -> Registry.register(BuiltInRegistries.SOUND_EVENT, id, value));
		PowerBoats.registerDataComponents((id, value) -> Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, value));
		PowerBoats.registerDispenseBehaviorTypes((id, value) -> Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, id, value));
		PowerBoats.registerEntityTypes((id, value) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, id, value));
		PowerBoats.registerItems((id, value) -> Registry.register(BuiltInRegistries.ITEM, id, value));
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, PowerBoats.TAB_ID, PowerBoats.setUpTab(FabricCreativeModeTab.builder())
				.displayItems((parameters, output) -> PowerBoats.items().forEach(output::accept))
				.build());

		ItemComponentTooltipProviderRegistry.addLast(PowerBoats.STORED_FUEL);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(output -> PowerBoats.items().forEach(output::accept));

		UseItemCallback.EVENT.register((player, level, hand) -> {
			InteractionResult result = PowerBoats.onUseItem(player, hand);
			return result != null ? result : InteractionResult.PASS;
		});

		PowerBoats.logLoaded("Fabric");
	}
}
