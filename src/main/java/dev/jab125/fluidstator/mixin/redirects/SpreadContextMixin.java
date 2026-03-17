package dev.jab125.fluidstator.mixin.redirects;

import dev.jab125.fluidstator.extension.SpreadContextExtension;
import it.unimi.dsi.fastutil.shorts.Short2ObjectFunction;
import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(targets = "net/minecraft/world/level/material/FlowingFluid$SpreadContext")
public abstract class SpreadContextMixin implements SpreadContextExtension {
	@Shadow protected abstract short getCacheKey(BlockPos blockPos);

	@Shadow @Final private BlockGetter level;
	@Unique
	private final Short2ObjectMap<FluidState> liquidStateCache = new Short2ObjectOpenHashMap<>();

	@Override
	public FluidState fs$getFluidState(BlockPos blockPos) {
		return this.fs$getFluidState(blockPos, this.getCacheKey(blockPos));
	}

	@Override
	public FluidState fs$getFluidState(BlockPos blockPos, short s) {
		return this.liquidStateCache.computeIfAbsent(s, (Short2ObjectFunction<? extends FluidState>)(sx -> this.level.getFluidState(blockPos)));
	}
}
