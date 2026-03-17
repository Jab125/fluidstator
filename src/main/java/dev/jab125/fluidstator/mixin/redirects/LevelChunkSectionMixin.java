package dev.jab125.fluidstator.mixin.redirects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.jab125.fluidstator.FluidStator;
import dev.jab125.fluidstator.extension.BlockStateBaseExtension;
import dev.jab125.fluidstator.extension.LevelChunkSectionExtension;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunkSection.class)
public abstract class LevelChunkSectionMixin implements LevelChunkSectionExtension {
	@Shadow private short tickingFluidCount;

	@Shadow public abstract BlockState setBlockState(int i, int j, int k, BlockState blockState, boolean bl);

	@Shadow public abstract BlockState getBlockState(int i, int j, int k);

	@Unique
	private @Final @Mutable PalettedContainer<FluidState> fluids;
	@Override
	public PalettedContainer<FluidState> fs$fluids() {
		return fluids;
	}

	@Override
	public void fs$fluids0(PalettedContainer<FluidState> f) {
		this.fluids = f;
	}

	@WrapOperation(method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
	FluidState getFluidState(BlockState instance, Operation<FluidState> original) {
		return Fluids.EMPTY.defaultFluidState();
	}

	@Inject(method = "<init>(Lnet/minecraft/world/level/chunk/LevelChunkSection;)V", at = @At("TAIL"))
	void iniot(LevelChunkSection levelChunkSection, CallbackInfo ci) {
		this.fluids = ((LevelChunkSectionExtension) levelChunkSection).fs$fluids().copy();
	}

	@Inject(method = "<init>(Lnet/minecraft/core/Registry;)V", at = @At("TAIL"))
	void io(Registry<Biome> registry, CallbackInfo ci) {
		this.fluids = new PalettedContainer<>(Fluid.FLUID_STATE_REGISTRY, Fluids.EMPTY.defaultFluidState(), PalettedContainer.Strategy.SECTION_STATES);
	}

//	@Inject(method = "<init>(Lnet/minecraft/world/level/chunk/PalettedContainer;Lnet/minecraft/world/level/chunk/PalettedContainerRO;)V", at = @At("TAIL"))
//	void a(PalettedContainer palettedContainer, PalettedContainerRO palettedContainerRO, CallbackInfo ci) {
//		// TODO
//		this.fluids = new PalettedContainer<>(Fluid.FLUID_STATE_REGISTRY, Fluids.EMPTY.defaultFluidState(), PalettedContainer.Strategy.SECTION_STATES);
//	}

	@Inject(method = "getFluidState", at = @At("HEAD"), cancellable = true)
	void getFluidState(int i, int j, int k, CallbackInfoReturnable<FluidState> cir) {
		cir.setReturnValue(this.fluids.get(i, j, k));
	}


	@Override
	public FluidState fs$setFluidState(int i, int j, int k, FluidState fluidState, boolean bl) {
		FluidState fluidState2;
		if (bl) {
			fluidState2 = this.fluids.getAndSet(i, j, k, fluidState);
		} else {
			fluidState2 = this.fluids.getAndSetUnchecked(i, j, k, fluidState);
		}
		BlockState bs;
		BlockState blockState = this.getBlockState(i, j, k);
		if (blockState.isAir()) {
		//	System.out.println("FLUID REPLACING AIR AT " + i + "," + j + "," + k);
			bs = fluidState.createLegacyBlock();
		} else if (blockState.getBlock() instanceof LiquidBlock liquidBlock && fluidState.isEmpty()) {
			System.out.println("LIQUID BLOCK IS TURNING INTO AIR AT " + i + "," + j + "," + k);
			bs = Blocks.AIR.defaultBlockState();
		} else {
			bs = this.getBlockState(i, j, k);
		}
	//	System.out.println("FLUID STATE SETTING BLOCK at "+ i + "," + j + "," + k + " to " + bs.getBlock());
		this.setBlockState(i, j, k, bs, bl);
		this.tickingFluidCount++;
		return fluidState2;
	}

	@Inject(method = "setBlockState(IIILnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;", at = @At("HEAD"), cancellable = true)
	void setBs(int i, int j, int k, BlockState blockState, boolean bl, CallbackInfoReturnable<BlockState> cir) {
		boolean source = this.fluids.get(i, j, k).isSource();
		if (blockState.getBlock() instanceof LiquidBlock block) {
			//System.out.println("LIQUID BLOCK BEING PLACED AT " + i + "," + j + "," + k);
			FluidState fluidState;
			FluidState fluidState2;
			if (bl) {
				fluidState = ((BlockStateBaseExtension) blockState).fs$getFluidState0();
				fluidState2 = this.fluids.getAndSet(i, j, k, fluidState);
			} else {
				fluidState = ((BlockStateBaseExtension) blockState).fs$getFluidState0();
				fluidState2 = this.fluids.getAndSetUnchecked(i, j, k, fluidState);
			}
//			if (!fluidState.isEmpty()) {
//				this.tickingFluidCount--;
//			}
//
//
//			if (!fluidState2.isEmpty()) {
//				this.tickingFluidCount++;
//			}
//			cir.setReturnValue(fluidState2.createLegacyBlock());
		} else if (blockState.isAir()) {
			FluidState fluidState;
			FluidState fluidState2;
			if (bl) {
				fluidState = Fluids.EMPTY.defaultFluidState();
				fluidState2 = this.fluids.getAndSet(i, j, k, fluidState);
			} else {
				fluidState = Fluids.EMPTY.defaultFluidState();
				fluidState2 = this.fluids.getAndSetUnchecked(i, j, k, fluidState);
			}
		} else if ((source && !blockState.is(FluidStator.LIQUID_STATIONARY)) || (!source && !blockState.is(FluidStator.LIQUID_FLOWABLE)) || (blockState.getBlock() instanceof SlabBlock slabBlock && SlabType.DOUBLE.equals(blockState.getValue(SlabBlock.TYPE)))) {
			FluidState fluidState;
			FluidState fluidState2;
			if (bl) {
				fluidState = Fluids.EMPTY.defaultFluidState();
				fluidState2 = this.fluids.getAndSet(i, j, k, fluidState);
			} else {
				fluidState = Fluids.EMPTY.defaultFluidState();
				fluidState2 = this.fluids.getAndSetUnchecked(i, j, k, fluidState);
			}
		}
	}

	@Inject(method = "read", at = @At("TAIL"))
	void a(FriendlyByteBuf friendlyByteBuf, CallbackInfo ci) {
		this.fluids.read(friendlyByteBuf);
	}
	@Inject(method = "write", at = @At("TAIL"))
	void a2(FriendlyByteBuf friendlyByteBuf, CallbackInfo ci) {
		this.fluids.write(friendlyByteBuf);
	}

	@Inject(method = "getSerializedSize", at = @At("RETURN"), cancellable = true)
	void getSS(CallbackInfoReturnable<Integer> cir) {
		int returnValueI = cir.getReturnValueI();
		cir.setReturnValue(returnValueI + this.fluids.getSerializedSize());
	}

	@Inject(method = "acquire", at = @At("RETURN"))
	void acquire(CallbackInfo ci) {
		this.fluids.acquire();
	}
	@Inject(method = "release", at = @At("RETURN"))
	void release(CallbackInfo ci) {
		this.fluids.release();
	}
}
