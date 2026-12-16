package com.zacmods.powerboats.forge;

import com.zacmods.powerboats.client.PowerBoatsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.registries.RegisterEvent;

/** Forge client setup. Only called on the client, so client classes are never loaded on a server. */
final class PowerBoatsForgeClient {
	private PowerBoatsForgeClient() {
	}

	static void init(BusGroup modBus) {
		RegisterKeyMappingsEvent.BUS.addListener(event -> event.register(PowerBoatsClient.CRUISE_KEY));
		TickEvent.ClientTickEvent.Post.BUS.addListener(event -> PowerBoatsClient.onEndClientTick(Minecraft.getInstance()));
		EntityRenderersEvent.RegisterLayerDefinitions.BUS.addListener(PowerBoatsForgeClient::registerLayers);
		RegisterEvent.getBus(modBus).addListener(PowerBoatsForgeClient::registerRenderers);
	}

	private static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		for (PowerBoatsClient.BoatVisuals boat : PowerBoatsClient.boats()) {
			event.registerLayerDefinition(boat.modelLayer(), boat.model());
			event.registerLayerDefinition(boat.maskLayer(), boat.mask());
		}
	}

	/** Since 26.4 entity renderers live in a client registry, keyed by the entity type's id. */
	private static void registerRenderers(RegisterEvent event) {
		event.register(ClientRegistries.ENTITY_RENDERER, helper -> {
			for (PowerBoatsClient.BoatVisuals boat : PowerBoatsClient.boats()) {
				helper.register(boat.id(), boat.renderer());
			}
		});
	}
}
