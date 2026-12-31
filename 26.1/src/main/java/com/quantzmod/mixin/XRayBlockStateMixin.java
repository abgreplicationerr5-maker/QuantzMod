package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** XRay: every block that is not on the visible list (ores, containers, spawners) is drawn invisible. */
@Mixin(BlockBehaviour.BlockStateBase.class)
public class XRayBlockStateMixin {
	@Inject(method = "getRenderShape", at = @At("HEAD"), cancellable = true)
	private void quantzmod$xray(CallbackInfoReturnable<RenderShape> cir) {
		Core core = QuantzModClient.core;
		if (core == null || !core.on(Module.XRAY)) return;
		BlockState state = (BlockState) (Object) this;
		if (!Core.xrayVisible(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString())) cir.setReturnValue(RenderShape.INVISIBLE);
	}
}
