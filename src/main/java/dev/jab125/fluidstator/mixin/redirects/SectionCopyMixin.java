package dev.jab125.fluidstator.mixin.redirects;

import dev.jab125.fluidstator.extension.LevelChunkSectionExtension;
import dev.jab125.fluidstator.extension.SectionCopyExtension;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportDetail;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.levelgen.DebugLevelSource;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net/minecraft/client/renderer/chunk/SectionCopy")
public class SectionCopyMixin implements SectionCopyExtension {
	@Shadow @Final private boolean debug;
	@Shadow @Final private LevelHeightAccessor levelHeightAccessor;
	@Unique
	@Nullable
	private @Final @Mutable PalettedContainer<FluidState> fluidSection;
	@Inject(method = "<init>", at = @At("TAIL"))
	void inita(LevelChunk levelChunk, int i, CallbackInfo ci) {
		if (levelChunk instanceof EmptyLevelChunk) {
			this.fluidSection = null;
		} else {
			LevelChunkSection[] levelChunkSections = levelChunk.getSections();
			if (i >= 0 && i < levelChunkSections.length) {
				LevelChunkSection levelChunkSection = levelChunkSections[i];
				// TODO hasOnlyEmpty();
				this.fluidSection = levelChunkSection.hasOnlyAir() ? null : ((LevelChunkSectionExtension) levelChunkSection).fs$fluids().copy();
			} else {
				this.fluidSection = null;
			}
		}
	}

	@Override
	public FluidState fs$getFluidState(BlockPos blockPos) {
		int i = blockPos.getX();
		int j = blockPos.getY();
		int k = blockPos.getZ();
		if (this.debug) {
			FluidState blockState = null;
			if (j == 60) {
				blockState = Fluids.EMPTY.defaultFluidState();
			}

			if (j == 70) {
				blockState = Fluids.EMPTY.defaultFluidState(); // TODO
			}

			return blockState == null ? Fluids.EMPTY.defaultFluidState() : blockState;
		} else if (this.fluidSection == null) {
			return Fluids.EMPTY.defaultFluidState();
		} else {
			try {
				return this.fluidSection.get(i & 15, j & 15, k & 15);
			} catch (Throwable var8) {
				CrashReport crashReport = CrashReport.forThrowable(var8, "Getting fluid state");
				CrashReportCategory crashReportCategory = crashReport.addCategory("Fluid being got");
				crashReportCategory.setDetail("Location", () -> CrashReportCategory.formatLocation(this.levelHeightAccessor, i, j, k));
				throw new ReportedException(crashReport);
			}
		}
	}
}
