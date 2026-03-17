package dev.jab125.fluidstator.mixin.redirects;

import com.mojang.blaze3d.Blaze3D;
import dev.jab125.fluidstator.FluidStator;
import dev.jab125.fluidstator.extension.BlockStateBaseExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.redstone.Orientation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin implements BlockStateBaseExtension {
	@Shadow public abstract Block getBlock();

	@Shadow private FluidState fluidState;

	@Shadow @Final private NoteBlockInstrument instrument;
	private static final Set<String> cls = new HashSet<>();
	/**
	 * @author
	 * @reason
	 */
	@Overwrite
	public FluidState getFluidState() {
		if (FluidStator.crashEagerly) {
			//if (getBlock() instanceof LiquidBlock) return fluidState
			try {
				throw new IllegalStateException();
			} catch (Throwable t) {
				FluidStator.LOGGER.error("ERROR!", t);
				Blaze3D.youJustLostTheGame();
				throw t;
			}
		} else {
			StackWalker instance = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);
			Optional<StackWalker.StackFrame> walk = instance.walk(s -> s.skip(1).findFirst());
			StackWalker.StackFrame stackFrame = walk.get();
			String str = stackFrame.getClassName() + "#" + stackFrame.getMethodName();
			if (cls.add(str)) {
				FluidStator.LOGGER.error(str + " is using BlockState#getFluidState()!");
			}
			return Fluids.EMPTY.defaultFluidState();
		}
	}

	@Override
	public FluidState fs$getFluidState0() {
		return this.fluidState;
	}

	@Inject(method = "updateShape", at = @At("HEAD"))
	void update(LevelReader levelReader, ScheduledTickAccess scheduledTickAccess, BlockPos blockPos, Direction direction, BlockPos blockPos2, BlockState blockState2, RandomSource randomSource, CallbackInfoReturnable<BlockState> cir) {
		// 		// if (blockState.getFluidState().isSource() || blockState2.getFluidState().isSource()) {
		//		//			scheduledTickAccess.scheduleTick(blockPos, blockState.getFluidState().getType(), this.fluid.getTickDelay(levelReader));
		//		//		}
		if (levelReader.getFluidState(blockPos).isSource() || levelReader.getFluidState(blockPos2).isSource()) {
			scheduledTickAccess.scheduleTick(blockPos, levelReader.getFluidState(blockPos).getType(), levelReader.getFluidState(blockPos).getType().getTickDelay(levelReader));
		}
	}

	@Inject(method = "handleNeighborChanged", at = @At("HEAD"))
	void update(Level level, BlockPos blockPos, Block block, Orientation orientation, boolean bl, CallbackInfo ci) {
		FluidState fluidState1 = level.getFluidState(blockPos);
		if (!fluidState1.isEmpty()) {
			level.scheduleTick(blockPos, fluidState1.getType(), fluidState1.getType().getTickDelay(level));
		}
	}
}
