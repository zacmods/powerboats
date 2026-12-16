package com.zacmods.powerboats.neoforge;

import com.zacmods.powerboats.PowerBoats;
import com.zacmods.powerboats.client.PowerBoatsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.RegisterEvent;

/** NeoForge client entry point. Only loaded on the client. */
@Mod(value = PowerBoats.MOD_ID, dist = Dist.CLIENT)
public class PowerBoatsNeoForgeClient {
	public PowerBoatsNeoForgeClient(IEventBus modBus) {
		modBus.addListener((RegisterKeyMappingsEvent event) -> event.register(PowerBoatsClient.CRUISE_KEY));
		modBus.addListener(PowerBoatsNeoForgeClient::registerLayers);
		modBus.addListener(PowerBoatsNeoForgeClient::registerRenderers);
		NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> PowerBoatsClient.onEndClientTick(Minecraft.getInstance()));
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
