package org.mtr.screen;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import gg.essential.elementa.components.ScrollComponent;
import gg.essential.elementa.components.UIContainer;
import gg.essential.elementa.components.UIWrappedText;
import gg.essential.elementa.constraints.*;
import gg.essential.universal.UMinecraft;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.mtr.client.CustomResourceLoader;
import org.mtr.client.MinecraftClientData;
import org.mtr.core.data.Lift;
import org.mtr.core.operation.UpdateDataRequest;
import org.mtr.core.tool.Angle;
import org.mtr.core.tool.Utilities;
import org.mtr.data.IGui;
import org.mtr.generated.lang.TranslationProvider;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;
import org.mtr.model.ModelLift1;
import org.mtr.packet.PacketUpdateData;
import org.mtr.registry.RegistryClient;
import org.mtr.render.RenderLifts;
import org.mtr.resource.LiftResource;
import org.mtr.tool.Drawing;
import org.mtr.tool.GuiHelper;
import org.mtr.tool.ReleasedDynamicTextureRegistry;
import org.mtr.widget.*;

import java.awt.*;

/**
 * Elementa lift customization panel for dimensions, offsets, style and orientation.
 */
public final class LiftCustomizationScreen extends WindowBase {

	private Direction liftDirection;
	private final Lift lift;
	@Nullable
	private ModelLift1 previewModel;

	private final NumberInputComponent heightInputComponent;
	private final NumberInputComponent widthInputComponent;
	private final NumberInputComponent depthInputComponent;
	private final NumberInputComponent offsetXInputComponent;
	private final NumberInputComponent offsetYInputComponent;
	private final NumberInputComponent offsetZInputComponent;
	private final CheckboxComponent isDoubleSidedCheckboxComponent;

	private static final int MIN_DIMENSION = 2;
	private static final int MAX_DIMENSION = 16;
	private static final int MAX_OFFSET = 16;
	private static final int LEFT_WIDTH = 96;

	public LiftCustomizationScreen(Lift lift) {
		this.lift = lift;
		liftDirection = Direction.fromYRot(lift.getAngle().angleDegrees);

		final BackgroundComponent backgroundComponent = new BackgroundComponent(getWindow(), ObjectImmutableList.of(
			new ObjectObjectImmutablePair<>(ReleasedDynamicTextureRegistry.BRUSH_TEXTURE.get(), TranslationProvider.GUI_MTR_LIFT_CUSTOMIZATION.getString())
		));
		final UIContainer leftContainer = (UIContainer) new UIContainer()
			.setChildOf(backgroundComponent.containers[0])
			.setWidth(new CoerceAtMostConstraint(new RelativeConstraint(0.5F), new PixelConstraint(LEFT_WIDTH)))
			.setHeight(new RelativeConstraint());

		new UIWrappedText(TranslationProvider.GUI_MTR_LIFT_CUSTOMIZATION.getString(), false)
			.setChildOf(leftContainer)
			.setWidth(new RelativeConstraint())
			.setColor(new Color(GuiHelper.MINECRAFT_GUI_TITLE_TEXT_COLOR));

		final ScrollComponent scrollComponent = ((ScrollPanelComponent) new ScrollPanelComponent(true)
			.setChildOf(leftContainer)
			.setY(new SiblingConstraint(GuiHelper.DEFAULT_PADDING))
			.setWidth(new RelativeConstraint())
			.setHeight(new SubtractiveConstraint(new FillConstraint(), new PixelConstraint(GuiHelper.DEFAULT_PADDING)))).contentContainer;

		new PreviewBoxComponent(true, true, true, this::onDrawPreview)
			.setChildOf(backgroundComponent.containers[0])
			.setX(new SiblingConstraint(GuiHelper.DEFAULT_PADDING))
			.setWidth(new SubtractiveConstraint(new FillConstraint(), new PixelConstraint(GuiHelper.DEFAULT_PADDING)))
			.setHeight(new RelativeConstraint());

		GuiHelper.createLabel(scrollComponent, TranslationProvider.GUI_MTR_DIMENSIONS.getString());
		heightInputComponent = createNumberInput(scrollComponent, TranslationProvider.TOOLTIP_MTR_RAIL_ACTION_HEIGHT.getString(""), lift.getHeight(), MIN_DIMENSION, MAX_DIMENSION, 0.5, true);
		widthInputComponent = createNumberInput(scrollComponent, TranslationProvider.TOOLTIP_MTR_RAIL_ACTION_WIDTH.getString(""), lift.getWidth(), MIN_DIMENSION, MAX_DIMENSION, 1, false);
		depthInputComponent = createNumberInput(scrollComponent, TranslationProvider.TOOLTIP_MTR_RAIL_ACTION_DEPTH.getString(""), lift.getDepth(), MIN_DIMENSION, MAX_DIMENSION, 1, false);

		GuiHelper.createSpacing(scrollComponent);
		GuiHelper.createLabel(scrollComponent, TranslationProvider.GUI_MTR_OFFSET.getString());
		offsetXInputComponent = createNumberInput(scrollComponent, "X: ", lift.getOffsetX(), -MAX_OFFSET, MAX_OFFSET, 0.5, true);
		offsetYInputComponent = createNumberInput(scrollComponent, "Y: ", lift.getOffsetY(), -MAX_OFFSET, MAX_OFFSET, 1, false);
		offsetZInputComponent = createNumberInput(scrollComponent, "Z: ", lift.getOffsetZ(), -MAX_OFFSET, MAX_OFFSET, 0.5, true);

		GuiHelper.createSpacing(scrollComponent);
		isDoubleSidedCheckboxComponent = (CheckboxComponent) new CheckboxComponent()
			.setChildOf(scrollComponent)
			.setY(new SiblingConstraint(GuiHelper.DEFAULT_PADDING))
			.setWidth(new RelativeConstraint());

		isDoubleSidedCheckboxComponent.setText(TranslationProvider.GUI_MTR_LIFT_IS_DOUBLE_SIDED.getString());
		isDoubleSidedCheckboxComponent.setChecked(lift.getIsDoubleSided());
		isDoubleSidedCheckboxComponent.onClick(() -> lift.setIsDoubleSided(isDoubleSidedCheckboxComponent.isChecked()));

		GuiHelper.createSpacing(scrollComponent);
		GuiHelper.createLabel(scrollComponent, TranslationProvider.GUI_MTR_STYLES.getString());
		final ButtonComponent editStylesButtonComponent = (ButtonComponent) new ButtonComponent(true)
			.setChildOf(scrollComponent)
			.setY(new SiblingConstraint())
			.setWidth(new RelativeConstraint());

		editStylesButtonComponent.setText(Component.translatable("selectWorld.edit").getString());
		editStylesButtonComponent.onClick(() -> UMinecraft.setCurrentScreenObj(createLiftStyleSelectorScreen()));

		final ButtonComponent rotateAnticlockwiseButton = (ButtonComponent) new ButtonComponent(true)
			.setChildOf(scrollComponent)
			.setY(new SiblingConstraint())
			.setWidth(new RelativeConstraint());

		rotateAnticlockwiseButton.setText(TranslationProvider.GUI_MTR_ROTATE_ANTICLOCKWISE.getString());
		rotateAnticlockwiseButton.onClick(() -> {
			liftDirection = liftDirection.getCounterClockWise();
			lift.setAngle(Angle.fromAngle(liftDirection.toYRot()));
		});

		final ButtonComponent rotateClockwiseButton = (ButtonComponent) new ButtonComponent(true)
			.setChildOf(scrollComponent)
			.setY(new SiblingConstraint())
			.setWidth(new RelativeConstraint());

		rotateClockwiseButton.setText(TranslationProvider.GUI_MTR_ROTATE_CLOCKWISE.getString());
		rotateClockwiseButton.onClick(() -> {
			liftDirection = liftDirection.getClockWise();
			lift.setAngle(Angle.fromAngle(liftDirection.toYRot()));
		});
	}

	@Override
	public void onScreenClose() {
		lift.setDimensions(
			Utilities.clampSafe(heightInputComponent.getValue(), MIN_DIMENSION, MAX_DIMENSION),
			Utilities.clampSafe(widthInputComponent.getValue(), MIN_DIMENSION, MAX_DIMENSION),
			Utilities.clampSafe(depthInputComponent.getValue(), MIN_DIMENSION, MAX_DIMENSION),
			Utilities.clampSafe(offsetXInputComponent.getValue(), -MAX_OFFSET, MAX_OFFSET),
			Utilities.clampSafe(offsetYInputComponent.getValue(), -MAX_OFFSET, MAX_OFFSET),
			Utilities.clampSafe(offsetZInputComponent.getValue(), -MAX_OFFSET, MAX_OFFSET)
		);
		lift.setIsDoubleSided(isDoubleSidedCheckboxComponent.isChecked());

		RegistryClient.sendPacketToServer(new PacketUpdateData(new UpdateDataRequest(MinecraftClientData.getInstance()).addLift(lift)));
		super.onScreenClose();
	}

	private void onDrawPreview(PoseStack matrixStack) {
		final double height = Utilities.clampSafe(heightInputComponent.getValue(), MIN_DIMENSION, MAX_DIMENSION);
		final int width = (int) Math.round(Utilities.clampSafe(widthInputComponent.getValue(), MIN_DIMENSION, MAX_DIMENSION));
		final int depth = (int) Math.round(Utilities.clampSafe(depthInputComponent.getValue(), MIN_DIMENSION, MAX_DIMENSION));
		final boolean isDoubleSided = isDoubleSidedCheckboxComponent.isChecked();
		final int modelHeight = (int) Math.round(height * 2);

		if (previewModel == null || !previewModel.matches(modelHeight, width, depth, isDoubleSided)) {
			previewModel = new ModelLift1(modelHeight, width, depth, isDoubleSided);
		}

		final double maxDimension = Math.max(height, Math.max(width, depth));
		final float scale = (float) (3.0 / Math.max(2.0, maxDimension));

		matrixStack.pushPose();
		matrixStack.scale(scale, scale, scale);
		Drawing.rotateYRadians(matrixStack, (float) (Math.PI / 2 - lift.getAngle().angleRadians));
		Drawing.rotateXDegrees(matrixStack, 180);
		matrixStack.translate(0, height / 2.0, 0);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		Lighting.setupFor3DItems();
		try {
			previewModel.renderImmediate(matrixStack, Minecraft.getInstance().renderBuffers().bufferSource(), RenderLifts.getLiftResource(lift.getStyle()).getTexture(), IGui.DEFAULT_LIGHT, 0, 0);
		} finally {
			Lighting.setupForFlatItems();
			matrixStack.popPose();
		}
	}

	private LiftStyleSelectorScreen createLiftStyleSelectorScreen() {
		final ObjectImmutableList<LiftResource> allLiftResources = CustomResourceLoader.getLifts();
		final LiftStyleSelectorScreen liftStyleSelectorScreen = new LiftStyleSelectorScreen(liftStyles -> lift.setStyle(liftStyles.isEmpty() ? allLiftResources.getFirst().getId() : liftStyles.getFirst().getId()), this);
		liftStyleSelectorScreen.setAvailableList(allLiftResources);

		allLiftResources.forEach(liftResource -> {
			if (liftResource.getId().equals(lift.getStyle())) {
				liftStyleSelectorScreen.selectData(liftResource);
			}
		});

		return liftStyleSelectorScreen;
	}

	private static NumberInputComponent createNumberInput(UIContainer container, String prefix, double value, int min, int max, double step, boolean allowDecimal) {
		final NumberInputComponent numberInputComponent = (NumberInputComponent) new NumberInputComponent(min, max, step, allowDecimal, null)
			.setChildOf(container)
			.setY(new SiblingConstraint())
			.setWidth(new RelativeConstraint());

		numberInputComponent.setPrefix(prefix);
		numberInputComponent.setValue(value);
		return numberInputComponent;
	}
}
