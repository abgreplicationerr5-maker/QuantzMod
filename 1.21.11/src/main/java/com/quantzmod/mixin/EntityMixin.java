package com.quantzmod.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.quantzmod.client.YarnGame;
import net.minecraft.entity.Entity;
import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true, require = 0)
	private void quantzmod$hook(CallbackInfoReturnable<Integer> cir) {
		Core core = QuantzModClient.core;
		Entity self = (Entity) (Object) this;
		if (core == null || !self.getEntityWorld().isClient()) return;
		Core.colorHookRan = true;
		var kind = YarnGame.kind(self);
		if (core.glows(kind, self.getName().getString())) cir.setReturnValue(core.glowColor(kind, self.getName().getString()));
	}
}
