package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import com.quantzmod.client.YarnCanvas;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/** Shulker Peek: reads the hovered Shulker Box and draws its contents as a small grid. */
@Mixin(HandledScreen.class)
public class ShulkerPeekMixin {
	@Shadow
	protected Slot focusedSlot;

	@Inject(method = "render(Lnet/minecraft/client/gui/DrawContext;IIF)V", at = @At("TAIL"))
	private void quantzmod$shulkerPeek(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !core.on(Module.SHULKER_PEEK) || focusedSlot == null) return;
		ItemStack stack = focusedSlot.getStack();
		if (stack.isEmpty() || !core.isShulker(Registries.ITEM.getId(stack.getItem()).toString())) return;
		List<String> items = new ArrayList<>();
		ContainerComponent contents = stack.get(DataComponentTypes.CONTAINER);
		if (contents != null) for (ItemStack st : contents.iterateNonEmptyCopy()) items.add(Registries.ITEM.getId(st.getItem()).toString());
		core.shulkerPeek(new YarnCanvas(context), items);
	}
}
