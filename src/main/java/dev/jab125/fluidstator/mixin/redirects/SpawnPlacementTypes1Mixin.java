package dev.jab125.fluidstator.mixin.redirects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net/minecraft/world/entity/SpawnPlacementTypes$1")
public abstract class SpawnPlacementTypes1Mixin {
	@WrapOperation(method = "isValidEmptySpawnBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	FluidState getFluidState(BlockState instance, Operation<FluidState> original, @Local(argsOnly = true) LevelReader reader, @Local(argsOnly = true) BlockPos pos) {
		return reader.getFluidState(pos);
	}
}
