package com.leafmenu;

import net.minecraft.client.MinecraftClient;

/** Quan ly viec bat/tat nhac nen menu. */
public final class MenuMusic {
	private static MenuMusicInstance current;
	private static int age;

	public static void tick(MinecraftClient mc) {
		boolean want = LeafMenuConfig.music && mc.world == null && mc.currentScreen != null;
		if (want) {
			boolean needNew = current == null || current.isDone()
				|| (age > 60 && !mc.getSoundManager().isPlaying(current));
			if (needNew) {
				if (current != null) mc.getSoundManager().stop(current);
				mc.getMusicTracker().stop(); // tat nhac menu goc
				current = new MenuMusicInstance();
				mc.getSoundManager().play(current);
				LeafMenuClient.LOGGER.info("Nhac menu: bat dau phat");
				age = 0;
			}
			age++;
		} else if (current != null) {
			current.fadeOut();
			if (current.isDone()) current = null;
		}
	}

	public static void shutdown(MinecraftClient mc) {
		if (current != null) {
			mc.getSoundManager().stop(current);
			current = null;
		}
	}

	private MenuMusic() {}
}
