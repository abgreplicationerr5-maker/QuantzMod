package com.quantzmod.mixin;

import com.quantzmod.client.QuantzModClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.CookieStorage;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Auto Reconnect: remembers the last server address used for a connection. */
@Mixin(ConnectScreen.class)
public class ConnectMixin {
	@Inject(method = "connect", at = @At("HEAD"))
	private static void quantzmod$connect(Screen parent, MinecraftClient client, ServerAddress address, ServerInfo info, boolean quickPlay, CookieStorage cookies, CallbackInfo ci) {
		if (address != null) {
			QuantzModClient.lastAddress = address;
			QuantzModClient.lastServer = info;
		}
	}
}
