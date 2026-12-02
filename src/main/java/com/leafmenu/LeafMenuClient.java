package com.leafmenu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LeafMenuClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("leafmenu");

	/** Dang o man hinh menu (chua vao the gioi) va bat video nen? */
	public static boolean menuVideoMode() {
		MinecraftClient mc = MinecraftClient.getInstance();
		return LeafMenuConfig.video && mc.world == null && mc.currentScreen != null;
	}

	@Override
	public void onInitializeClient() {
		LeafMenuConfig.load();

		ScreenEvents.AFTER_INIT.register((client, screen, w, h) ->
			ScreenEvents.beforeRender(screen).register((s, ctx, mx, my, dt) -> {
				if (menuVideoMode()) VideoPlayer.render(client, ctx, s.width, s.height);
			}));

		ClientTickEvents.END_CLIENT_TICK.register(MenuMusic::tick);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			MenuMusic.shutdown(client);
			VideoPlayer.shutdown();
		});
		LOGGER.info("Leaf Menu da san sang");
	}
}
