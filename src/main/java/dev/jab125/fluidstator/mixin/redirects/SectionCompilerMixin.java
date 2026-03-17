package dev.jab125.fluidstator.mixin.redirects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.chunk.RenderSectionRegion;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SpreadingSnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

import static dev.jab125.fluidstator.FluidStator.booleanThreadLocal;

@Mixin(SectionCompiler.class)
public abstract class SectionCompilerMixin {
	@Shadow protected abstract BufferBuilder getOrBeginLayer(Map<ChunkSectionLayer, BufferBuilder> map, SectionBufferBuilderPack sectionBufferBuilderPack, ChunkSectionLayer chunkSectionLayer);

	@Shadow @Final private BlockRenderDispatcher blockRenderer;

	@WrapOperation(method = "compile", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	private FluidState getFluidState(BlockState instance, Operation<FluidState> original, @Local(argsOnly = true) RenderSectionRegion renderSectionRegion, @Local(ordinal = 2) BlockPos pos, @Share("q")LocalRef<FluidState> state) {
		state.set(renderSectionRegion.getFluidState(pos));
		return renderSectionRegion.getFluidState(pos);
	}

//	@Inject(method = "compile", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/BlockRenderDispatcher;renderLiquid(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/BlockAndTintGetter;Lcom/mojang/blaze3d/vertex/VertexConsumer;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)V"))
//	void funnytex(SectionPos sectionPos, RenderSectionRegion renderSectionRegion, VertexSorting vertexSorting, SectionBufferBuilderPack sectionBufferBuilderPack, CallbackInfoReturnable<SectionCompiler.Results> cir,
//				  @Local(ordinal = 2) BlockPos blockPos3,
//				  @Share("q")LocalRef<FluidState> state2,
//				  @Local Map<ChunkSectionLayer, BufferBuilder> map
//	) {
//		if (!state2.get().is(Fluids.WATER)) return;
//		FluidState state = Fluids.WATER.defaultFluidState();
//		ChunkSectionLayer chunkSectionLayer = ItemBlockRenderTypes.getRenderLayer(state);
//		BufferBuilder bufferBuilder = this.getOrBeginLayer(map, sectionBufferBuilderPack, chunkSectionLayer);
//		booleanThreadLocal.set(true);
//		this.blockRenderer.renderLiquid(blockPos3, renderSectionRegion, bufferBuilder, state.createLegacyBlock(), state);
//		booleanThreadLocal.set(false);
//	}
}
