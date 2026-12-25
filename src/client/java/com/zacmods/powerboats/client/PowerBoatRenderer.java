package com.zacmods.powerboats.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import org.joml.Quaternionf;

/**
 * Draws a powerboat the way vanilla draws boats (same placement, rocking when hit and tilt in
 * bubble columns), with the boat's own model and its own water mask (the invisible shape that
 * stops water rendering inside the boat), shaped to its cockpit.
 *
 * <p>On 1.20.2 the vanilla boat renderer picks its model and texture by wood type, so powerboats
 * need a renderer of their own.
 */
public class PowerBoatRenderer extends EntityRenderer<Boat> {
	private final ResourceLocation texture;
	private final PowerBoatModel model;
	private final ModelPart waterMask;

	/**
	 * @param name       the boat's name; picks the texture assets/powerboats/textures/entity/boat/NAME.png
	 * @param modelLayer the boat model
	 * @param maskLayer  the boat's water mask
	 */
	public PowerBoatRenderer(EntityRendererProvider.Context context, String name, ModelLayerLocation modelLayer, ModelLayerLocation maskLayer) {
		super(context);
		this.shadowRadius = 0.8F;
		this.texture = new ResourceLocation("powerboats", "textures/entity/boat/" + name + ".png");
		this.model = new PowerBoatModel(context.bakeLayer(modelLayer));
		this.waterMask = context.bakeLayer(maskLayer);
	}

	@Override
	public void render(Boat boat, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int light) {
		poseStack.pushPose();
		poseStack.translate(0.0F, 0.375F, 0.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));

		// Rock when hit.
		float hurt = boat.getHurtTime() - partialTicks;
		float damage = Math.max(boat.getDamage() - partialTicks, 0.0F);
		if (hurt > 0.0F) {
			poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * damage / 10.0F * boat.getHurtDir()));
		}
		// Tilt in bubble columns.
		float bubble = boat.getBubbleAngle(partialTicks);
		if (!Mth.equal(bubble, 0.0F)) {
			poseStack.mulPose(new Quaternionf().setAngleAxis((float) Math.toRadians(bubble), 1.0F, 0.0F, 1.0F));
		}

		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
		this.model.setupAnim(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);
		this.model.renderToBuffer(poseStack, buffers.getBuffer(this.model.renderType(this.texture)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
		if (!boat.isUnderWater()) {
			this.waterMask.render(poseStack, buffers.getBuffer(RenderType.waterMask()), light, OverlayTexture.NO_OVERLAY);
		}
		poseStack.popPose();
		super.render(boat, entityYaw, partialTicks, poseStack, buffers, light);
	}

	@Override
	public ResourceLocation getTextureLocation(Boat boat) {
		return this.texture;
	}
}
