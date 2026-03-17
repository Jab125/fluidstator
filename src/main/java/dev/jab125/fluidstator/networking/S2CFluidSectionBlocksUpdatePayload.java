package dev.jab125.fluidstator.networking;

import it.unimi.dsi.fastutil.shorts.ShortIterator;
import it.unimi.dsi.fastutil.shorts.ShortSet;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

/// @see net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket
public class S2CFluidSectionBlocksUpdatePayload implements CustomPacketPayload {
	public static final StreamCodec<FriendlyByteBuf, S2CFluidSectionBlocksUpdatePayload> STREAM_CODEC = StreamCodec.of(
		S2CFluidSectionBlocksUpdatePayload::write, S2CFluidSectionBlocksUpdatePayload::new
	);
	public static final Type<S2CFluidSectionBlocksUpdatePayload> TYPE = new Type<>(ResourceLocation.tryParse("fluidstator:s2cfluidupdates"));
	private static final int POS_IN_SECTION_BITS = 12;
	private final SectionPos sectionPos;
	private final short[] positions;
	private final FluidState[] states;

	public S2CFluidSectionBlocksUpdatePayload(SectionPos sectionPos, ShortSet shortSet, LevelChunkSection levelChunkSection) {
		this.sectionPos = sectionPos;
		int i = shortSet.size();
		this.positions = new short[i];
		this.states = new FluidState[i];
		int j = 0;

		for (ShortIterator var6 = shortSet.iterator(); var6.hasNext(); j++) {
			short s = var6.nextShort();
			this.positions[j] = s;
			this.states[j] = levelChunkSection.getFluidState(SectionPos.sectionRelativeX(s), SectionPos.sectionRelativeY(s), SectionPos.sectionRelativeZ(s));
		}
	}

	private S2CFluidSectionBlocksUpdatePayload(FriendlyByteBuf friendlyByteBuf) {
		this.sectionPos = SectionPos.of(friendlyByteBuf.readLong());
		int i = friendlyByteBuf.readVarInt();
		this.positions = new short[i];
		this.states = new FluidState[i];

		for (int j = 0; j < i; j++) {
			long l = friendlyByteBuf.readVarLong();
			this.positions[j] = (short)(l & 4095L);
			this.states[j] = Fluid.FLUID_STATE_REGISTRY.byId((int)(l >>> POS_IN_SECTION_BITS));
		}
	}

	private static void write(FriendlyByteBuf friendlyByteBuf, S2CFluidSectionBlocksUpdatePayload payload) {
		friendlyByteBuf.writeLong(payload.sectionPos.asLong());
		friendlyByteBuf.writeVarInt(payload.positions.length);

		for (int i = 0; i < payload.positions.length; i++) {
			friendlyByteBuf.writeVarLong((long)getId(payload.states[i]) << POS_IN_SECTION_BITS | payload.positions[i]);
		}
	}

	public static int getId(@Nullable FluidState fluidState) {
		if (fluidState == null) {
			return 0;
		} else {
			int i = Fluid.FLUID_STATE_REGISTRY.getId(fluidState);
			return i == -1 ? 0 : i;
		}
	}

	@Override
	public Type<S2CFluidSectionBlocksUpdatePayload> type() {
		return TYPE;
	}
//
//	public void handle(ClientGamePacketListener clientGamePacketListener) {
//		clientGamePacketListener.handleChunkBlocksUpdate(this);
//	}

	public void runUpdates(BiConsumer<BlockPos, FluidState> biConsumer) {
		BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

		for (int i = 0; i < this.positions.length; i++) {
			short s = this.positions[i];
			mutableBlockPos.set(this.sectionPos.relativeToBlockX(s), this.sectionPos.relativeToBlockY(s), this.sectionPos.relativeToBlockZ(s));
			biConsumer.accept(mutableBlockPos, this.states[i]);
		}
	}
}
