package dev.jab125.fluidstator.extension;

import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.material.FluidState;

public interface LevelChunkSectionExtension {

	PalettedContainer<FluidState> fs$fluids();
	void fs$fluids0(PalettedContainer<FluidState> f);

	default FluidState fs$setFluidState(int i, int j, int k, FluidState blockState) {
		return this.fs$setFluidState(i, j, k, blockState, true);
	}

	FluidState fs$setFluidState(int i, int j, int k, FluidState blockState, boolean bl);
}
