package dev.jab125.fluidstator.mixin.bw;

import dev.jab125.fluidstator.FluidStator;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
public class BiomeMixin {
	private static final boolean isEnabled = true;
	@Inject(method = "getWaterColor", at = @At("HEAD"), cancellable = true)
	void changeWaterColor(CallbackInfoReturnable<Integer> cir) {
		Integer biomeColor = FluidStator.BiomeColors.getWaterColor((Biome) (Object) this);
		if (!isEnabled || biomeColor == null) {
			return;
		}

		cir.setReturnValue(biomeColor);
	}

	@Inject(method = "getWaterFogColor", at = @At("HEAD"), cancellable = true)
	void changeWaterFogColor(CallbackInfoReturnable<Integer> cir) {
		Integer biomeColor = FluidStator.BiomeColors.getWaterFogColor((Biome) (Object) this);
		if (!isEnabled || biomeColor == null) {
			return;
		}

		cir.setReturnValue(biomeColor);
	}

	@Inject(method = "getFogColor", at = @At("HEAD"), cancellable = true)
	void changeFogColor(CallbackInfoReturnable<Integer> cir) {
		Integer biomeColor = FluidStator.BiomeColors.getFogColor((Biome) (Object) this);
		if (!isEnabled || biomeColor == null)  {
			return;
		}

		cir.setReturnValue(biomeColor);
	}

	@Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
	void changeSkyColor(CallbackInfoReturnable<Integer> cir) {
		Integer biomeColor = FluidStator.BiomeColors.getSkyColor((Biome) (Object) this);
		if (!isEnabled || biomeColor == null)  {
			return;
		}

		cir.setReturnValue(biomeColor);
	}
}