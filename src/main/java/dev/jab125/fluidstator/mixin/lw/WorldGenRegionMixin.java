package dev.jab125.fluidstator.mixin.lw;

import dev.jab125.fluidstator.extension.LevelWriterExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(WorldGenRegion.class)
public class WorldGenRegionMixin implements LevelWriterExtension {
	@Override
	public boolean lw$setFluid(BlockPos pos, FluidState newState, int flags) {
		return false;
	}

	@Override
	public boolean lw$removeFluid(BlockPos pos, boolean isMoving) {
		return false;
	}
}
