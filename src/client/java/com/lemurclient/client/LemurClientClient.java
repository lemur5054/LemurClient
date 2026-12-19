
package com.lemurclient.client;

import com.lemurclient.client.gui.LemurClickGui;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import org.lwjgl.glfw.GLFW;

public class LemurClientClient implements ClientModInitializer {

	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(
					Identifier.fromNamespaceAndPath("lemurclient", "main")
			);

	private static KeyMapping openMenuKey;

	@Override
	public void onInitializeClient() {

		openMenuKey = KeyBindingHelper.registerKeyBinding(
				new KeyMapping(
						"key.lemurclient.open_menu",
						GLFW.GLFW_KEY_RIGHT_SHIFT,
						CATEGORY
				)
		);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenuKey.consumeClick()) {
				if (client.screen instanceof LemurClickGui) {
					client.setScreen(null);
				} else {
					client.setScreen(new LemurClickGui());
				}
			}
		});
	}
}
