package com.leafmenu;

import net.minecraft.client.sound.AbstractSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.TickableSoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

/** Nhac nen menu lap vo han, co fade in/out. */
public final class MenuMusicInstance extends AbstractSoundInstance implements TickableSoundInstance {
	private boolean done;
	private boolean fadingOut;

	public MenuMusicInstance() {
		super(Identifier.of("leafmenu", "menu_music"), SoundCategory.MUSIC, Random.create());
		this.repeat = true;
		this.repeatDelay = 0;
		this.relative = true;
		this.attenuationType = SoundInstance.AttenuationType.NONE;
		this.volume = 0.001f;
	}

	public void fadeOut() {
		fadingOut = true;
	}

	@Override
	public boolean isDone() {
		return done;
	}

	@Override
	public void tick() {
		if (fadingOut) {
			volume -= 0.06f;
			if (volume <= 0f) {
				volume = 0f;
				done = true;
			}
		} else {
			float goal = LeafMenuConfig.musicVolume;
			if (volume < goal) volume = Math.min(goal, volume + 0.03f);
			else volume = goal;
		}
	}
}
