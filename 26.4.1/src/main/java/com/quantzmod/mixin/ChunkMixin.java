package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** New Chunks: hands incoming chunk packets to the core. */
@Mixin(ClientPacketListener.class)
public class ChunkMixin {
	@Inject(method = "handleLevelChunkWithLight", at = @At("HEAD"))
	private void quantzmod$chunk(ClientboundLevelChunkWithLightPacket packet, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !core.on(Module.NEW_CHUNKS)) return;
		Object data = ((ChunkPacketAccessor) (Object) packet).qm$chunkData();
		java.util.List<?> list = data == null ? null : ((ChunkDataAccessor) data).qm$blockEntities();
		core.onChunk(packet.x(), packet.z(), list == null || list.isEmpty());
	}
}
