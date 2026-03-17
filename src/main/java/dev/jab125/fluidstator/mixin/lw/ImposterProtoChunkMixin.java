package dev.jab125.fluidstator.mixin.lw;

import dev.jab125.fluidstator.extension.ChunkAccessExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ImposterProtoChunk.class)
public class ImposterProtoChunkMixin implements ChunkAccessExtension {
	@Shadow @Final private boolean allowWrites;

	@Shadow @Final private LevelChunk wrapped;

	@Override
	public @Nullable FluidState fs$setFluidState(BlockPos blockPos, FluidState blockState, int i) {
		return this.allowWrites ? ((ChunkAccessExtension) this.wrapped).fs$setFluidState(blockPos, blockState, i) : null;
	}
}
