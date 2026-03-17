package dev.jab125.fluidstator.mixin.cf;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.jab125.fluidstator.networking.S2CFluidSectionBlocksUpdatePayload;
import dev.jab125.fluidstator.networking.S2CFluidUpdatePayload;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ChunkHolder.class)
public abstract class ChunkHolderMixin {
	@Shadow protected abstract void broadcast(List<ServerPlayer> list, Packet<?> packet);

	// Lnet/minecraft/server/level/ChunkHolder;broadcast(Ljava/util/List;Lnet/minecraft/network/protocol/Packet;)V
	@Inject(method = "broadcastChanges", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ChunkHolder;broadcast(Ljava/util/List;Lnet/minecraft/network/protocol/Packet;)V", ordinal = 1))
	void brc(LevelChunk levelChunk, CallbackInfo ci, @Local List<ServerPlayer> list, @Local BlockPos blockPos) {
		this.broadcast(list, ServerPlayNetworking.createS2CPacket(new S2CFluidUpdatePayload(blockPos, levelChunk.getFluidState(blockPos))));
	}

	@WrapOperation(method = "broadcastChanges", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ChunkHolder;broadcast(Ljava/util/List;Lnet/minecraft/network/protocol/Packet;)V", ordinal = 2))
	void brc(ChunkHolder instance, List<ServerPlayer> list, Packet<?> packet, Operation<Void> original, @Local SectionPos sectionPos, @Local ShortSet shortSet, @Local LevelChunkSection levelChunkSection) {
		original.call(instance, list, packet);
		if (!(packet instanceof ClientboundSectionBlocksUpdatePacket p)) return;
		this.broadcast(list, ServerPlayNetworking.createS2CPacket(new S2CFluidSectionBlocksUpdatePayload(sectionPos, shortSet, levelChunkSection)));
	}
}
