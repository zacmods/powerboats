package com.zacmods.powerboats.client;

import java.util.List;
import java.util.function.Supplier;

import com.mojang.blaze3d.platform.InputConstants;
import com.zacmods.powerboats.PowerBoat;
import com.zacmods.powerboats.PowerBoats;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractBoat;

/**
 * Client-side parts shared by every loader: the cruise control key, what it does each tick,
 * and each boat's model, water mask and renderer. The loader versions register these with
 * their own APIs.
 */
public final class PowerBoatsClient {
	/** Cruise control on/off. Defaults to K; can be changed under Options > Controls > Key Binds. */
	public static final KeyMapping CRUISE_KEY =
			new KeyMapping("key.powerboats.cruise", InputConstants.Type.KEYSYM, InputConstants.KEY_K, KeyMapping.Category.MISC);

	private PowerBoatsClient() {
	}

	/** Run at the end of every client tick. */
	public static void onEndClientTick(Minecraft client) {
		while (CRUISE_KEY.consumeClick()) {
			if (client.player != null && client.player.getVehicle() instanceof PowerBoat boat) {
				boat.engine().toggleCruise(client.player);
			}
		}
	}

	/** One boat's model layer, water-mask layer and renderer. {@code id} is the boat's entity type id. */
	public record BoatVisuals(ResourceLocation id, Supplier<EntityType<? extends AbstractBoat>> type, ModelLayerLocation modelLayer, Supplier<LayerDefinition> model,
			ModelLayerLocation maskLayer, Supplier<LayerDefinition> mask) {
		public EntityRendererProvider<AbstractBoat> renderer() {
			return context -> new PowerBoatRenderer(context, this.modelLayer, this.maskLayer);
		}
	}

	/** Call after the entity types are registered. */
	public static List<BoatVisuals> boats() {
		return List.of(
				visuals(() -> PowerBoats.RUNABOUT, "runabout", BoatModels::runabout, BoatModels::runaboutWaterMask),
				visuals(() -> PowerBoats.HYDROPLANE, "hydroplane", BoatModels::hydroplane, BoatModels::hydroplaneWaterMask),
				visuals(() -> PowerBoats.JET_SKI, "jet_ski", BoatModels::jetSki, BoatModels::jetSkiWaterMask),
				visuals(() -> PowerBoats.CARGO_MOTORBOAT, "cargo_motorboat", BoatModels::cargoMotorboat, BoatModels::cargoMotorboatWaterMask));
	}

	private static BoatVisuals visuals(Supplier<EntityType<? extends AbstractBoat>> type, String name, Supplier<LayerDefinition> model, Supplier<LayerDefinition> mask) {
		return new BoatVisuals(PowerBoats.id(name), type,
				new ModelLayerLocation(PowerBoats.id("boat/" + name), "main"), model,
				new ModelLayerLocation(PowerBoats.id("boat/" + name), "water_mask"), mask);
	}
}
