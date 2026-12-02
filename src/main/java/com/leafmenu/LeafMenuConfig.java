package com.leafmenu;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Cau hinh don gian: config/leafmenu.properties */
public final class LeafMenuConfig {
	public static boolean video = true;
	public static boolean music = true;
	public static boolean leaves = true;
	/** Do toi phu len video (0..1) - do doc cua chu. */
	public static float videoDim = 0.18f;
	/** 0..1 nhan voi am luong nhac (them vao thanh Music cua game). */
	public static float musicVolume = 0.8f;
	/** So la tren moi nut (1..6). */
	public static int leavesPerButton = 4;

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("leafmenu.properties");
	}

	public static void load() {
		Path p = path();
		Properties pr = new Properties();
		if (Files.exists(p)) {
			try (InputStream in = Files.newInputStream(p)) {
				pr.load(in);
			} catch (IOException e) {
				LeafMenuClient.LOGGER.warn("Khong doc duoc config", e);
			}
		}
		video = Boolean.parseBoolean(pr.getProperty("video", "true"));
		music = Boolean.parseBoolean(pr.getProperty("music", "true"));
		leaves = Boolean.parseBoolean(pr.getProperty("leaves", "true"));
		videoDim = clamp(parseF(pr.getProperty("videoDim"), 0.18f), 0f, 0.9f);
		musicVolume = clamp(parseF(pr.getProperty("musicVolume"), 0.8f), 0f, 1f);
		leavesPerButton = Math.max(1, Math.min(6, (int) parseF(pr.getProperty("leavesPerButton"), 4f)));
		save();
	}

	public static void save() {
		Properties pr = new Properties();
		pr.setProperty("video", Boolean.toString(video));
		pr.setProperty("music", Boolean.toString(music));
		pr.setProperty("leaves", Boolean.toString(leaves));
		pr.setProperty("videoDim", Float.toString(videoDim));
		pr.setProperty("musicVolume", Float.toString(musicVolume));
		pr.setProperty("leavesPerButton", Integer.toString(leavesPerButton));
		try (OutputStream out = Files.newOutputStream(path())) {
			pr.store(out, "Leaf Menu - video=bat/tat video nen, music=nhac nen menu, leaves=la roi tren nut, "
				+ "videoDim=do toi phu len video (0-0.9), musicVolume=0-1, leavesPerButton=1-6");
		} catch (IOException e) {
			LeafMenuClient.LOGGER.warn("Khong ghi duoc config", e);
		}
	}

	private static float parseF(String s, float d) {
		try {
			return s == null ? d : Float.parseFloat(s.trim());
		} catch (NumberFormatException e) {
			return d;
		}
	}

	private static float clamp(float v, float lo, float hi) {
		return Math.max(lo, Math.min(hi, v));
	}

	private LeafMenuConfig() {}
}
