package com.leafmenu;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

/**
 * La roi "ngoai cua so": mo phong khong luu trang thai (chi phu thuoc thoi gian + seed),
 * cat theo khung nut bang scissor.
 */
public final class LeafField {
	private static final String[] NAMES = {"leaf_a", "leaf_b", "leaf_c", "leaf_d"};
	private static final Identifier[] SHARP = new Identifier[NAMES.length];
	private static final Identifier[] SOFT = new Identifier[NAMES.length];
	/** Mau la thu: hổ phách, cam, gỉ sét, vàng, ô liu, nâu. */
	private static final int[] PALETTE = {
		0xE87820, 0xC83C1C, 0xF0B432, 0x969632, 0x965A28, 0xDC9628
	};
	private static final long T0 = System.nanoTime();

	static {
		for (int i = 0; i < NAMES.length; i++) {
			SHARP[i] = Identifier.of("leafmenu", "textures/gui/leaf/" + NAMES[i] + ".png");
			SOFT[i] = Identifier.of("leafmenu", "textures/gui/leaf/" + NAMES[i] + "_soft.png");
		}
	}

	public static void draw(DrawContext ctx, int x, int y, int w, int h, boolean hovered) {
		int count = LeafMenuConfig.leavesPerButton;
		double t = (System.nanoTime() - T0) / 1e9;
		long seed = hash(x * 73856093L ^ y * 19349663L ^ w * 83492791L);
		Matrix3x2fStack pose = ctx.getMatrices();
		ctx.enableScissor(x, y, x + w, y + h);
		for (int k = 0; k < count; k++) {
			long hk = hash(seed + k * 0x9E3779B97F4A7C15L);
			boolean near = rnd(hk, 0) > 0.45;
			double period = (near ? 4.2 : 6.5) + rnd(hk, 1) * 3.5;
			double cyc = t / period + rnd(hk, 2);
			long idx = (long) Math.floor(cyc);
			double u = cyc - idx;
			long hc = hash(hk ^ (idx * 0xC2B2AE3D27D4EB4FL));

			float size = (float) ((near ? 11 : 7) + rnd(hc, 3) * (near ? 5 : 3));
			double x0 = (rnd(hc, 4) * 1.3 - 0.15) * w;
			double drift = (0.12 + rnd(hc, 5) * 0.35) * w; // gio thoi sang phai
			double sway = (3 + rnd(hc, 6) * 6) * (near ? 1.0 : 0.6);
			double swayPh = rnd(hc, 7) * Math.PI * 2;
			double px = x + x0 + drift * u + Math.sin(u * Math.PI * 2 * (1.2 + rnd(hc, 8)) + swayPh) * sway;
			double py = y - size + (h + 2 * size) * u;
			float rot = (float) (rnd(hc, 9) * Math.PI * 2 + u * (rnd(hc, 10) - 0.5) * 7.0);
			float flip = (float) (0.35 + 0.65 * Math.abs(Math.cos(u * Math.PI * (2 + rnd(hc, 11) * 3) + swayPh)));

			int variant = (int) (rnd(hc, 12) * NAMES.length) % NAMES.length;
			int rgb = PALETTE[(int) (rnd(hc, 13) * PALETTE.length) % PALETTE.length];
			int alpha = (int) ((near ? 215 : 120) * (hovered ? 1.0 : 0.85));
			Identifier tex = near ? SHARP[variant] : SOFT[variant];

			int s = Math.max(4, Math.round(size));
			pose.pushMatrix();
			pose.translate((float) px, (float) py);
			pose.rotate(rot);
			pose.scale(flip, 1f);
			ctx.drawTexture(RenderPipelines.GUI_TEXTURED, tex, -s / 2, -s / 2, 0f, 0f, s, s, 48, 48, 48, 48,
				(alpha << 24) | rgb);
			pose.popMatrix();
		}
		ctx.disableScissor();
	}

	private static long hash(long z) {
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	/** Gia tri 0..1 on dinh theo (hash, kenh). */
	private static double rnd(long h, int ch) {
		long z = hash(h + ch * 0x632BE59BD9B4E019L);
		return (z >>> 11) * (1.0 / (1L << 53));
	}

	private LeafField() {}
}
