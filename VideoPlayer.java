package com.leafmenu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Phat video MJPEG (dinh dang LMV1) lam nen.
 * Giai ma JPEG tren luong rieng, luong render chi copy + upload khung hinh moi.
 */
public final class VideoPlayer {
	public static final Identifier TEXTURE_ID = Identifier.of("leafmenu", "video_frame");
	private static final Identifier DATA_ID = Identifier.of("leafmenu", "video/menu.lmv");

	private static volatile boolean loadStarted;
	private static volatile boolean ready;      // du lieu da parse xong
	private static volatile boolean failed;
	private static volatile boolean running = true;
	private static volatile int target = -1;
	private static volatile int vw = 1024, vh = 576;
	private static volatile double fps = 30.0;
	private static volatile int frameCount = 1;

	private static byte[] data;
	private static int[] offsets, sizes;

	private static final AtomicReference<int[]> pending = new AtomicReference<>();
	private static VideoTexture texture;
	private static boolean hasFrame;
	private static long firstFrameNs;
	private static long startNs;

	public static boolean hasFrame() {
		return hasFrame;
	}

	/** Ve video (cover-fit) vao toan man hinh GUI. */
	public static void render(MinecraftClient mc, DrawContext ctx, int sw, int sh) {
		if (failed) {
			ctx.fill(0, 0, sw, sh, 0xFF1A0F06);
			return;
		}
		if (!loadStarted) start(mc);
		if (!ready) {
			ctx.fill(0, 0, sw, sh, 0xFF1A0F06);
			return;
		}
		if (texture == null) {
			texture = new VideoTexture(vw, vh);
			mc.getTextureManager().registerTexture(TEXTURE_ID, texture);
			startNs = System.nanoTime();
		}

		double t = (System.nanoTime() - startNs) / 1e9;
		target = (int) ((long) (t * fps) % frameCount);

		int[] px = pending.getAndSet(null);
		if (px != null) {
			NativeImage dst = texture.getImage();
			if (dst != null && dst.getWidth() == vw && dst.getHeight() == vh && px.length == vw * vh) {
				int w = vw, h = vh;
				for (int y = 0; y < h; y++) {
					int row = y * w;
					for (int x = 0; x < w; x++) dst.setColorArgb(x, y, px[row + x]);
				}
				texture.upload();
				if (!hasFrame) {
					hasFrame = true;
					firstFrameNs = System.nanoTime();
					LeafMenuClient.LOGGER.info("Video nen: hien khung hinh dau tien");
				}
			}
		}

		ctx.fill(0, 0, sw, sh, 0xFF1A0F06);
		if (!hasFrame) return;

		// cover: giu ti le, cat phan thua
		float screenAspect = (float) sw / sh;
		float videoAspect = (float) vw / vh;
		int rw = vw, rh = vh;
		float u = 0, v = 0;
		if (screenAspect > videoAspect) {
			rh = Math.round(vw / screenAspect);
			v = (vh - rh) / 2f;
		} else {
			rw = Math.round(vh * screenAspect);
			u = (vw - rw) / 2f;
		}
		float fade = Math.min(1f, (System.nanoTime() - firstFrameNs) / 6.0e8f);
		int a = Math.round(255 * fade);
		ctx.drawTexture(RenderPipelines.GUI_TEXTURED, TEXTURE_ID, 0, 0, u, v, sw, sh, rw, rh, vw, vh,
			(a << 24) | 0xFFFFFF);

		// lop toi nhe cho de doc chu
		int da = Math.round(255 * LeafMenuConfig.videoDim);
		if (da > 0) ctx.fill(0, 0, sw, sh, (da << 24) | 0x140A04);
	}

	private static synchronized void start(MinecraftClient mc) {
		if (loadStarted) return;
		loadStarted = true;
		Thread th = new Thread(() -> {
			try {
				Optional<Resource> res = mc.getResourceManager().getResource(DATA_ID);
				if (res.isEmpty()) throw new IllegalStateException("Thieu " + DATA_ID);
				try (InputStream in = res.get().getInputStream()) {
					data = in.readAllBytes();
				}
				ByteBuffer bb = ByteBuffer.wrap(data); // big-endian
				if (bb.getInt() != 0x4C4D5631) throw new IllegalStateException("Sai magic LMV1");
				vw = bb.getInt();
				vh = bb.getInt();
				fps = bb.getInt() / 1000.0;
				int n = bb.getInt();
				sizes = new int[n];
				offsets = new int[n];
				for (int i = 0; i < n; i++) sizes[i] = bb.getInt();
				int off = bb.position();
				for (int i = 0; i < n; i++) {
					offsets[i] = off;
					off += sizes[i];
				}
				frameCount = n;
				ready = true;
				LeafMenuClient.LOGGER.info("Video nen: {}x{} {} khung, {} fps", vw, vh, n, fps);
				decodeLoop();
			} catch (Throwable e) {
				failed = true;
				LeafMenuClient.LOGGER.error("Khong tai duoc video nen", e);
			}
		}, "LeafMenu-VideoDecoder");
		th.setDaemon(true);
		th.start();
	}

	private static void decodeLoop() throws InterruptedException {
		int last = -1;
		int errors = 0;
		ImageIO.setUseCache(false);
		while (running) {
			int t = target;
			if (t < 0 || t == last) {
				Thread.sleep(3);
				continue;
			}
			try (InputStream in = new ByteArrayInputStream(data, offsets[t], sizes[t])) {
				BufferedImage bi = ImageIO.read(in);
				if (bi != null) {
					int[] px = bi.getRGB(0, 0, bi.getWidth(), bi.getHeight(), null, 0, bi.getWidth());
					pending.set(px);
				}
			} catch (Throwable e) {
				if (errors++ < 3) LeafMenuClient.LOGGER.warn("Loi giai ma khung {}", t, e);
			}
			last = t;
		}
	}

	public static void shutdown() {
		running = false;
		pending.set(null);
	}

	private VideoPlayer() {}
}
