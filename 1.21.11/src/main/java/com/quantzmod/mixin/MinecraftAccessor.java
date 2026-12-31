package com.quantzmod.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Fast Place: clears the vanilla right-click delay field. */
@Mixin(MinecraftClient.class)
public interface MinecraftAccessor {
	@Accessor("itemUseCooldown")
	void quantzmod$setItemUseCooldown(int value);
}
