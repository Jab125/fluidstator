package dev.jab125.fluidstator.mixin.lw;

import dev.jab125.fluidstator.extension.ChunkAccessExtension;
import dev.jab125.fluidstator.extension.LevelWriterExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.entity.UUIDLookup;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(Level.class)
public abstract class LevelMixin implements LevelWriterExtension, LevelAccessor, UUIDLookup<Entity>, AutoCloseable {
	@Shadow @Final public boolean isClientSide;

	@Shadow public abstract boolean isDebug();

	@Shadow public abstract LevelChunk getChunkAt(BlockPos blockPos);

	@Shadow public abstract FluidState getFluidState(BlockPos blockPos);

	@Shadow public abstract void setBlocksDirty(BlockPos blockPos, BlockState blockState, BlockState blockState2);

	@Shadow public abstract boolean setBlock(BlockPos blockPos, BlockState blockState, int i);

	@Shadow public abstract BlockState getBlockState(BlockPos blockPos);

	@Shadow public abstract void sendBlockUpdated(BlockPos blockPos, BlockState blockState, BlockState blockState2, int i);

	@Override
	public boolean lw$setFluid(BlockPos blockPos, FluidState newState, int flags) {
		BlockState blockState = getBlockState(blockPos);
		if (this.isOutsideBuildHeight(blockPos)) {
			return false;
		} else if (!this.isClientSide && this.isDebug()) {
			return false;
		}
		LevelChunk levelChunk = this.getChunkAt(blockPos);
		//Block block = blockState.getBlock();
		FluidState blockState2 = ((ChunkAccessExtension) levelChunk).fs$setFluidState(blockPos, newState, flags);
		if (blockState2 == null) {
			return false;
		} else {
			this.setBlocksDirty(blockPos, blockState, getBlockState(blockPos));
		}
		if ((flags & 2) != 0
			&& (!this.isClientSide || (flags & 4) == 0)
			&& (this.isClientSide || levelChunk.getFullStatus() != null && levelChunk.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING))) {
			this.sendBlockUpdated(blockPos, blockState, getBlockState(blockPos), flags);
		}
		return this.setBlock(blockPos, getBlockState(blockPos), flags) || true;
	}

	@Override
	public boolean lw$removeFluid(BlockPos pos, boolean isMoving) {
		return false;
	}
}
