package com.quantzmod.mixin;

import java.util.List;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ClientboundLevelChunkPacketData.class)
public interface ChunkDataAccessor {
	@Accessor("blockEntitiesData")
	List<?> qm$blockEntities();
}
