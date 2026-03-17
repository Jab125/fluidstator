package dev.jab125.fluidstator.extension;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

public interface ChunkAccessExtension {
	@Nullable
	default FluidState fs$setFluidState(BlockPos blockPos, FluidState blockState) {
		return this.fs$setFluidState(blockPos, blockState, 3);
	}

	@Nullable FluidState fs$setFluidState(BlockPos blockPos, FluidState blockState, int i);
}
