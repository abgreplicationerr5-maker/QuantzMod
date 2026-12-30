package com.quantzmod.mixin;

import com.quantzmod.client.MojCanvas;
import com.quantzmod.client.QuantzModClient;
import com.quantzmod.core.Core;
import com.quantzmod.core.Module;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/** Shulker Peek: reads the hovered Shulker Box and draws its contents as a small grid. */
@Mixin(AbstractContainerScreen.class)
public class ShulkerPeekMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void quantzmod$shulkerPeek(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		Core core = QuantzModClient.core;
		if (core == null || !core.on(Module.SHULKER_PEEK)) return;
		Slot hovered = ((ContainerScreenInvoker) this).qm$hovered(mouseX, mouseY);
		if (hovered == null) return;
		ItemStack stack = hovered.getItem();
		if (stack.isEmpty() || !core.isShulker(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())) return;
		List<String> items = new ArrayList<>();
		var contents = stack.get(DataComponents.CONTAINER);
		if (contents != null) contents.nonEmptyItemCopyStream().forEach(st -> items.add(BuiltInRegistries.ITEM.getKey(st.getItem()).toString()));
		core.shulkerPeek(new MojCanvas(graphics), items);
	}
}
