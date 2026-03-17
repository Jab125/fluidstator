package dev.jab125.fluidstator.extension;


import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;

public interface PathfindingContextExtension {
	FluidState fs$getFluidState(BlockPos blockPos);
}
