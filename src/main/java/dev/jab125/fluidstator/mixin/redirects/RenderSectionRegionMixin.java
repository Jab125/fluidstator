package dev.jab125.fluidstator.mixin.redirects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.jab125.fluidstator.extension.SectionCopyExtension;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(RenderSectionRegion.class)
public class RenderSectionRegionMixin {
	@Coerce
	@WrapOperation(method = "getFluidState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/chunk/RenderSectionRegion;getSection(III)Lnet/minecraft/client/renderer/chunk/SectionCopy;"))
	Object up(RenderSectionRegion instance, int i, int j, int k, Operation<Object> original, @Share("r") LocalRef<SectionCopyExtension> extension) {
		Object call = original.call(instance, i, j, k);
		extension.set(((SectionCopyExtension) call));
		return call;
	}
	@WrapOperation(method = "getFluidState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	private FluidState getFluidState(BlockState instance, Operation<FluidState> original, @Share("r") LocalRef<SectionCopyExtension> extension, @Local(argsOnly = true) BlockPos pos) {
		return extension.get().fs$getFluidState(pos);
	}
}
