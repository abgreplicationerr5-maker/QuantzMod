package com.quantzmod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.quantzmod.QuantzMod;
import com.quantzmod.core.Core;
import com.quantzmod.core.Hud;
import com.quantzmod.core.Log;
import com.quantzmod.core.Menu;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class QuantzModClient implements ClientModInitializer {
	public static Core core;
	public static KeyMapping menuKey, zoomKey, waypointKey, friendKey;
	public static net.minecraft.client.multiplayer.resolver.ServerAddress lastAddress;
	public static net.minecraft.client.multiplayer.ServerData lastServer;
	private static final java.util.Set<Integer> downKeys = new java.util.HashSet<>();

	private static KeyMapping key(String name, int code, KeyMapping.Category category) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.quantzmod." + name, InputConstants.Type.KEYBOARD, code, category));
	}

	@Override
	public void onInitializeClient() {
		Log.out = QuantzMod.LOGGER::info;
		MojGame game = new MojGame();
		core = new Core(game, FabricLoader.getInstance().getConfigDir().resolve("quantzmod.properties"));
		KeyMapping.Category category = KeyMapping.Category.register(QuantzMod.id("main"));
		menuKey = key("menu", InputConstants.KEY_RALT, category);
		zoomKey = key("zoom", InputConstants.KEY_C, category);
		waypointKey = key("waypoint", InputConstants.KEY_B, category);
		friendKey = key("friend", InputConstants.KEY_N, category);
		Menu menu = new Menu(core);
		Hud hud = new Hud(core);
		// Chat commands of the path finder: !goto x z, !goto x y z, !stop.
		net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.ALLOW_CHAT.register(message -> !core.command(message));

		HudElementRegistry.addLast(QuantzMod.id("hud"), graphics -> hud.draw(new MojCanvas(graphics)));
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			try {
				while (menuKey.consumeClick()) if (mc.gui.screen() == null) mc.gui.setScreen(new MenuScreen(menu));
				while (waypointKey.consumeClick()) core.setWaypoint();
				while (friendKey.consumeClick()) core.toggleFriend();
				core.zooming = zoomKey.isDown();
				core.swimming = mc.player != null && mc.player.isInWater();
				// Arrow keys work like WASD in the fly modules and the path finder (GLFW codes 265 up, 264 down, 263 left, 262 right).
				core.arrowUp = InputConstants.isKeyDown(com.quantzmod.core.Core.toSdl(265));
				core.arrowDown = InputConstants.isKeyDown(com.quantzmod.core.Core.toSdl(264));
				core.arrowLeft = InputConstants.isKeyDown(com.quantzmod.core.Core.toSdl(263));
				core.arrowRight = InputConstants.isKeyDown(com.quantzmod.core.Core.toSdl(262));
				// Coords key (F9 by default) and per-module keybinds: edge-triggered
				java.util.Set<Integer> now = new java.util.HashSet<>();
				if (mc.gui.screen() == null && mc.player != null) {
					now.add(core.config.coordsKey);
					now.addAll(core.config.binds.values());
					now.removeIf(code -> !InputConstants.isKeyDown(com.quantzmod.core.Core.toSdl(code)));
				}
				for (int code : now) if (!downKeys.contains(code)) {
					if (code == core.config.coordsKey) core.toggle(com.quantzmod.core.Module.COORDS);
					else core.pressBound(code);
				}
				downKeys.clear();
				downKeys.addAll(now);
				core.tick();
			} catch (Throwable t) {
				Log.error("tick", t);
			}
		});
		Log.info("client ready on " + FabricLoader.getInstance().getModContainer("minecraft")
				.map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("?"));
	}
}
