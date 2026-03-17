package dev.jab125.fluidstator.mixin.lw;

import dev.jab125.fluidstator.extension.ChunkAccessExtension;
import dev.jab125.fluidstator.extension.LevelChunkSectionExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ProtoChunk.class)
public abstract class ProtoChunkMixin extends ChunkAccess implements ChunkAccessExtension {


	public ProtoChunkMixin(ChunkPos chunkPos, UpgradeData upgradeData, LevelHeightAccessor levelHeightAccessor, Registry<Biome> registry, long l, @Nullable LevelChunkSection[] levelChunkSections, @Nullable BlendingData blendingData) {
		super(chunkPos, upgradeData, levelHeightAccessor, registry, l, levelChunkSections, blendingData);
	}

	@Shadow
	public abstract @Nullable BlockState setBlockState(BlockPos blockPos, BlockState blockState, int i);

	@Shadow public abstract BlockState getBlockState(BlockPos blockPos);

	@Override
	public @Nullable FluidState fs$setFluidState(BlockPos blockPos, FluidState blockState, int i) {
		int j = blockPos.getY();
		LevelChunkSection levelChunkSection = this.getSection(this.getSectionIndex(j));
		int k = blockPos.getX() & 15;
		int l = j & 15;
		int m = blockPos.getZ() & 15;
		FluidState fluidState = ((LevelChunkSectionExtension) levelChunkSection).fs$setFluidState(k, l, m, blockState);
		if (fluidState == blockState) return null;
		setBlockState(blockPos, getBlockState(blockPos), i);
		return fluidState;
	}
}
