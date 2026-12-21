package vectorwing.farmersdelight.common.block.entity.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import vectorwing.farmersdelight.common.block.CuttingBoardBlock;
import vectorwing.farmersdelight.common.block.entity.CuttingBoardBlockEntity;

import javax.annotation.ParametersAreNonnullByDefault;

/**
 * Uses the given item as a tool when facing a Cutting Board. Called for any item (see CuttingBoardDispenserMixin),
 * so it isn't one of the data-driven dispense behaviors, which belong to an item.
 */
@ParametersAreNonnullByDefault
public class CuttingBoardDispenseBehavior
{
	public static final CuttingBoardDispenseBehavior INSTANCE = new CuttingBoardDispenseBehavior();

	public final ItemStack dispense(BlockSource source, ItemStack stack) {
		boolean success = tryDispenseStackOnCuttingBoard(source, stack);
		Direction facing = source.state().getValue(DispenserBlock.FACING);
		source.level().levelEvent(success ? 1000 : 1001, source.pos(), 0); // dispenser sound
		source.level().levelEvent(2000, source.pos(), facing.get3DDataValue()); // dispenser smoke
		return stack;
	}

	/** @return true if the stack cut the item on the board. */
	public boolean tryDispenseStackOnCuttingBoard(BlockSource source, ItemStack stack) {
		Level level = source.level();
		BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
		return level.getBlockState(pos).getBlock() instanceof CuttingBoardBlock
				&& level.getBlockEntity(pos) instanceof CuttingBoardBlockEntity cuttingBoard
				&& !cuttingBoard.isEmpty()
				&& cuttingBoard.processStoredItemUsingTool(stack, null);
	}
}
