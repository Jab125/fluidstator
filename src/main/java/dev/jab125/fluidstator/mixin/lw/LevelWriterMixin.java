package dev.jab125.fluidstator.mixin.lw;

import dev.jab125.fluidstator.extension.LevelWriterExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LevelWriter.class)
public interface LevelWriterMixin extends LevelWriterExtension {

}
