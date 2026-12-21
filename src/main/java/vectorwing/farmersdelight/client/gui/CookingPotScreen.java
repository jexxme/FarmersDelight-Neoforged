package vectorwing.farmersdelight.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import vectorwing.farmersdelight.common.Configuration;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.block.entity.container.CookingPotMenu;
import vectorwing.farmersdelight.common.utility.TextUtils;

import javax.annotation.ParametersAreNonnullByDefault;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@ParametersAreNonnullByDefault
public class CookingPotScreen extends AbstractRecipeBookScreen<CookingPotMenu>
{
	private static final Identifier BACKGROUND_TEXTURE = Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "textures/gui/cooking_pot.png");
	private static final Rectangle HEAT_ICON = new Rectangle(47, 55, 17, 15);
	private static final Rectangle PROGRESS_ARROW = new Rectangle(89, 25, 0, 17);
	private static final int MEAL_DISPLAY_SLOT = 6;

	public CookingPotScreen(CookingPotMenu screenContainer, Inventory inv, Component titleIn) {
		super(screenContainer, new CookingPotRecipeBookComponent(screenContainer), inv, titleIn);
	}

	@Override
	public void init() {
		super.init();
		this.titleLabelX = 28;
		if (!Configuration.ENABLE_COOKING_POT_RECIPE_BOOK.get()) {
			// Recipe book turned off in the config: hide it and remove its button
			((CookingPotRecipeBookComponent) this.recipeBookComponent).forceHide();
			this.updateScreenPositions();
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
	protected void updateSlotWidgets() {
		SlotWidget.TooltipProvider defaultTooltip = SlotWidget.defaultTooltipWithCustomEmpty(this.minecraft, this.recipeBookComponent::getGhostSlotTooltip);
		SlotWidget.TooltipProvider mealTooltip = new SlotWidget.TooltipProvider()
		{
			@Override
			public Tooltip forFilledSlot(Slot slot, ItemStack contents) {
				return createMealTooltip(contents);
			}

			@Override
			@Nullable
			public Tooltip forEmptySlot(Slot slot) {
				return defaultTooltip.forEmptySlot(slot);
			}
		};

		List<SlotWidget> widgets = new ArrayList<>();
		for (Slot slot : this.menu.slots) {
			widgets.add(new SlotWidget(slot, this.minecraft, this.imageWidth, this.leftPos, this.topPos, slot.index == MEAL_DISPLAY_SLOT ? mealTooltip : defaultTooltip));
		}
		this.setSlotWidgets(widgets);
	}

	/** The meal's name, and what it is served on. */
	private Tooltip createMealTooltip(ItemStack mealStack) {
		List<Component> lines = new ArrayList<>();
		lines.add(Component.translatable(mealStack.getItem().getDescriptionId()).withStyle(mealStack.getRarity().getStyleModifier()));

		ItemStack containerStack = this.menu.blockEntity.getContainer();
		if (!containerStack.isEmpty()) {
			String container = Component.translatable(containerStack.getItem().getDescriptionId()).getString();
			lines.add(TextUtils.container("cooking_pot.served_on", container).withStyle(ChatFormatting.GRAY));
		}
		return Tooltip.createForItem(lines, mealStack);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor gui) {
		super.extractRenderState(gui);
		this.renderHeatIndicatorTooltip(gui, gui.mouseX(), gui.mouseY());
	}

	private void renderHeatIndicatorTooltip(GuiGraphicsExtractor gui, int mouseX, int mouseY) {
		if (this.isHovering(HEAT_ICON.x, HEAT_ICON.y, HEAT_ICON.width, HEAT_ICON.height, mouseX, mouseY)) {
			String key = "cooking_pot." + (this.menu.isHeated() ? "heated" : "not_heated");
			gui.setTooltipForNextFrame(this.font, TextUtils.container(key), mouseX, mouseY);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor gui) {
		super.extractLabels(gui);
		gui.text(this.font, this.playerInventoryTitle, 8, (this.imageHeight - 96 + 2), 4210752, false);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor gui) {
		super.extractBackground(gui);
		// Render UI background

		//TODO i don't know the equivalent of this
		//RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		if (this.minecraft == null)
			return;

		gui.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

		// Render heat icon
		if (this.menu.isHeated()) {
			gui.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, this.leftPos + HEAT_ICON.x, this.topPos + HEAT_ICON.y, 176, 0, HEAT_ICON.width, HEAT_ICON.height, 256, 256);
		}

		// Render progress arrow
		int l = this.menu.getCookProgressionScaled();
		gui.blit(GuiPipeline.TEXTURED, BACKGROUND_TEXTURE, this.leftPos + PROGRESS_ARROW.x, this.topPos + PROGRESS_ARROW.y, 176, 15, l + 1, PROGRESS_ARROW.height, 256, 256);
	}

	@Override
	protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
		return (!this.recipeBookComponent.isWidthTooNarrow() || !this.recipeBookComponent.isVisible()) && super.isHovering(x, y, width, height, mouseX, mouseY);
	}
}
