package dev.jab125.fluidstator.networking;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public record S2CFluidUpdatePayload(BlockPos pos, FluidState state) implements CustomPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, S2CFluidUpdatePayload> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC,
			S2CFluidUpdatePayload::pos,
			ByteBufCodecs.idMapper(Fluid.FLUID_STATE_REGISTRY),
			S2CFluidUpdatePayload::state,
			S2CFluidUpdatePayload::new
	);
	public static final Type<S2CFluidUpdatePayload> TYPE = new Type<>(ResourceLocation.tryParse("fluidstator:s2cfluidupdate"));

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
