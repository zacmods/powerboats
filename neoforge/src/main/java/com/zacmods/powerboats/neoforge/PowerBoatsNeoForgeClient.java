package com.zacmods.powerboats.neoforge;

import com.zacmods.powerboats.client.PowerBoatsClient;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TickEvent;

/** NeoForge client setup. PowerBoatsNeoForge only calls this on the client. */
public final class PowerBoatsNeoForgeClient {
	private PowerBoatsNeoForgeClient() {
	}

	static void init(IEventBus modBus) {
		modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(PowerBoatsClient.CRUISE_KEY));
		modBus.addListener(PowerBoatsNeoForgeClient::registerLayers);
		modBus.addListener(PowerBoatsNeoForgeClient::registerRenderers);
		NeoForge.EVENT_BUS.addListener(PowerBoatsNeoForgeClient::onClientTick);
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
