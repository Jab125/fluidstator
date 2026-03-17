package dev.jab125.fluidstator.mixin.redirects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.jab125.fluidstator.FluidStator;
import dev.jab125.fluidstator.client.FluidstatorClient;
import net.minecraft.client.renderer.block.LiquidBlockRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LiquidBlockRenderer.class)
public abstract class LiquidBlockRendererMixin {
	@Shadow public abstract void tesselate(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, VertexConsumer vertexConsumer, BlockState blockState, FluidState fluidState);

	@WrapOperation(method = {"tesselate", "getHeight(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;)F", "getHeight(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)F"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	private FluidState getFluidState(BlockState instance, Operation<FluidState> original, @Share("r")LocalRef<BlockPos> pos, @Local(argsOnly = true) BlockAndTintGetter blockAndTintGetter) {
		return blockAndTintGetter.getFluidState(pos.get());
	}

//	@Inject(method = "tesselate", at = @At("HEAD"), cancellable = true)
//	void dfunny(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, VertexConsumer vertexConsumer, BlockState blockState, FluidState fluidState, CallbackInfo ci) {
//		if (fluidState.is(Fluids.LAVA)) {
//			System.out.println("rendering funny water");
//			tesselate(blockAndTintGetter, blockPos, vertexConsumer, Fluids.WATER.defaultFluidState().createLegacyBlock(), Fluids.WATER.defaultFluidState());
//		}
//	}

	@WrapOperation(method = {"tesselate", "getHeight(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;)F", "getHeight(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)F"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/BlockAndTintGetter;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
	private BlockState getBlockState(BlockAndTintGetter instance, BlockPos pos, Operation<BlockState> original, @Share("r")LocalRef<BlockPos> pos2) {
		pos2.set(pos);
		return original.call(instance, pos);
	}

	@WrapOperation(method = "tesselate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/BiomeColors;getAverageWaterColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I"))
	int disableTin(BlockAndTintGetter blockAndTintGetter, BlockPos blockPos, Operation<Integer> original, @Local TextureAtlasSprite[] sprites) {
//		if (FluidStator.booleanThreadLocal.get()) {
//			System.out.println("trolololol");
//			sprites[0] = FluidstatorClient.WATER_STILL.sprite();
//			sprites[1] = FluidstatorClient.WATER_FLOW.sprite();
//			return 16777215;
//		}
		return original.call(blockAndTintGetter, blockPos);
	}

	// Lnet/minecraft/world/level/BlockAndTintGetter;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;
}
