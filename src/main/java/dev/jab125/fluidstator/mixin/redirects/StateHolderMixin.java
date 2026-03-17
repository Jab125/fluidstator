package dev.jab125.fluidstator.mixin.redirects;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(StateHolder.class)
public class StateHolderMixin {
	@Inject(method = "hasProperty", at = @At("HEAD"), cancellable = true)
	void hasProeprty(Property<?> property, CallbackInfoReturnable<Boolean> cir) {
		if (property == BlockStateProperties.WATERLOGGED) cir.setReturnValue(false);
	}
}
