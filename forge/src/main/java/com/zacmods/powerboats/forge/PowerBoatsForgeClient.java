package com.zacmods.powerboats.forge;

import com.zacmods.powerboats.client.PowerBoatsClient;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Forge client setup. Only called on the client, so client classes are never loaded on a server. */
final class PowerBoatsForgeClient {
	private PowerBoatsForgeClient() {
	}

	static void init(IEventBus modBus) {
		modBus.addListener(PowerBoatsForgeClient::registerKeys);
		modBus.addListener(PowerBoatsForgeClient::registerLayers);
		modBus.addListener(PowerBoatsForgeClient::registerRenderers);
		MinecraftForge.EVENT_BUS.addListener(PowerBoatsForgeClient::onClientTick);
	}

	private static void registerKeys(RegisterKeyMappingsEvent event) {
		event.register(PowerBoatsClient.CRUISE_KEY);
	}

	private static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			PowerBoatsClient.onEndClientTick(Minecraft.getInstance());
		}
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
