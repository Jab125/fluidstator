package dev.jab125.fluidstator.mixin.nw;

import dev.jab125.fluidstator.extension.ClientLevelExtension;
import dev.jab125.fluidstator.extension.LevelWriterExtension;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.WritableLevelData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin extends Level implements ClientLevelExtension {
	@Shadow @Final private BlockStatePredictionHandler blockStatePredictionHandler;

	protected ClientLevelMixin(WritableLevelData writableLevelData, ResourceKey<Level> resourceKey, RegistryAccess registryAccess, Holder<DimensionType> holder, boolean bl, boolean bl2, long l, int i) {
		super(writableLevelData, resourceKey, registryAccess, holder, bl, bl2, l, i);
	}

	@Override
	public void fs$setServerVerifiedFluidState(BlockPos blockPos, FluidState fluidState, int i) {
		/* TODO if (!this.blockStatePredictionHandler.updateKnownServerState(blockPos, blockState))*/ {
			((LevelWriterExtension)this).lw$setFluid(blockPos, fluidState, i);
			//super.setBlock(blockPos, blockState, i, 512);
		}
	}
}
