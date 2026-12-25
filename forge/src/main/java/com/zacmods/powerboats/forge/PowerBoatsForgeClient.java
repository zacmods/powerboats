package com.zacmods.powerboats.forge;

import com.zacmods.powerboats.client.PowerBoatsClient;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;

/** Forge client setup. Only called on the client, so client classes are never loaded on a server. */
final class PowerBoatsForgeClient {
	private PowerBoatsForgeClient() {
	}

	static void init(BusGroup modBus) {
		RegisterKeyMappingsEvent.getBus(modBus).addListener(event -> event.register(PowerBoatsClient.CRUISE_KEY));
		TickEvent.ClientTickEvent.Post.BUS.addListener(event -> PowerBoatsClient.onEndClientTick(Minecraft.getInstance()));
		EntityRenderersEvent.RegisterLayerDefinitions.getBus(modBus).addListener(PowerBoatsForgeClient::registerLayers);
		EntityRenderersEvent.RegisterRenderers.getBus(modBus).addListener(PowerBoatsForgeClient::registerRenderers);
	}

	private static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
		for (PowerBoatsClient.BoatVisuals boat : PowerBoatsClient.boats()) {
			event.registerLayerDefinition(boat.modelLayer(), boat.model());
			event.registerLayerDefinition(boat.maskLayer(), boat.mask());
		}
	}

	private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		for (PowerBoatsClient.BoatVisuals boat : PowerBoatsClient.boats()) {
			event.registerEntityRenderer(boat.type().get(), boat.renderer());
		}
	}
}
