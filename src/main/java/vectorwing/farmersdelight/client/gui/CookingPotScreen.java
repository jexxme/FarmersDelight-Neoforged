package vectorwing.farmersdelight.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;
import vectorwing.farmersdelight.common.utility.TextUtils;

import javax.annotation.ParametersAreNonnullByDefault;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ParametersAreNonnullByDefault
public class CookingPotScreen extends AbstractRecipeBookScreen<CookingPotMenu>
{
	private static final Identifier BACKGROUND_TEXTURE = Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "textures/gui/cooking_pot.png");
	private static final Rectangle HEAT_ICON = new Rectangle(47, 55, 17, 15);
	private static final Rectangle PROGRESS_ARROW = new Rectangle(89, 25, 0, 17);
	private static final int MEAL_DISPLAY_SLOT = 6;

	private boolean widthTooNarrow;

	public CookingPotScreen(CookingPotMenu screenContainer, Inventory inv, Component titleIn) {
		super(screenContainer, new CookingPotRecipeBookComponent(screenContainer), inv, titleIn);
	}

	@Override
	public void init() {
		super.init();
		this.widthTooNarrow = this.width < 379;
		this.titleLabelX = 28;
		if (!Configuration.ENABLE_COOKING_POT_RECIPE_BOOK.get()) {
			// Recipe book turned off in the config: hide it and remove its button
			((CookingPotRecipeBookComponent) this.recipeBookComponent).forceHide();
			this.leftPos = this.recipeBookComponent.updateScreenPosition(this.width, this.imageWidth);
			List.copyOf(this.children()).stream()
					.filter(widget -> widget instanceof net.minecraft.client.gui.components.ImageButton || widget == this.recipeBookComponent)
					.forEach(this::removeWidget);
			return;
		}
		this.setInitialFocus(this.recipeBookComponent);
	}

	@Override
	protected ScreenPosition getRecipeBookButtonPosition() {
		return new ScreenPosition(this.leftPos + 5, this.height / 2 - 49);
	}

	@Override
	public void containerTick() {
		super.containerTick();
		this.recipeBookComponent.tick();
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor gui, int mouseX, int mouseY) {
		if (this.hoveredSlot != null && this.hoveredSlot.index == MEAL_DISPLAY_SLOT && this.hoveredSlot.hasItem()) {
			this.renderMealDisplayTooltip(gui, this.hoveredSlot.getItem(), mouseX, mouseY);
		} else {
			super.extractTooltip(gui, mouseX, mouseY);
		}
		this.renderHeatIndicatorTooltip(gui, mouseX, mouseY);
	}

	private void renderHeatIndicatorTooltip(GuiGraphicsExtractor gui, int mouseX, int mouseY) {
		if (this.isHovering(HEAT_ICON.x, HEAT_ICON.y, HEAT_ICON.width, HEAT_ICON.height, mouseX, mouseY)) {
			String key = "cooking_pot." + (this.menu.isHeated() ? "heated" : "not_heated");
			gui.setTooltipForNextFrame(this.font, TextUtils.container(key), mouseX, mouseY);
		}
	}

	/** The meal's name, and what it is served on. */
	private void renderMealDisplayTooltip(GuiGraphicsExtractor gui, ItemStack mealStack, int mouseX, int mouseY) {
		if (!this.menu.getCarried().isEmpty()) {
			return;
		}
		List<Component> lines = new ArrayList<>();
		lines.add(Component.translatable(mealStack.getItem().getDescriptionId()).withStyle(mealStack.getRarity().getStyleModifier()));

		ItemStack containerStack = this.menu.blockEntity.getContainer();
		if (!containerStack.isEmpty()) {
			String container = Component.translatable(containerStack.getItem().getDescriptionId()).getString();
			lines.add(TextUtils.container("cooking_pot.served_on", container).withStyle(ChatFormatting.GRAY));
		}
		gui.setTooltipForNextFrame(this.font, lines, Optional.empty(), mealStack, mouseX, mouseY);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor gui, int mouseX, int mouseY) {
		super.extractLabels(gui, mouseX, mouseY);
		gui.text(this.font, this.playerInventoryTitle, 8, (this.imageHeight - 96 + 2), 4210752, false);
	}


	@Override
	public void extractBackground(GuiGraphicsExtractor gui, int mouseX, int mouseY, float a) {
		super.extractBackground(gui, mouseX, mouseY, a);
		// Render UI background

		//TODO i don't know the equivalent of this
		//RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		if (this.minecraft == null)
			return;

		gui.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND_TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

		// Render heat icon
		if (this.menu.isHeated()) {
			gui.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND_TEXTURE, this.leftPos + HEAT_ICON.x, this.topPos + HEAT_ICON.y, 176, 0, HEAT_ICON.width, HEAT_ICON.height, 256, 256);
		}

		// Render progress arrow
		int l = this.menu.getCookProgressionScaled();
		gui.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND_TEXTURE, this.leftPos + PROGRESS_ARROW.x, this.topPos + PROGRESS_ARROW.y, 176, 15, l + 1, PROGRESS_ARROW.height, 256, 256);
	}

	@Override
	protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
		return (!this.widthTooNarrow || !this.recipeBookComponent.isVisible()) && super.isHovering(x, y, width, height, mouseX, mouseY);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {

		if (this.recipeBookComponent.mouseClicked(event, doubleClick)) {
			this.setFocused(this.recipeBookComponent);
			return true;
		}
		return this.widthTooNarrow && this.recipeBookComponent.isVisible() || super.mouseClicked(event, doubleClick);
	}

	@Override
	protected boolean hasClickedOutside(double mouseX, double mouseY, int x, int y) {
		boolean flag = mouseX < (double) x || mouseY < (double) y || mouseX >= (double) (x + this.imageWidth) || mouseY >= (double) (y + this.imageHeight);
		return flag && this.recipeBookComponent.hasClickedOutside(mouseX, mouseY, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
	}

	@Override
	protected void slotClicked(Slot slot, int slotId, int buttonNum, ContainerInput containerInput) {
		super.slotClicked(slot, slotId, buttonNum, containerInput);
		this.recipeBookComponent.slotClicked(slot);
	}

	@Override
	public void recipesUpdated() {
		this.recipeBookComponent.recipesUpdated();
	}
}
