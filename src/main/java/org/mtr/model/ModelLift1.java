package org.mtr.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.mtr.data.IGui;
import org.mtr.render.MainRenderer;
import org.mtr.render.MoreRenderLayers;
import org.mtr.render.QueuedRenderLayer;
import org.mtr.render.StoredMatrixTransformations;
import org.mtr.resource.RenderStage;

import java.util.function.Consumer;

/**
 * Procedural cabin model for lifts / elevators, ported from MTR 4.0.x to native Minecraft {@link ModelPart}.
 */
public final class ModelLift1 implements IGui {

	private static final int TEXTURE_WIDTH = 128;
	private static final int TEXTURE_HEIGHT = 128;
	private static final float DOOR_MAX = 24F / 4F;
	private static final float DOOR_DURATION = 0.5F;

	private final ModelPart main;
	private final ModelPart mainCeiling;
	private final ModelPart mainEdge;
	private final ModelPart mainEdgeWall;
	private final ModelPart mainEdgeCeiling;
	private final ModelPart mainCorner;
	private final ModelPart mainCornerWall;
	private final ModelPart mainCornerCeiling;
	private final ModelPart mainExterior;
	private final ModelPart mainExteriorCeiling;
	private final ModelPart mainExteriorEdge;
	private final ModelPart mainExteriorEdgeCeiling;
	private final ModelPart mainExteriorCorner;
	private final ModelPart mainExteriorCornerWall;
	private final ModelPart mainExteriorCornerCeiling;
	private final ModelPart mainLight;
	private final ModelPart door;
	private final ModelPart doorLeft;
	private final ModelPart doorRight;
	private final ModelPart doorWall;
	private final ModelPart doorCeiling;
	private final ModelPart doorExterior;
	private final ModelPart doorLeftExterior;
	private final ModelPart doorRightExterior;
	private final ModelPart doorWallExterior;
	private final ModelPart doorCeilingExterior;
	private final ModelPart wallPatch;
	private final ModelPart wallPatchWall;

	private final int height;
	private final int heightCount;
	private final int heightOffset;
	private final int width;
	private final int depth;
	private final boolean isDoubleSided;

	public ModelLift1(int height, int width, int depth, boolean isDoubleSided) {
		this.height = Math.max(4, height);
		this.width = Math.max(2, width);
		this.depth = Math.max(2, depth);
		this.isDoubleSided = isDoubleSided;
		heightCount = this.height - 4;
		heightOffset = -heightCount * 8;

		main = createPart(root -> root.addOrReplaceChild("main", CubeListBuilder.create()
			.texOffs(0, 34).addBox(-8, 0, -8, 16, 0, 16), PartPose.offset(0, 24, 0)));

		mainCeiling = createPart(root -> root.addOrReplaceChild("main_ceiling", CubeListBuilder.create()
			.texOffs(79, 44).addBox(-8, -32, -8, 16, 0, 16), PartPose.offset(0, 24, 0)));

		mainEdge = createPart(root -> root.addOrReplaceChild("main_edge", CubeListBuilder.create()
			.texOffs(18, 44).addBox(-4, 0, -8, 8, 0, 6)
			.texOffs(76, 33).addBox(-4, -32, -3, 8, 32, 1)
			.texOffs(28, 52).addBox(-4, -13, -4, 8, 1, 1)
			.texOffs(26, 50).addBox(-4, -2, -4, 8, 1, 1), PartPose.offset(0, 24, 0)));

		mainEdgeWall = createPart(root -> root.addOrReplaceChild("main_edge_wall", CubeListBuilder.create()
			.texOffs(76, 33).addBox(-4, -40, -3, 8, 8, 1), PartPose.offset(0, 24, 0)));

		mainEdgeCeiling = createPart(root -> root.addOrReplaceChild("main_edge_ceiling", CubeListBuilder.create()
			.texOffs(97, 44).addBox(-4, -32, -8, 8, 0, 6), PartPose.offset(0, 24, 0)));

		mainCorner = createPart(root -> {
			final PartDefinition corner = root.addOrReplaceChild("main_corner", CubeListBuilder.create()
				.texOffs(20, 44).addBox(2, 0, -8, 6, 0, 6)
				.texOffs(112, 62).addBox(3, -32, -3, 5, 32, 1)
				.texOffs(29, 52).addBox(5, -13, -4, 3, 1, 1)
				.texOffs(27, 50).addBox(5, -2, -4, 3, 1, 1)
				.texOffs(104, 68).addBox(2, -32, -3, 1, 32, 1), PartPose.offset(0, 24, 0));
			corner.addOrReplaceChild("handrail_bottom_r1", CubeListBuilder.create()
				.texOffs(36, 50).addBox(-8, -2, -4, 3, 1, 1)
				.texOffs(38, 52).addBox(-8, -13, -4, 3, 1, 1)
				.texOffs(112, 62).addBox(-8, -32, -3, 5, 32, 1), PartPose.offsetAndRotation(0, 0, 0, 0, -1.5708F, 0));
		});

		mainCornerWall = createPart(root -> {
			final PartDefinition cornerWall = root.addOrReplaceChild("main_corner_wall", CubeListBuilder.create()
				.texOffs(112, 62).addBox(3, -40, -3, 5, 8, 1)
				.texOffs(104, 68).addBox(2, -40, -3, 1, 8, 1), PartPose.offset(0, 24, 0));
			cornerWall.addOrReplaceChild("wall_r1", CubeListBuilder.create()
				.texOffs(112, 62).addBox(-8, -40, -3, 5, 8, 1), PartPose.offsetAndRotation(0, 0, 0, 0, -1.5708F, 0));
		});

		mainCornerCeiling = createPart(root -> root.addOrReplaceChild("main_corner_ceiling", CubeListBuilder.create()
			.texOffs(99, 44).addBox(2, -32, -8, 6, 0, 6), PartPose.offset(0, 24, 0)));

		mainExterior = createPart(root -> root.addOrReplaceChild("main_exterior", CubeListBuilder.create()
			.texOffs(0, 17).addBox(-8, 0, -8, 16, 1, 16), PartPose.offset(0, 24, 0)));

		mainExteriorCeiling = createPart(root -> root.addOrReplaceChild("main_exterior_ceiling", CubeListBuilder.create()
			.texOffs(0, 0).addBox(-8, -33, -8, 16, 1, 16), PartPose.offset(0, 24, 0)));

		mainExteriorEdge = createPart(root -> root.addOrReplaceChild("main_exterior_edge", CubeListBuilder.create()
			.texOffs(18, 27).addBox(-4, 0, -8, 8, 1, 6), PartPose.offset(0, 24, 0)));

		mainExteriorEdgeCeiling = createPart(root -> root.addOrReplaceChild("main_exterior_edge_ceiling", CubeListBuilder.create()
			.texOffs(18, 10).addBox(-4, -33, -8, 8, 1, 6), PartPose.offset(0, 24, 0)));

		mainExteriorCorner = createPart(root -> root.addOrReplaceChild("main_exterior_corner", CubeListBuilder.create()
			.texOffs(20, 27).addBox(2, 0, -8, 6, 1, 6), PartPose.offset(0, 24, 0)));

		mainExteriorCornerWall = createPart(root -> root.addOrReplaceChild("main_exterior_corner_wall", CubeListBuilder.create()
			.texOffs(108, 68).addBox(2, -40, -3, 1, 8, 1), PartPose.offset(0, 24, 0)));

		mainExteriorCornerCeiling = createPart(root -> root.addOrReplaceChild("main_exterior_corner_ceiling", CubeListBuilder.create()
			.texOffs(20, 10).addBox(2, -33, -8, 6, 1, 6), PartPose.offset(0, 24, 0)));

		mainLight = createPart(root -> root.addOrReplaceChild("main_light", CubeListBuilder.create()
			.texOffs(79, 28).addBox(-8, -32.5F, -8, 16, 0, 16), PartPose.offset(0, 24, 0)));

		door = createPart(root -> root.addOrReplaceChild("door", CubeListBuilder.create()
			.texOffs(90, 66).addBox(-16, -32, 4, 4, 32, 3)
			.texOffs(14, 84).addBox(12, -32, 4, 4, 32, 3)
			.texOffs(20, 101).addBox(-16, 0, 0, 32, 0, 8), PartPose.offset(0, 24, 0)));

		doorLeft = createPart(root -> root.addOrReplaceChild("door_left", CubeListBuilder.create()
			.texOffs(52, 68).addBox(-12, -32, 6, 12, 32, 0), PartPose.offset(0, 24, 0)));

		doorRight = createPart(root -> root.addOrReplaceChild("door_right", CubeListBuilder.create()
			.texOffs(28, 68).addBox(0, -32, 6, 12, 32, 0), PartPose.offset(0, 24, 0)));

		doorWall = createPart(root -> root.addOrReplaceChild("door_wall", CubeListBuilder.create()
			.texOffs(48, 0).addBox(-16, -40, 4, 32, 8, 3), PartPose.offset(0, 24, 0)));

		doorCeiling = createPart(root -> root.addOrReplaceChild("door_ceiling", CubeListBuilder.create()
			.texOffs(20, 101).addBox(-16, -32, 0, 32, 0, 8), PartPose.offset(0, 24, 0)));

		doorExterior = createPart(root -> root.addOrReplaceChild("door_exterior", CubeListBuilder.create()
			.texOffs(0, 84).addBox(-16, -32, 4, 4, 32, 3)
			.texOffs(76, 66).addBox(12, -32, 4, 4, 32, 3)
			.texOffs(28, 109).addBox(-16, 0, 0, 32, 1, 8), PartPose.offset(0, 24, 0)));

		doorLeftExterior = createPart(root -> root.addOrReplaceChild("door_left_exterior", CubeListBuilder.create()
			.texOffs(0, 50).addBox(-12, -32, 6, 12, 32, 2), PartPose.offset(0, 24, 0)));

		doorRightExterior = createPart(root -> root.addOrReplaceChild("door_right_exterior", CubeListBuilder.create()
			.texOffs(48, 34).addBox(0, -32, 6, 12, 32, 2), PartPose.offset(0, 24, 0)));

		doorWallExterior = createPart(root -> root.addOrReplaceChild("door_wall_exterior", CubeListBuilder.create()
			.texOffs(48, 17).addBox(-16, -40, 5, 32, 8, 3), PartPose.offset(0, 24, 0)));

		doorCeilingExterior = createPart(root -> root.addOrReplaceChild("door_ceiling_exterior", CubeListBuilder.create()
			.texOffs(0, 119).addBox(-16, -33, 0, 32, 1, 8), PartPose.offset(0, 24, 0)));

		wallPatch = createPart(root -> {
			final PartDefinition patch = root.addOrReplaceChild("wall_patch", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
			patch.addOrReplaceChild("wall_r2", CubeListBuilder.create()
				.texOffs(108, 95).addBox(0, -32, 13, 4, 32, 1)
				.texOffs(30, 50).addBox(0, -2, 12, 4, 1, 1)
				.texOffs(32, 52).addBox(0, -13, 12, 4, 1, 1), PartPose.offsetAndRotation(0, 0, 0, 0, -1.5708F, 0));
			patch.addOrReplaceChild("wall_r3", CubeListBuilder.create()
				.texOffs(108, 95).addBox(-4, -32, 13, 4, 32, 1)
				.texOffs(30, 50).addBox(-4, -2, 12, 4, 1, 1)
				.texOffs(32, 52).addBox(-4, -13, 12, 4, 1, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 1.5708F, 0));
		});

		wallPatchWall = createPart(root -> {
			final PartDefinition patchWall = root.addOrReplaceChild("wall_patch_wall", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
			patchWall.addOrReplaceChild("wall_r4", CubeListBuilder.create()
				.texOffs(108, 95).addBox(0, -40, 13, 4, 8, 1), PartPose.offsetAndRotation(0, 0, 0, 0, -1.5708F, 0));
			patchWall.addOrReplaceChild("wall_r5", CubeListBuilder.create()
				.texOffs(108, 95).addBox(-4, -40, 13, 4, 8, 1), PartPose.offsetAndRotation(0, 0, 0, 0, 1.5708F, 0));
		});
	}

	public boolean matches(int height, int width, int depth, boolean isDoubleSided) {
		return this.height == Math.max(4, height) && this.width == Math.max(2, width) && this.depth == Math.max(2, depth) && this.isDoubleSided == isDoubleSided;
	}

	public void render(StoredMatrixTransformations storedMatrixTransformations, ResourceLocation texture, int light, float doorLeftValue, float doorRightValue) {
		final float doorLeftZ = getDoorAnimationZ(doorLeftValue);
		final float doorRightZ = getDoorAnimationZ(doorRightValue);

		final StoredMatrixTransformations baseTransform = storedMatrixTransformations.copy();
		baseTransform.add(poseStack -> poseStack.translate(0, -1.5, 0));

		MainRenderer.scheduleRender(texture, false, QueuedRenderLayer.LIGHT, (poseStack, vertexConsumer, offset) -> {
			baseTransform.transform(poseStack, offset);
			renderStage(poseStack, vertexConsumer, RenderStage.LIGHT, DEFAULT_LIGHT, doorLeftZ, doorRightZ);
			poseStack.popPose();
		});

		MainRenderer.scheduleRender(texture, false, QueuedRenderLayer.INTERIOR, (poseStack, vertexConsumer, offset) -> {
			baseTransform.transform(poseStack, offset);
			renderStage(poseStack, vertexConsumer, RenderStage.INTERIOR, MAX_LIGHT_INTERIOR, doorLeftZ, doorRightZ);
			poseStack.popPose();
		});

		MainRenderer.scheduleRender(texture, false, QueuedRenderLayer.EXTERIOR, (poseStack, vertexConsumer, offset) -> {
			baseTransform.transform(poseStack, offset);
			renderStage(poseStack, vertexConsumer, RenderStage.EXTERIOR, light, doorLeftZ, doorRightZ);
			poseStack.popPose();
		});
	}

	public void renderImmediate(PoseStack poseStack, MultiBufferSource.BufferSource bufferSource, ResourceLocation texture, int light, float doorLeftValue, float doorRightValue) {
		final float doorLeftZ = getDoorAnimationZ(doorLeftValue);
		final float doorRightZ = getDoorAnimationZ(doorRightValue);

		final RenderType lightLayer = MoreRenderLayers.getLight(texture, false);
		final RenderType interiorLayer = MoreRenderLayers.getInterior(texture);
		final RenderType exteriorLayer = MoreRenderLayers.getExterior(texture);

		poseStack.pushPose();
		poseStack.translate(0, -1.5, 0);

		renderStage(poseStack, bufferSource.getBuffer(lightLayer), RenderStage.LIGHT, DEFAULT_LIGHT, doorLeftZ, doorRightZ);
		renderStage(poseStack, bufferSource.getBuffer(interiorLayer), RenderStage.INTERIOR, MAX_LIGHT_INTERIOR, doorLeftZ, doorRightZ);
		renderStage(poseStack, bufferSource.getBuffer(exteriorLayer), RenderStage.EXTERIOR, light, doorLeftZ, doorRightZ);

		bufferSource.endBatch(lightLayer);
		bufferSource.endBatch(interiorLayer);
		bufferSource.endBatch(exteriorLayer);
		poseStack.popPose();
	}

	private void renderStage(PoseStack poseStack, VertexConsumer vertexConsumer, RenderStage renderStage, int light, float doorLeftZ, float doorRightZ) {
		for (int i = 0; i <= width; i++) {
			for (int j = 0; j <= depth; j++) {
				final float x = (i - width / 2F) * 16;
				final float z = (j - depth / 2F) * 16;

				final boolean edge1X = i == 0;
				final boolean edge2X = i == width;
				final boolean edge1Z = j == 0;
				final boolean edge2Z = j == depth;

				switch (renderStage) {
					case LIGHT -> {
						if (!edge1X && !edge2X && !edge1Z && !edge2Z) {
							renderOnce(mainLight, poseStack, vertexConsumer, light, x, heightOffset, z);
						}
					}
					case INTERIOR, EXTERIOR -> {
						final ModelPart mainPiece = renderStage == RenderStage.INTERIOR ? main : mainExterior;
						final ModelPart mainCeilingPiece = renderStage == RenderStage.INTERIOR ? mainCeiling : mainExteriorCeiling;
						final ModelPart mainEdgePiece = renderStage == RenderStage.INTERIOR ? mainEdge : mainExteriorEdge;
						final ModelPart mainEdgeCeilingPiece = renderStage == RenderStage.INTERIOR ? mainEdgeCeiling : mainExteriorEdgeCeiling;
						final ModelPart mainCornerPiece = renderStage == RenderStage.INTERIOR ? mainCorner : mainExteriorCorner;
						final ModelPart mainCornerWallPiece = renderStage == RenderStage.INTERIOR ? mainCornerWall : mainExteriorCornerWall;
						final ModelPart mainCornerCeilingPiece = renderStage == RenderStage.INTERIOR ? mainCornerCeiling : mainExteriorCornerCeiling;

						if (!edge1X && !edge2X && !edge1Z && !edge2Z) {
							renderOnce(mainPiece, poseStack, vertexConsumer, light, x, 0, z);
							renderOnce(mainCeilingPiece, poseStack, vertexConsumer, light, x, heightOffset, z);
						}

						if (edge1X && !edge2X && !edge1Z && !edge2Z) {
							renderPart(mainEdgePiece, poseStack, vertexConsumer, x, 0, z - 4, (float) -Math.PI / 2, light);
							renderPart(mainEdgePiece, poseStack, vertexConsumer, x, 0, z + 4, (float) -Math.PI / 2, light);
							if (renderStage == RenderStage.INTERIOR) {
								renderWall(mainEdgeWall, poseStack, vertexConsumer, x, z - 4, (float) -Math.PI / 2, light);
								renderWall(mainEdgeWall, poseStack, vertexConsumer, x, z + 4, (float) -Math.PI / 2, light);
							}
							renderPart(mainEdgeCeilingPiece, poseStack, vertexConsumer, x, heightOffset, z - 4, (float) -Math.PI / 2, light);
							renderPart(mainEdgeCeilingPiece, poseStack, vertexConsumer, x, heightOffset, z + 4, (float) -Math.PI / 2, light);
						}
						if (!edge1X && edge2X && !edge1Z && !edge2Z) {
							renderPart(mainEdgePiece, poseStack, vertexConsumer, x, 0, z - 4, (float) Math.PI / 2, light);
							renderPart(mainEdgePiece, poseStack, vertexConsumer, x, 0, z + 4, (float) Math.PI / 2, light);
							if (renderStage == RenderStage.INTERIOR) {
								renderWall(mainEdgeWall, poseStack, vertexConsumer, x, z - 4, (float) Math.PI / 2, light);
								renderWall(mainEdgeWall, poseStack, vertexConsumer, x, z + 4, (float) Math.PI / 2, light);
							}
							renderPart(mainEdgeCeilingPiece, poseStack, vertexConsumer, x, heightOffset, z - 4, (float) Math.PI / 2, light);
							renderPart(mainEdgeCeilingPiece, poseStack, vertexConsumer, x, heightOffset, z + 4, (float) Math.PI / 2, light);
						}
						if (!edge1X && !edge2X && !edge1Z && edge2Z && !isDoubleSided) {
							renderOnce(mainEdgePiece, poseStack, vertexConsumer, light, x - 4, 0, z);
							renderOnce(mainEdgePiece, poseStack, vertexConsumer, light, x + 4, 0, z);
							if (renderStage == RenderStage.INTERIOR) {
								renderWallOnce(mainEdgeWall, poseStack, vertexConsumer, x - 4, z, light);
								renderWallOnce(mainEdgeWall, poseStack, vertexConsumer, x + 4, z, light);
							}
							renderOnce(mainEdgeCeilingPiece, poseStack, vertexConsumer, light, x - 4, heightOffset, z);
							renderOnce(mainEdgeCeilingPiece, poseStack, vertexConsumer, light, x + 4, heightOffset, z);
						}

						if (edge1X && !edge2X && !edge1Z && edge2Z && (width > 2 || !isDoubleSided)) {
							renderPart(mainCornerPiece, poseStack, vertexConsumer, x, 0, z, 0, light);
							if (renderStage == RenderStage.INTERIOR) {
								renderWall(mainCornerWallPiece, poseStack, vertexConsumer, x, z, 0, light);
							}
							renderPart(mainCornerCeilingPiece, poseStack, vertexConsumer, x, heightOffset, z, 0, light);
						}
						if (!edge1X && edge2X && !edge1Z && edge2Z && (width > 2 || !isDoubleSided)) {
							renderPart(mainCornerPiece, poseStack, vertexConsumer, x, 0, z, (float) Math.PI / 2, light);
							if (renderStage == RenderStage.INTERIOR) {
								renderWall(mainCornerWallPiece, poseStack, vertexConsumer, x, z, (float) Math.PI / 2, light);
							}
							renderPart(mainCornerCeilingPiece, poseStack, vertexConsumer, x, heightOffset, z, (float) Math.PI / 2, light);
						}
						if (edge1X && !edge2X && edge1Z && !edge2Z && width > 2) {
							renderPart(mainCornerPiece, poseStack, vertexConsumer, x, 0, z, (float) -Math.PI / 2, light);
							if (renderStage == RenderStage.INTERIOR) {
								renderWall(mainCornerWallPiece, poseStack, vertexConsumer, x, z, (float) -Math.PI / 2, light);
							}
							renderPart(mainCornerCeilingPiece, poseStack, vertexConsumer, x, heightOffset, z, (float) -Math.PI / 2, light);
						}
						if (!edge1X && edge2X && edge1Z && !edge2Z && width > 2) {
							renderPart(mainCornerPiece, poseStack, vertexConsumer, x, 0, z, (float) Math.PI, light);
							if (renderStage == RenderStage.INTERIOR) {
								renderWall(mainCornerWallPiece, poseStack, vertexConsumer, x, z, (float) Math.PI, light);
							}
							renderPart(mainCornerCeilingPiece, poseStack, vertexConsumer, x, heightOffset, z, (float) Math.PI, light);
						}
					}
					default -> {
					}
				}
			}
		}

		if (renderStage == RenderStage.INTERIOR || renderStage == RenderStage.EXTERIOR) {
			final ModelPart doorLeftPiece = renderStage == RenderStage.INTERIOR ? doorLeft : doorLeftExterior;
			final ModelPart doorRightPiece = renderStage == RenderStage.INTERIOR ? doorRight : doorRightExterior;
			final ModelPart doorPiece = renderStage == RenderStage.INTERIOR ? door : doorExterior;
			final ModelPart doorWallPiece = renderStage == RenderStage.INTERIOR ? doorWall : doorWallExterior;
			final ModelPart doorCeilingPiece = renderStage == RenderStage.INTERIOR ? doorCeiling : doorCeilingExterior;
			final ModelPart mainEdgePiece = renderStage == RenderStage.INTERIOR ? mainEdge : mainExteriorEdge;
			final ModelPart mainEdgeCeilingPiece = renderStage == RenderStage.INTERIOR ? mainEdgeCeiling : mainExteriorEdgeCeiling;

			renderOnceFlipped(doorLeftPiece, poseStack, vertexConsumer, light, -doorLeftZ, 0, 8 - depth * 8);
			renderOnceFlipped(doorRightPiece, poseStack, vertexConsumer, light, doorLeftZ, 0, 8 - depth * 8);
			renderOnceFlipped(doorPiece, poseStack, vertexConsumer, light, 0, 0, 8 - depth * 8);
			renderWallOnceFlipped(doorWallPiece, poseStack, vertexConsumer, 0, 8 - depth * 8, light);
			renderOnceFlipped(doorCeilingPiece, poseStack, vertexConsumer, light, 0, heightOffset, 8 - depth * 8);

			if (isDoubleSided) {
				renderOnce(doorLeftPiece, poseStack, vertexConsumer, light, -doorRightZ, 0, -8 + depth * 8);
				renderOnce(doorRightPiece, poseStack, vertexConsumer, light, doorRightZ, 0, -8 + depth * 8);
				renderOnce(doorPiece, poseStack, vertexConsumer, light, 0, 0, -8 + depth * 8);
				renderWallOnce(doorWallPiece, poseStack, vertexConsumer, 0, -8 + depth * 8, light);
				renderOnce(doorCeilingPiece, poseStack, vertexConsumer, light, 0, heightOffset, -8 + depth * 8);
			}

			if (renderStage == RenderStage.INTERIOR && width == 2) {
				renderOnceFlipped(wallPatch, poseStack, vertexConsumer, light, 0, 0, 8 - depth * 8);
				renderWallOnceFlipped(wallPatchWall, poseStack, vertexConsumer, 0, 8 - depth * 8, light);
				if (isDoubleSided) {
					renderOnce(wallPatch, poseStack, vertexConsumer, light, 0, 0, -8 + depth * 8);
					renderWallOnce(wallPatchWall, poseStack, vertexConsumer, 0, -8 + depth * 8, light);
				}
			}

			for (int i = 1; i < width - 2; i++) {
				renderOnceFlipped(mainEdgePiece, poseStack, vertexConsumer, light, i * 8 - width * 8 + 4, 0, -depth * 8);
				renderOnceFlipped(mainEdgePiece, poseStack, vertexConsumer, light, -i * 8 + width * 8 - 4, 0, -depth * 8);
				if (renderStage == RenderStage.INTERIOR) {
					renderWallOnceFlipped(mainEdgeWall, poseStack, vertexConsumer, i * 8 - width * 8 + 4, -depth * 8, light);
					renderWallOnceFlipped(mainEdgeWall, poseStack, vertexConsumer, -i * 8 + width * 8 - 4, -depth * 8, light);
				}
				renderOnceFlipped(mainEdgeCeilingPiece, poseStack, vertexConsumer, light, i * 8 - width * 8 + 4, heightOffset, -depth * 8);
				renderOnceFlipped(mainEdgeCeilingPiece, poseStack, vertexConsumer, light, -i * 8 + width * 8 - 4, heightOffset, -depth * 8);
				if (isDoubleSided) {
					renderOnce(mainEdgePiece, poseStack, vertexConsumer, light, i * 8 - width * 8 + 4, 0, depth * 8);
					renderOnce(mainEdgePiece, poseStack, vertexConsumer, light, -i * 8 + width * 8 - 4, 0, depth * 8);
					if (renderStage == RenderStage.INTERIOR) {
						renderWallOnce(mainEdgeWall, poseStack, vertexConsumer, i * 8 - width * 8 + 4, depth * 8, light);
						renderWallOnce(mainEdgeWall, poseStack, vertexConsumer, -i * 8 + width * 8 - 4, depth * 8, light);
					}
					renderOnce(mainEdgeCeilingPiece, poseStack, vertexConsumer, light, i * 8 - width * 8 + 4, heightOffset, depth * 8);
					renderOnce(mainEdgeCeilingPiece, poseStack, vertexConsumer, light, -i * 8 + width * 8 - 4, heightOffset, depth * 8);
				}
			}
		}
	}

	private void renderWall(ModelPart model, PoseStack poseStack, VertexConsumer vertexConsumer, float x, float z, float rotateY, int light) {
		for (int i = 0; i < heightCount; i++) {
			renderPart(model, poseStack, vertexConsumer, x, -i * 8, z, rotateY, light);
		}
	}

	private void renderWallOnce(ModelPart model, PoseStack poseStack, VertexConsumer vertexConsumer, float x, float z, int light) {
		for (int i = 0; i < heightCount; i++) {
			renderOnce(model, poseStack, vertexConsumer, light, x, -i * 8, z);
		}
	}

	private void renderWallOnceFlipped(ModelPart model, PoseStack poseStack, VertexConsumer vertexConsumer, float x, float z, int light) {
		for (int i = 0; i < heightCount; i++) {
			renderOnceFlipped(model, poseStack, vertexConsumer, light, x, -i * 8, z);
		}
	}

	private static void renderOnce(ModelPart model, PoseStack poseStack, VertexConsumer vertexConsumer, int light, float x, float y, float z) {
		renderPart(model, poseStack, vertexConsumer, x, y, z, 0, light);
	}

	private static void renderOnceFlipped(ModelPart model, PoseStack poseStack, VertexConsumer vertexConsumer, int light, float x, float y, float z) {
		renderPart(model, poseStack, vertexConsumer, -x, y, z, (float) Math.PI, light);
	}

	private static void renderPart(ModelPart model, PoseStack poseStack, VertexConsumer vertexConsumer, float x, float y, float z, float rotateY, int light) {
		poseStack.pushPose();
		poseStack.translate(x / 16F, y / 16F, z / 16F);
		if (rotateY != 0) {
			poseStack.mulPose(Axis.YP.rotation(rotateY));
		}
		model.render(poseStack, vertexConsumer, light, OverlayTexture.NO_OVERLAY);
		poseStack.popPose();
	}

	private static float getDoorAnimationZ(float value) {
		return DOOR_MAX * Math.clamp(value, 0, 1) / DOOR_DURATION;
	}

	private static ModelPart createPart(Consumer<PartDefinition> builder) {
		final MeshDefinition meshDefinition = new MeshDefinition();
		builder.accept(meshDefinition.getRoot());
		return LayerDefinition.create(meshDefinition, TEXTURE_WIDTH, TEXTURE_HEIGHT).bakeRoot();
	}
}
