package dev.jab125.fluidstator.mixin.redirects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.level.block.MultifaceSpreader;
import net.minecraft.world.level.block.SculkVeinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultifaceSpreader.DefaultSpreaderConfig.class)
public class MultifaceSpreaderDefaultSpreaderConfigMixin {
	@WrapOperation(method = "stateCanBeReplaced", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	private FluidState getFluidState(BlockState instance, Operation<FluidState> original) {
		return Fluids.EMPTY.defaultFluidState();
	}
}
