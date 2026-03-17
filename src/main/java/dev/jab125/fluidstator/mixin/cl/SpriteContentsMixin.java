package dev.jab125.fluidstator.mixin.cl;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.platform.NativeImage;
import dev.jab125.fluidstator.FluidStator;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpriteContents.class)
public class SpriteContentsMixin {
	@Shadow @Final private ResourceLocation name;

	@Inject(method = "<init>", at = @At(value = "CTOR_HEAD"))
	private void init(ResourceLocation resourceLocation, FrameSize frameSize, NativeImage nativeImage, ResourceMetadata resourceMetadata, CallbackInfo ci, @Local(argsOnly = true)LocalRef<NativeImage> img) {
		double mul = 1.0d;
		System.out.println(resourceLocation);
		if (ResourceLocation.withDefaultNamespace("block/slime_block").equals(resourceLocation)) mul = 0.5;
		else if (ResourceLocation.withDefaultNamespace("block/honey_block_top").equals(resourceLocation)) mul = 0.5;
		else if (ResourceLocation.withDefaultNamespace("block/honey_block_bottom").equals(resourceLocation)) mul = 0.5;
		else if (ResourceLocation.withDefaultNamespace("block/honey_block_bottom").equals(resourceLocation)) mul = 0.5;
//		else if (ResourceLocation.withDefaultNamespace("block/water_still").equals(resourceLocation)) mul = 0.6;
//		else if (ResourceLocation.withDefaultNamespace("block/water_flow").equals(resourceLocation)) mul = 0.6;

		if (mul == 1.0d) return;
		NativeImage nativeImage1 = new NativeImage(nativeImage.format(), nativeImage.getWidth(), nativeImage.getHeight(), false);
		nativeImage1.copyFrom(nativeImage);
		img.set(nativeImage = nativeImage1);
		for (int i = 0; i < nativeImage.getWidth(); i++) {
			for (int i1 = 0; i1 < nativeImage.getHeight(); i1++) {
				int pixel = nativeImage.getPixel(i, i1);
				int alpha = (int) (ARGB.alpha(pixel) * mul);
				pixel = ARGB.color(alpha, pixel);
				nativeImage.setPixel(i, i1, pixel);
			}
		}
	}

	@Inject(method = "increaseMipLevel", at = @At("HEAD"))
	private void inc(int i, CallbackInfo ci) {
		FluidStator.mmr = this.name;
	}
}
