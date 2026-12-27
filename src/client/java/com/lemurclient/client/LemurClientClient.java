
package com.lemurclient.client;

import com.lemurclient.client.config.ClientConfig;
import com.lemurclient.client.gui.HudEditorScreen;
import com.lemurclient.client.gui.LemurClickGui;
import com.lemurclient.client.hud.HudManager;
import com.lemurclient.client.map.MapDataCache;
import com.lemurclient.client.module.ModuleManager;
import com.lemurclient.client.module.impl.AutoReconnectModule;
import com.lemurclient.client.module.impl.PingModule;
import com.lemurclient.client.module.impl.ZoomModule;
import com.lemurclient.client.network.ServerPingService;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.lwjgl.glfw.GLFW;

public class LemurClientClient implements ClientModInitializer {

	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(
					Identifier.fromNamespaceAndPath("lemurclient", "main")
			);

	private static KeyMapping openMenuKey;
	private static KeyMapping openHudEditorKey;
	private static KeyMapping zoomKey;

	@Override
	public void onInitializeClient() {

		FabricLoader.getInstance()
				.getModContainer("lemurclient")
				.ifPresent(container ->
						ResourceLoader.registerBuiltinPack(
								Identifier.fromNamespaceAndPath("lemurclient", "lemur"),
								container,
								Component.literal("Lemur Client Resource Pack"),
								PackActivationType.DEFAULT_ENABLED
						)
				);

		ModuleManager.initialize();
		ClientConfig.load();

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			ServerPingService.stop();
			MapDataCache.flush(client.level);
			ClientConfig.save();
		});

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			MapDataCache.beginSession(client);
		});

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ServerPingService.stop();
			MapDataCache.endSession(client.level);
		});

		openMenuKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping(
						"key.lemurclient.open_menu",
						GLFW.GLFW_KEY_RIGHT_SHIFT,
						CATEGORY
				)
		);

		openHudEditorKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping(
						"key.lemurclient.open_hud_editor",
						GLFW.GLFW_KEY_RIGHT_CONTROL,
						CATEGORY
				)
		);

		zoomKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping(
						"key.lemurclient.zoom",
						InputConstants.Type.KEYSYM,
						InputConstants.UNKNOWN.getValue(),
						CATEGORY
				)
		);

		ZoomModule.setZoomKey(zoomKey);

		HudElementRegistry.attachElementAfter(
				VanillaHudElements.MISC_OVERLAYS,
				Identifier.fromNamespaceAndPath("lemurclient", "hud"),
				(graphics, deltaTracker) -> {
					Minecraft client = Minecraft.getInstance();

					HudManager.renderAll(
							graphics,
							client.getWindow().getGuiScaledWidth(),
							client.getWindow().getGuiScaledHeight()
					);
				}
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.level != null && client.level.getGameTime() % 100 == 0) {
				MapDataCache.flush(client.level);
			}

			ZoomModule.tick(client.screen != null);
			AutoReconnectModule.tick(client);

			while (openMenuKey.consumeClick()) {
				if (client.screen instanceof LemurClickGui) {
					client.setScreen(null);
				} else {
					client.setScreen(new LemurClickGui());
				}
			}

			while (openHudEditorKey.consumeClick()) {
				if (client.screen instanceof HudEditorScreen) {
					client.setScreen(null);
				} else {
					client.setScreen(new HudEditorScreen());
				}
			}
		});
	}
}
