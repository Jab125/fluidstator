package dev.jab125.fluidstator.mixin.cl;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.NativeImage;
import dev.jab125.fluidstator.FluidStator;
import net.minecraft.client.renderer.texture.MipmapGenerator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MipmapGenerator.class)
public class MipmapGeneratorMixin {
	@Inject(method = "alphaBlend", at = @At("RETURN"), cancellable = true)
	private static void alphaBlend(int i, int j, int k, int l, boolean bl, CallbackInfoReturnable<Integer> cir) {
		int returnValueI = cir.getReturnValueI();
		int a = ARGB.alpha(returnValueI) == 0 ? 0 : 255;
		cir.setReturnValue(ARGB.color( a, returnValueI));
	}

	@Definition(id = "nativeImages2", local = @Local(type = NativeImage[].class, ordinal = 1))
	@Expression("nativeImages2[?] = ?")
	@WrapOperation(method = "generateMipLevels", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static void wat(NativeImage[] array, int index, NativeImage value, Operation<Void> original) {
		if (ResourceLocation.withDefaultNamespace("block/water_overlay").equals(FluidStator.mmr) || ResourceLocation.withDefaultNamespace("block/water_still").equals(FluidStator.mmr) || ResourceLocation.withDefaultNamespace("block/water_flow").equals(FluidStator.mmr)) {
			if (index == 1) {
				NativeImage nativeImage = array[0];
				for (int x = 0; x < nativeImage.getWidth(); x++) {
					for (int y = 0; y < nativeImage.getHeight(); y++) {
						int pixel = nativeImage.getPixel(x, y);
						// 0	62	236
						nativeImage.setPixel(x, y, ARGB.multiply(pixel, 0xff3938C9));
					}
				}
			}
		}
//		if (index == 1) {
//			NativeImage nativeImage = array[0];
//			for (int x = 0; x < nativeImage.getWidth(); x++) {
//				for (int y = 0; y < nativeImage.getHeight(); y++) {
//					int pixel = nativeImage.getPixel(x, y);
//					nativeImage.setPixel(x, y, ARGB.color(ARGB.alpha(pixel), ARGB.greyscale(pixel)));
//				}
//			}
//		}
		original.call(array, index, value);
	}
}
