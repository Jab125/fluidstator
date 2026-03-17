package dev.jab125.fluidstator.mixin.cl;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.SourceFactor;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderPipeline.Builder.class)
public class RenderPipelinesMixin {
//	private static final BlendFunction TRANSLUCENT2 = new BlendFunction(
//			SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.DST_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA
//	);
//	@Inject(method = "withBlend", at = @At("HEAD"), cancellable = true, remap = false)
//	void we(BlendFunction blendFunction, CallbackInfoReturnable<RenderPipeline.Builder> cir, @Local(argsOnly = true)LocalRef<BlendFunction> gv) {
//		if (blendFunction == BlendFunction.TRANSLUCENT) gv.set(TRANSLUCENT2);
//		//cir.setReturnValue((RenderPipeline.Builder)(Object)this);
//	}

}
