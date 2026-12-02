package com.leafmenu;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.AddressMode;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.texture.NativeImageBackedTexture;

/** Texture dong chua khung hinh video hien tai, loc tuyen tinh (LINEAR) de scale muot. */
public final class VideoTexture extends NativeImageBackedTexture {
	public VideoTexture(int width, int height) {
		super(() -> "leafmenu_video", width, height, false);
		this.sampler = RenderSystem.getSamplerCache().get(
			AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE,
			FilterMode.LINEAR, FilterMode.LINEAR, false);
	}
}
