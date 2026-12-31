package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** XRay: faces of visible blocks are drawn even when a hidden block sits next to them. */
@Mixin(Block.class)
public class XRayFaceMixin {
	@Inject(method = "shouldRenderFace", at = @At("HEAD"), cancellable = true)
	private static void quantzmod$xrayFace(BlockState state, BlockState other, Direction direction, CallbackInfoReturnable<Boolean> cir) {
		Core core = QuantzModClient.core;
		if (core == null || !core.on(Module.XRAY)) return;
		String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
		if (!Core.xrayVisible(id)) {
			cir.setReturnValue(false);
			return;
		}
		if (!Core.xrayVisible(BuiltInRegistries.BLOCK.getKey(other.getBlock()).toString())) cir.setReturnValue(true);
	}
}
