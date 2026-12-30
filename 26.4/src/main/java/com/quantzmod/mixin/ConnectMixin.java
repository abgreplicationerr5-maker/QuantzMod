package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.TransferState;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Auto Reconnect: remembers the last server address used for a connection. */
@Mixin(ConnectScreen.class)
public class ConnectMixin {
	@Inject(method = "startConnecting", at = @At("HEAD"))
	private static void quantzmod$connect(Screen parent, Minecraft mc, ServerAddress address, ServerData data, boolean quickPlay, TransferState transfer, CallbackInfo ci) {
		if (address != null) {
			QuantzModClient.lastAddress = address;
			QuantzModClient.lastServer = data;
		}
	}
}
