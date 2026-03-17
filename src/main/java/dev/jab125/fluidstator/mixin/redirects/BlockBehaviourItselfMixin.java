package dev.jab125.fluidstator.mixin.redirects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.jab125.fluidstator.FluidStator;
import net.minecraft.world.level.block.BarrierBlock;
import net.minecraft.world.level.block.GlowLichenBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin({
		BlockBehaviour.class
})
public class BlockBehaviourItselfMixin {
	@WrapOperation(method = "isPathfindable", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	FluidState getFluidState(BlockState instance, Operation<FluidState> original) {
		return Optional.ofNullable(FluidStator.IS_FINDABLE_FLUIDSTATE.get()).orElse(Fluids.EMPTY.defaultFluidState());
	}
}
