package com.quantzmod.mixin;

import java.util.List;
import net.minecraft.network.packet.s2c.play.ChunkData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChunkData.class)
public interface ChunkDataAccessor {
	@Accessor("blockEntities")
	List<?> qm$blockEntities();
}
