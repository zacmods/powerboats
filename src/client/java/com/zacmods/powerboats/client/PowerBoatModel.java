package com.zacmods.powerboats.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.vehicle.Boat;

/**
 * Draws a whole powerboat model (every part in {@link BoatModels}). On 1.20.4 the vanilla boat
 * model only draws a fixed list of rowboat parts, which would leave out the windshields, motors,
 * bows and seats. Motorboats have no paddles, so there is nothing to animate.
 */
public class PowerBoatModel extends EntityModel<Boat> {
	private final ModelPart root;

	public PowerBoatModel(ModelPart root) {
		this.root = root;
	}

	@Override
	public void setupAnim(Boat boat, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
		this.root.render(poseStack, buffer, light, overlay, red, green, blue, alpha);
	}
}
