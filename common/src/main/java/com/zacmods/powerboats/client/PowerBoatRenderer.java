package com.zacmods.powerboats.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.AbstractBoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/**
 * Same as the vanilla boat renderer, except that the water mask (the invisible shape that stops
 * water rendering inside the boat) is the boat's own, shaped to its cockpit, instead of the
 * vanilla rowboat's.
 *
 * <p>1.21.4 draws straight into render buffers; the submit step came in 1.21.9.
 */
public class PowerBoatRenderer extends AbstractBoatRenderer {
	private final ResourceLocation texture;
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
		this.waterMask = new Model.Simple(context.bakeLayer(maskLayer), t -> RenderType.waterMask());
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
	protected void renderTypeAdditions(BoatRenderState state, PoseStack poseStack, MultiBufferSource buffers, int light) {
		if (!state.isUnderWater) {
			this.waterMask.renderToBuffer(poseStack, buffers.getBuffer(this.waterMask.renderType(this.texture)), light, OverlayTexture.NO_OVERLAY);
		}
	}
}
