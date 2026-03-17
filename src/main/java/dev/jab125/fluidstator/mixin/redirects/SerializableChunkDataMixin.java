package dev.jab125.fluidstator.mixin.redirects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.serialization.Codec;
import dev.jab125.fluidstator.extension.BlockStateBaseExtension;
import dev.jab125.fluidstator.extension.LevelChunkSectionExtension;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SerializableChunkData.class)
public abstract class SerializableChunkDataMixin {
	@Shadow
	private static void logErrors(ChunkPos chunkPos, int i, String string) {
	}

	@Unique
	private static final Codec<PalettedContainer<FluidState>> FLUID_STATE_CODEC = PalettedContainer.codecRW(
			Fluid.FLUID_STATE_REGISTRY, FluidState.CODEC, PalettedContainer.Strategy.SECTION_STATES, Fluids.EMPTY.defaultFluidState()
	);

	@WrapOperation(method = "parse", at = @At(value = "NEW", target = "net/minecraft/world/level/chunk/LevelChunkSection"))
	private static LevelChunkSection parse(PalettedContainer<BlockState> palettedContainer, PalettedContainerRO<Holder<Biome>> palettedContainerRO, Operation<LevelChunkSection> original, @Local(ordinal = 2) CompoundTag tag, @Local ChunkPos chunkPos) {
		int n = tag.getByteOr("Y", (byte)0);
		PalettedContainer<FluidState> palettedContainerF = tag.getCompound("fluid_states")
				.map(
						compoundTagx -> FLUID_STATE_CODEC.parse(NbtOps.INSTANCE, compoundTagx)
								.promotePartial(string -> logErrors(chunkPos, n, string))
								.getOrThrow(SerializableChunkData.ChunkReadException::new)
				)
				.orElseGet(() -> {
					PalettedContainer<FluidState> fluidStatePalettedContainer = new PalettedContainer<>(Fluid.FLUID_STATE_REGISTRY, Fluids.EMPTY.defaultFluidState(), PalettedContainer.Strategy.SECTION_STATES);
					palettedContainer.acquire();
					for (int x = 0; x < LevelChunkSection.SECTION_WIDTH; x++) {
						for (int z = 0; z < LevelChunkSection.SECTION_WIDTH; z++) {
							for (int y = 0; y < LevelChunkSection.SECTION_HEIGHT; y++) {
								FluidState fluidState = ((BlockStateBaseExtension) palettedContainer.get(x, y, z)).fs$getFluidState0();
								fluidStatePalettedContainer.set(x, y, z, fluidState);
							}
						}
					}
					palettedContainer.release();
					return fluidStatePalettedContainer;
				});

		LevelChunkSection call = original.call(palettedContainer, palettedContainerRO);
		((LevelChunkSectionExtension) call).fs$fluids0(palettedContainerF);

		return call;
		/// @see LevelChunkSectionMixin
	}

	@Inject(method = "write", at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;store(Ljava/lang/String;Lcom/mojang/serialization/Codec;Ljava/lang/Object;)V", ordinal = 1))
	void write(CallbackInfoReturnable<CompoundTag> cir, @Local(ordinal = 1) CompoundTag tag, @Local LevelChunkSection levelChunkSection ) {
		tag.store("fluid_states", FLUID_STATE_CODEC, ((LevelChunkSectionExtension) levelChunkSection).fs$fluids());
	}
}
