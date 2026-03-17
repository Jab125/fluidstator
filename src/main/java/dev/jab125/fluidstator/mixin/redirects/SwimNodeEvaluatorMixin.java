package dev.jab125.fluidstator.mixin.redirects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.jab125.fluidstator.FluidStator;
import dev.jab125.fluidstator.extension.PathfindingContextExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.SwimNodeEvaluator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SwimNodeEvaluator.class)
public abstract class SwimNodeEvaluatorMixin extends NodeEvaluator {
	@WrapOperation(method = "getPathTypeOfMob(Lnet/minecraft/world/level/pathfinder/PathfindingContext;IIILnet/minecraft/world/entity/Mob;)Lnet/minecraft/world/level/pathfinder/PathType;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	private FluidState getFluidState(BlockState instance, Operation<FluidState> original, @Local(ordinal = 0) BlockPos.MutableBlockPos pos) {
		return ((PathfindingContextExtension) this.currentContext).fs$getFluidState(pos);
	}
	@WrapOperation(method = "getPathTypeOfMob(Lnet/minecraft/world/level/pathfinder/PathfindingContext;IIILnet/minecraft/world/entity/Mob;)Lnet/minecraft/world/level/pathfinder/PathType;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;isPathfindable(Lnet/minecraft/world/level/pathfinder/PathComputationType;)Z", ordinal = 0))
	private boolean getFluidState2(BlockState instance, PathComputationType pathComputationType, Operation<Boolean> original, @Local FluidState fluidState) {
		try (var ignored = FluidStator.withFluidState(fluidState)) {
			return original.call(instance, pathComputationType);
		}
	}

	@WrapOperation(method = "getPathTypeOfMob(Lnet/minecraft/world/level/pathfinder/PathfindingContext;IIILnet/minecraft/world/entity/Mob;)Lnet/minecraft/world/level/pathfinder/PathType;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;isPathfindable(Lnet/minecraft/world/level/pathfinder/PathComputationType;)Z", ordinal = 1))
	private boolean getFluidState3(BlockState instance, PathComputationType pathComputationType, Operation<Boolean> original, @Local(ordinal = 0) BlockPos.MutableBlockPos pos) {
		try (var ignored = FluidStator.withFluidState(((PathfindingContextExtension) this.currentContext).fs$getFluidState(pos))) {
			return original.call(instance, pathComputationType);
		}
	}
}
