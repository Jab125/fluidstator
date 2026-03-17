package dev.jab125.fluidstator.mixin.redirects;

import dev.jab125.fluidstator.extension.PathfindingContextExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(PathfindingContext.class)
public class PathfindingContextMixin implements PathfindingContextExtension {
	@Shadow @Final private CollisionGetter level;

	@Override
	public FluidState fs$getFluidState(BlockPos blockPos) {
		return this.level.getFluidState(blockPos);
	}
}
