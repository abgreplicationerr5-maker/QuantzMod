package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** XRay: every block that is not on the visible list (ores, containers, spawners) is drawn invisible. */
@Mixin(AbstractBlock.AbstractBlockState.class)
public class XRayBlockStateMixin {
	@Inject(method = "getRenderType", at = @At("HEAD"), cancellable = true)
	private void quantzmod$xray(CallbackInfoReturnable<BlockRenderType> cir) {
		Core core = QuantzModClient.core;
		if (core == null || !core.on(Module.XRAY)) return;
		BlockState state = (BlockState) (Object) this;
		if (!Core.xrayVisible(Registries.BLOCK.getId(state.getBlock()).toString())) cir.setReturnValue(BlockRenderType.INVISIBLE);
	}
}
