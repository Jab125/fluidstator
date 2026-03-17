package dev.jab125.fluidstator.client;

import dev.jab125.fluidstator.extension.ClientLevelExtension;
import dev.jab125.fluidstator.networking.S2CFluidSectionBlocksUpdatePayload;
import dev.jab125.fluidstator.networking.S2CFluidUpdatePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;

public class FluidstatorClient implements ClientModInitializer {
	public static final Material WATER_FLOW = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.fromNamespaceAndPath("fluidstator", "block/water_flow"));
	public static final Material WATER_STILL = new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.fromNamespaceAndPath("fluidstator", "block/water_overlay"));
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(S2CFluidSectionBlocksUpdatePayload.TYPE, (payload, context) -> {
			payload.runUpdates((pos, fluidState) -> ((ClientLevelExtension) context.client().level).fs$setServerVerifiedFluidState(pos, fluidState, 19));
		});
		ClientPlayNetworking.registerGlobalReceiver(S2CFluidUpdatePayload.TYPE, (payload, context) -> {
			((ClientLevelExtension) context.client().level).fs$setServerVerifiedFluidState(payload.pos(), payload.state(), 19);
			//this.level.setServerVerifiedBlockState(clientboundBlockUpdatePacket.getPos(), clientboundBlockUpdatePacket.getBlockState(), 19);
		});
	}
}
