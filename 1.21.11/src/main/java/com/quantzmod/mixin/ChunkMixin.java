package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.ChunkDataS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** New Chunks: hands incoming chunk packets to the core. */
@Mixin(ClientPlayNetworkHandler.class)
public class ChunkMixin {
	@Inject(method = "onChunkData", at = @At("HEAD"))
	private void quantzmod$chunk(ChunkDataS2CPacket packet, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !core.on(Module.NEW_CHUNKS)) return;
		java.util.List<?> list = ((ChunkDataAccessor) (Object) packet.getChunkData()).qm$blockEntities();
		core.onChunk(packet.getChunkX(), packet.getChunkZ(), list == null || list.isEmpty());
	}
}
