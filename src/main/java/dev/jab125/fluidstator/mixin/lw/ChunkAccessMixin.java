package dev.jab125.fluidstator.mixin.lw;

import dev.jab125.fluidstator.extension.ChunkAccessExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ChunkAccess.class)
public abstract class ChunkAccessMixin implements ChunkAccessExtension {
	@Override
	public abstract @Nullable FluidState fs$setFluidState(BlockPos blockPos, FluidState blockState, int i);
}
