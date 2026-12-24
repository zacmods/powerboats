package com.zacmods.powerboats.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.zacmods.powerboats.PowerBoat;
import com.zacmods.powerboats.PowerBoats;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;

public class PowerBoatsClient implements ClientModInitializer {
	/** Cruise control on/off. Defaults to K; can be changed under Options > Controls > Key Binds. */
	public static final KeyMapping CRUISE_KEY = KeyBindingHelper.registerKeyBinding(
			new KeyMapping("key.powerboats.cruise", InputConstants.Type.KEYSYM, InputConstants.KEY_K, KeyMapping.Category.MISC));

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (CRUISE_KEY.consumeClick()) {
				if (client.player != null && client.player.getVehicle() instanceof PowerBoat boat) {
					boat.engine().toggleCruise(client.player);
				}
			}
		});

		register(PowerBoats.RUNABOUT, "runabout", BoatModels::runabout, BoatModels::runaboutWaterMask);
		register(PowerBoats.HYDROPLANE, "hydroplane", BoatModels::hydroplane, BoatModels::hydroplaneWaterMask);
		register(PowerBoats.JET_SKI, "jet_ski", BoatModels::jetSki, BoatModels::jetSkiWaterMask);
		register(PowerBoats.CARGO_MOTORBOAT, "cargo_motorboat", BoatModels::cargoMotorboat, BoatModels::cargoMotorboatWaterMask);
	}

	/** Registers a boat's model, its own water mask, and the renderer that draws both. */
	private static void register(EntityType<? extends AbstractBoat> type, String name,
			EntityModelLayerRegistry.TexturedModelDataProvider model, EntityModelLayerRegistry.TexturedModelDataProvider mask) {
		ModelLayerLocation modelLayer = new ModelLayerLocation(PowerBoats.id("boat/" + name), "main");
		ModelLayerLocation maskLayer = new ModelLayerLocation(PowerBoats.id("boat/" + name), "water_mask");
		EntityModelLayerRegistry.registerModelLayer(modelLayer, model);
		EntityModelLayerRegistry.registerModelLayer(maskLayer, mask);
		EntityRendererRegistry.register(type, context -> new PowerBoatRenderer(context, modelLayer, maskLayer));
	}
}
