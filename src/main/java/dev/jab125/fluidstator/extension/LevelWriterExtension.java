package dev.jab125.fluidstator.extension;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;

public interface LevelWriterExtension {
	boolean lw$setFluid(BlockPos pos, FluidState newState, int flags);
	default boolean lw$setFluid(BlockPos pos, FluidState newState) {
		return this.lw$setFluid(pos, newState, 512);
	}
	boolean lw$removeFluid( BlockPos pos, boolean isMoving);
}
