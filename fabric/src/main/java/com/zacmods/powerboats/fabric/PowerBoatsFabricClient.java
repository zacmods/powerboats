package com.zacmods.powerboats.fabric;

import com.zacmods.powerboats.client.PowerBoatRenderer;
import com.zacmods.powerboats.client.PowerBoatsClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;

/** Fabric client entry point. */
public class PowerBoatsFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		KeyMappingHelper.registerKeyMapping(PowerBoatsClient.CRUISE_KEY);
		ClientTickEvents.END_CLIENT_TICK.register(PowerBoatsClient::onEndClientTick);

		for (PowerBoatsClient.BoatVisuals boat : PowerBoatsClient.boats()) {
			ModelLayerRegistry.registerModelLayer(boat.modelLayer(), boat.model()::get);
			ModelLayerRegistry.registerModelLayer(boat.maskLayer(), boat.mask()::get);
			EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, boat.type().get(),
					context -> new PowerBoatRenderer(context, boat.modelLayer(), boat.maskLayer()));
		}
	}
}
