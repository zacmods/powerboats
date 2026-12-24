package com.zacmods.powerboats.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;

/**
 * Same as the vanilla boat renderer, except that the water mask (the invisible shape that stops
 * water rendering inside the boat) is the boat's own, shaped to its cockpit, instead of the
 * vanilla rowboat's.
 *
 * <p>1.21.11 differs from 26.1 here: the base renderer doesn't hold the texture, it asks for a
 * render type instead, and models are submitted with a render type rather than a texture.
 */
public class PowerBoatRenderer extends AbstractBoatRenderer {
	private final Identifier texture;
	private final EntityModel<BoatRenderState> model;
	private final Model.Simple waterMask;

	/**
	 * @param modelLayer the boat model; its id also picks the texture:
	 *                   powerboats:boat/NAME -> assets/powerboats/textures/entity/boat/NAME.png
	 * @param maskLayer  the boat's water mask
	 */
	public PowerBoatRenderer(EntityRendererProvider.Context context, ModelLayerLocation modelLayer, ModelLayerLocation maskLayer) {
		super(context);
		this.texture = modelLayer.model().withPath(p -> "textures/entity/" + p + ".png");
		this.model = new BoatModel(context.bakeLayer(modelLayer));
		this.waterMask = new Model.Simple(context.bakeLayer(maskLayer), t -> RenderTypes.waterMask());
	}

	@Override
	protected EntityModel<BoatRenderState> model() {
		return this.model;
	}

	@Override
	protected RenderType renderType() {
		return this.model.renderType(this.texture);
	}

	@Override
	protected void submitTypeAdditions(BoatRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords) {
		if (!state.isUnderWater) {
			submitNodeCollector.submitModel(this.waterMask, Unit.INSTANCE, poseStack, this.waterMask.renderType(this.texture),
					lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
		}
	}
}
