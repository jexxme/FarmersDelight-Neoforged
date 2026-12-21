package vectorwing.farmersdelight.common.block.entity.container;


import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.world.level.Level;
import vectorwing.farmersdelight.common.block.entity.inventory.RecipeWrapper;
import vectorwing.farmersdelight.common.crafting.CookingPotRecipe;
import java.util.List;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;
import vectorwing.farmersdelight.FarmersDelight;
import vectorwing.farmersdelight.common.block.entity.CookingPotBlockEntity;
import vectorwing.farmersdelight.common.registry.ModBlocks;
import vectorwing.farmersdelight.common.registry.ModMenuTypes;
import vectorwing.farmersdelight.common.tag.ModTags;

import java.util.Objects;

public class CookingPotMenu extends RecipeBookMenu
{
	public static final Identifier EMPTY_CONTAINER_SLOT_BOWL = Identifier.fromNamespaceAndPath(FarmersDelight.MODID, "container/slot/bowl");

	public static final int INDEX_MEAL = 6;
	public static final int INDEX_CONTAINER = 7;
	public static final int INDEX_OUTPUT = 8;

	public final CookingPotBlockEntity blockEntity;
	public final ItemStacksResourceHandler inventory;
	private final ContainerData cookingPotData;
	private final ContainerLevelAccess canInteractWithCallable;
	protected final Level level;

	public CookingPotMenu(final int windowId, final Inventory playerInventory, final FriendlyByteBuf data) {
		this(windowId, playerInventory, getBlockEntity(playerInventory, data), new SimpleContainerData(4));
	}

	public CookingPotMenu(final int windowId, final Inventory playerInventory, final CookingPotBlockEntity blockEntity, ContainerData cookingPotData) {
		super(ModMenuTypes.COOKING_POT.get(), windowId);
		this.blockEntity = blockEntity;
		this.inventory = blockEntity.getInventory();
		this.cookingPotData = cookingPotData;
		this.level = playerInventory.player.level();
		this.canInteractWithCallable = ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos());

		// Ingredient Slots - 2 Rows x 3 Columns
		int startX = 8;
		int startY = 18;
		int inputStartX = 30;
		int inputStartY = 17;
		int borderSlotSize = 18;
		for (int row = 0; row < 2; ++row) {
			for (int column = 0; column < 3; ++column) {
				this.addSlot(new ResourceHandlerSlot(inventory, inventory::set, (row * 3) + column,
						inputStartX + (column * borderSlotSize),
						inputStartY + (row * borderSlotSize), Slot.Section.INPUT));
			}
		}

		// Meal Display
		this.addSlot(new CookingPotMealSlot(inventory, 6, 124, 26));

		// Bowl Input
		Slot bowlSlot = new ResourceHandlerSlot(inventory, inventory::set, 7, 92, 55, Slot.Section.SECOND_INPUT);
		bowlSlot.setBackground(EMPTY_CONTAINER_SLOT_BOWL);
		this.addSlot(bowlSlot);

		// Bowl Output
		this.addSlot(new CookingPotResultSlot(playerInventory.player, blockEntity, inventory, 8, 124, 55));

		// Main Player Inventory
		int startPlayerInvY = startY * 4 + 12;
		for (int row = 0; row < 3; ++row) {
			for (int column = 0; column < 9; ++column) {
				this.addSlot(new Slot(playerInventory, 9 + (row * 9) + column, startX + (column * borderSlotSize),
						startPlayerInvY + (row * borderSlotSize), Slot.Section.INVENTORY));
			}
		}

		// Hotbar
		for (int column = 0; column < 9; ++column) {
			this.addSlot(new Slot(playerInventory, column, startX + (column * borderSlotSize), 142, Slot.Section.HOTBAR));
		}

		this.addDataSlots(cookingPotData);
	}

	private static CookingPotBlockEntity getBlockEntity(final Inventory playerInventory, final FriendlyByteBuf data) {
		Objects.requireNonNull(playerInventory, "playerInventory cannot be null");
		Objects.requireNonNull(data, "data cannot be null");
		final BlockEntity blockEntity = playerInventory.player.level().getBlockEntity(data.readBlockPos());
		if (blockEntity instanceof CookingPotBlockEntity cookingPot) {
			return cookingPot;
		}
		throw new IllegalStateException("Block entity is not correct! " + blockEntity);
	}

	@Override
	public boolean stillValid(Player playerIn) {
		return stillValid(canInteractWithCallable, playerIn, ModBlocks.COOKING_POT.get());
	}

	@Override
	public ItemStack quickMoveStack(Player playerIn, int index) {
		int indexInventoryStart = INDEX_OUTPUT + 1;
		int indexInventoryEnd = indexInventoryStart + 36;
		ItemStack slotStackCopy = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot.hasItem()) {
			ItemStack slotStack = slot.getItem();
			slotStackCopy = slotStack.copy();
			if (index == INDEX_OUTPUT) {
				if (!this.moveItemStackTo(slotStack, indexInventoryStart, indexInventoryEnd, true)) {
					return ItemStack.EMPTY;
				}
				slot.onQuickCraft(slotStack, slotStackCopy);
			} else if (index > INDEX_OUTPUT) {
				if (slotStack.is(ModTags.Items.SERVING_CONTAINERS) || slotStack.is(blockEntity.getContainer().getItem())) {
					if (!this.moveItemStackTo(slotStack, INDEX_CONTAINER, INDEX_OUTPUT, false)) {
						return ItemStack.EMPTY;
					}
				} else if (!this.moveItemStackTo(slotStack, 0, INDEX_MEAL, false)) {
					return ItemStack.EMPTY;
				}
			} else if (!this.moveItemStackTo(slotStack, indexInventoryStart, indexInventoryEnd, false)) {
				return ItemStack.EMPTY;
			}

			if (slotStack.isEmpty()) {
				slot.set(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}

			if (slotStack.getCount() == slotStackCopy.getCount()) {
				return ItemStack.EMPTY;
			}

			slot.onTake(playerIn, slotStack);
		}
		return slotStackCopy;
	}

	public int getCookProgressionScaled() {
		int i = this.cookingPotData.get(0);
		int j = this.cookingPotData.get(1);
		return j != 0 && i != 0 ? i * 24 / j : 0;
	}

	public boolean isHeated() {
		return blockEntity.isHeated();
	}


	public int getResultSlotIndex() {
		return 7;
	}

	public int getGridWidth() {
		return 3;
	}

	public int getGridHeight() {
		return 2;
	}

	public int getSize() {
		return 7;
	}

	@Override
	public PostPlaceAction handlePlacement(boolean useMaxItems, boolean allowDroppingItemsToClear, RecipeHolder<?> recipe, ServerLevel level, Inventory playerInventory) {
		if (!(recipe.value() instanceof CookingPotRecipe)) {
			return PostPlaceAction.NOTHING;
		}
		@SuppressWarnings("unchecked")
		RecipeHolder<CookingPotRecipe> cookingRecipe = (RecipeHolder<CookingPotRecipe>) recipe;
		List<Slot> inputSlots = slots.subList(0, INDEX_MEAL);
		return ServerPlaceRecipe.placeRecipe(new ServerPlaceRecipe.CraftingMenuAccess<CookingPotRecipe>()
		{
			@Override
			public void fillCraftSlotsStackedContents(StackedItemContents stackedContents) {
				CookingPotMenu.this.fillCraftSlotsStackedContents(stackedContents);
			}

			@Override
			public void clearCraftingContent() {
				for (Slot slot : inputSlots) {
					slot.set(ItemStack.EMPTY);
				}
			}

			@Override
			public boolean recipeMatches(RecipeHolder<CookingPotRecipe> holder) {
				return holder.value().matches(new RecipeWrapper(inventory), level);
			}
		}, 3, 2, inputSlots, inputSlots, playerInventory, cookingRecipe, useMaxItems, allowDroppingItemsToClear);
	}

	@Override
	public void fillCraftSlotsStackedContents(StackedItemContents helper) {
		// Only the ingredient slots: the meal, container and output slots are not ingredients for the recipe book
		for (int i = 0; i < INDEX_MEAL; i++) {
			helper.accountSimpleStack(inventory.getResource(i).toStack(inventory.getAmountAsInt(i)));
		}
	}

	@Override
	public RecipeBookType getRecipeBookType() {
		return RecipeBookType.valueOf("FARMERSDELIGHT_COOKING");
	}
}
