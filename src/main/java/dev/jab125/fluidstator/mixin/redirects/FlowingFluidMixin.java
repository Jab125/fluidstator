package dev.jab125.fluidstator.mixin.redirects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.jab125.fluidstator.FluidStator;
import dev.jab125.fluidstator.extension.LevelWriterExtension;
import dev.jab125.fluidstator.extension.SpreadContextExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FlowingFluid.class)
public abstract class FlowingFluidMixin {
	@Shadow protected abstract void beforeDestroyingBlock(LevelAccessor levelAccessor, BlockPos blockPos, BlockState blockState);

	@Shadow protected abstract FluidState getNewLiquid(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState);

	@Shadow protected abstract int getSpreadDelay(Level level, BlockPos blockPos, FluidState fluidState, FluidState fluidState2);

	@Shadow protected abstract void spread(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState, FluidState fluidState);

	@WrapOperation(method = {"spread","getNewLiquid", "getSpread"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	private FluidState getFluidState(BlockState instance, Operation<FluidState> original, @Share("r") LocalRef<BlockPos> pos, @Local(argsOnly = true) ServerLevel blockAndTintGetter) {
		return blockAndTintGetter.getFluidState(pos.get());
	}

	@WrapOperation(method = {"spread","getNewLiquid", "getSpread"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
	private BlockState getBlockState(ServerLevel instance, BlockPos pos, Operation<BlockState> original, @Share("r")LocalRef<BlockPos> pos2) {
		pos2.set(pos);
		return original.call(instance, pos);
	}

	@Coerce
	@WrapOperation(method = "getSlopeDistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	private FluidState getFluidState(BlockState instance, Operation<FluidState> original, @Share("r") LocalRef<BlockPos> pos, @Share("q") LocalRef<SpreadContextExtension> blockAndTintGetter) {
		return blockAndTintGetter.get().fs$getFluidState(pos.get());
	}


	@Inject(method = "getSlopeDistance", at = @At("HEAD"))
	private void capture(LevelReader levelReader, BlockPos blockPos, int i, Direction direction, BlockState blockState, @Coerce Object spreadContext, CallbackInfoReturnable<Integer> cir, @Share("q") LocalRef<SpreadContextExtension> blockAndTintGetter) {
		blockAndTintGetter.set((SpreadContextExtension) spreadContext);
	}

	@Coerce
	@ModifyArg(method = "getSlopeDistance", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FlowingFluid$SpreadContext;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
	private BlockPos getBlockState(BlockPos blockPos, @Share("r")LocalRef<BlockPos> pos2) {
		pos2.set(blockPos);
		return blockPos;
	}

	@WrapOperation(method = "isWaterHole", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	private FluidState getFluidState(BlockState instance, Operation<FluidState> original, @Local(argsOnly = true, ordinal = 1) BlockPos blockPos2, @Local(argsOnly = true)BlockGetter b) {
		return b.getFluidState(blockPos2);
	}

	/**
	 * @author
	 * @reason
	 */
	@Overwrite
	private static boolean canHoldSpecificFluid(BlockGetter blockGetter, BlockPos blockPos, BlockState blockState, Fluid fluid) {
		if (blockState.getBlock() instanceof FenceGateBlock) return true;
		return !blockState.isCollisionShapeFullBlock(blockGetter, blockPos);
		//return !(blockState.getBlock() instanceof LiquidBlockContainer liquidBlockContainer) || liquidBlockContainer.canPlaceLiquid(null, blockGetter, blockPos, blockState, fluid);
	}

	/**
	 * @author
	 * @reason
	 */
	@Overwrite
	private static boolean canHoldAnyFluid(BlockState blockState) {
		boolean b = canHoldAnyFluid0(blockState);
		if (!b) {
			//System.out.println(blockState.getBlock() + " cannot hold fluid!");
		}
		return b ? b : blockState.blocksMotion() ? false : true;
		//if (blockState.getBlock() instanceof LiquidBlock a) return true;
		//return blockState.is(FluidStator.LIQUID_FLOWABLE);
//		Block block = blockState.getBlock();
//		if (block instanceof FenceGateBlock) return true;
//		if (block instanceof DoorBlock) return true;
//		if (block instanceof TrapDoorBlock) return true;
//		if (block instanceof LiquidBlockContainer) {
//			return true;
//		} else {
//			return blockState.blocksMotion()
//					? false : true;
//		}
	}

	private static boolean canHoldAnyFluid0(BlockState blockState) {
		if (blockState.getBlock() instanceof LiquidBlock a) return true;
		return blockState.is(FluidStator.LIQUID_FLOWABLE);
//		Block block = blockState.getBlock();
//		if (block instanceof FenceGateBlock) return true;
//		if (block instanceof DoorBlock) return true;
//		if (block instanceof TrapDoorBlock) return true;
//		if (block instanceof LiquidBlockContainer) {
//			return true;
//		} else {
//			return blockState.blocksMotion()
//					? false : true;
//		}
	}

	/**
	 * @author
	 * @reason
	 */
	@Overwrite
	public void spreadTo(LevelAccessor levelAccessor, BlockPos blockPos, BlockState blockState, Direction direction, FluidState fluidState) {
		if (!blockState.is(FluidStator.LIQUID_FLOWABLE)) {
			this.beforeDestroyingBlock(levelAccessor, blockPos, blockState);
			levelAccessor.setBlock(blockPos, fluidState.createLegacyBlock(), 3);
		}
		((LevelWriterExtension) levelAccessor).lw$setFluid(blockPos, fluidState, 3);
		levelAccessor.scheduleTick(blockPos, fluidState.getType(), fluidState.getType().getTickDelay(levelAccessor));
//		if (blockState.getBlock() instanceof LiquidBlockContainer liquidBlockContainer) {
//			liquidBlockContainer.placeLiquid(levelAccessor, blockPos, blockState, fluidState);
//		} else {
//			if (!blockState.isAir()) {
//				this.beforeDestroyingBlock(levelAccessor, blockPos, blockState);
//			}
//
//			levelAccessor.setBlock(blockPos, fluidState.createLegacyBlock(), 3);
//		}
	}

	/**
	 * @author
	 * @reason
	 */
	@Overwrite
	public void tick(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
		if (!fluidState.isSource()) {
			FluidState fluidState2 = this.getNewLiquid(serverLevel, blockPos, serverLevel.getBlockState(blockPos));
			int i = this.getSpreadDelay(serverLevel, blockPos, fluidState, fluidState2);
			if (fluidState2.isEmpty()) {
//				fluidState = fluidState2;
//				//blockState = Blocks.AIR.defaultBlockState();
//				((LevelWriterExtension) serverLevel).lw$setFluid(blockPos, Fluids.EMPTY.defaultFluidState(), 3);
//				blockState = serverLevel.getBlockState(blockPos);
//				serverLevel.setBlock(blockPos, serverLevel.getBlockState(blockPos), 3);
//				serverLevel.setBlockAndUpdate(blockPos, serverLevel.getBlockState(blockPos));
				fluidState = fluidState2;
				blockState = Blocks.AIR.defaultBlockState();
				BlockState blockState1 = serverLevel.getBlockState(blockPos);
				boolean b = !blockState1.isAir() && !(blockState1.getBlock() instanceof LiquidBlock);
				serverLevel.setBlock(blockPos, blockState, b ? 0 : 3);
				if (b)
					serverLevel.setBlock(blockPos, blockState1, 3);
			} else if (fluidState2 != fluidState) {
//				fluidState = fluidState2;
//				//blockState = fluidState2.createLegacyBlock();
//				((LevelWriterExtension) serverLevel).lw$setFluid(blockPos, fluidState2, 3);
//				serverLevel.setBlock(blockPos, serverLevel.getBlockState(blockPos), 3);
//				serverLevel.setBlockAndUpdate(blockPos, serverLevel.getBlockState(blockPos));
//				serverLevel.scheduleTick(blockPos, fluidState2.getType(), i);
				fluidState = fluidState2;
				blockState = fluidState2.createLegacyBlock();
				BlockState blockState1 = serverLevel.getBlockState(blockPos);
				boolean b = !blockState1.isAir() && !(blockState1.getBlock() instanceof LiquidBlock);
				serverLevel.setBlock(blockPos, blockState, b ? 0 : 3);
				if (b)
					serverLevel.setBlock(blockPos, blockState1, 3);
				serverLevel.scheduleTick(blockPos, fluidState2.getType(), i);
			}
		}

		this.spread(serverLevel, blockPos, blockState, fluidState);
	}
}
