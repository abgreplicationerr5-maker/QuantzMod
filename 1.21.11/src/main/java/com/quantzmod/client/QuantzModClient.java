package com.quantzmod.client;

import org.lwjgl.glfw.GLFW;
import net.minecraft.client.util.InputUtil;
import com.quantzmod.QuantzMod;
import com.quantzmod.core.Core;
import com.quantzmod.core.Hud;
import com.quantzmod.core.Log;
import com.quantzmod.core.Menu;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;

public class QuantzModClient implements ClientModInitializer {
	public static Core core;
	public static KeyBinding menuKey, zoomKey, waypointKey, friendKey;
	public static net.minecraft.client.network.ServerAddress lastAddress;
	public static net.minecraft.client.network.ServerInfo lastServer;
	private static final java.util.Set<Integer> downKeys = new java.util.HashSet<>();

	private static KeyBinding key(String name, int code, KeyBinding.Category category) {
		return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.quantzmod." + name, InputUtil.Type.KEYSYM, code, category));
	}

	@Override
	public void onInitializeClient() {
		Log.out = QuantzMod.LOGGER::info;
		YarnGame game = new YarnGame();
		core = new Core(game, FabricLoader.getInstance().getConfigDir().resolve("quantzmod.properties"));
		KeyBinding.Category category = KeyBinding.Category.create(QuantzMod.id("main"));
		menuKey = key("menu", GLFW.GLFW_KEY_RIGHT_ALT, category);
		zoomKey = key("zoom", GLFW.GLFW_KEY_C, category);
		waypointKey = key("waypoint", GLFW.GLFW_KEY_B, category);
		friendKey = key("friend", GLFW.GLFW_KEY_N, category);
		Menu menu = new Menu(core);
		Hud hud = new Hud(core);
		// Chat commands of the path finder: !goto x z, !goto x y z, !stop.
		net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents.ALLOW_CHAT.register(message -> !core.command(message));

		HudElementRegistry.addLast(QuantzMod.id("hud"), (graphics, delta) -> hud.draw(new YarnCanvas(graphics)));
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			try {
				while (menuKey.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new MenuScreen(menu));
				while (waypointKey.wasPressed()) core.setWaypoint();
				while (friendKey.wasPressed()) core.toggleFriend();
				core.zooming = zoomKey.isPressed();
				core.swimming = mc.player != null && mc.player.isTouchingWater();
				// Arrow keys work like WASD in the fly modules and the path finder.
				core.arrowUp = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_UP);
				core.arrowDown = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_DOWN);
				core.arrowLeft = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_LEFT);
				core.arrowRight = InputUtil.isKeyPressed(mc.getWindow(), GLFW.GLFW_KEY_RIGHT);
				// Coords key (F9 by default) and per-module keybinds: edge-triggered
				java.util.Set<Integer> now = new java.util.HashSet<>();
				if (mc.currentScreen == null && mc.player != null) {
					now.add(core.config.coordsKey);
					now.addAll(core.config.binds.values());
					now.removeIf(code -> !InputUtil.isKeyPressed(mc.getWindow(), code));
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
