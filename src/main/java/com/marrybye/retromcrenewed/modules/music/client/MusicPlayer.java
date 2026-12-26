package com.marrybye.retromcrenewed.modules.music.client;

import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.util.MathHelper;

/** MusicManager of 26.4 in the place of the MusicTicker. */
public final class MusicPlayer {

    private static final int STARTING_DELAY = 100;

    private static final Random RANDOM = new Random();
    private static ISound current;
    private static int delay = STARTING_DELAY;

    private MusicPlayer() {}

    public static void tick() {
        SoundHandler sounds = Minecraft.getMinecraft()
            .getSoundHandler();
        Music music = Music.find();
        if (music == null) {
            delay = Math.max(delay, STARTING_DELAY);
            return;
        }
        if (current != null) {
            if (music.replacesOthers && !music.sound.equals(current.getPositionedSoundLocation())) {
                sounds.stopSound(current);
                delay = MathHelper.getRandomIntegerInRange(RANDOM, 0, music.minDelay / 2);
            }
            if (!sounds.isSoundPlaying(current)) {
                current = null;
                delay = Math.min(delay, getDelay(music));
            }
        }
        delay = Math.min(delay, music.maxDelay);
        if (current != null || --delay > 0) return;
        ISound next = PositionedSoundRecord.func_147673_a(music.sound);
        sounds.playSound(next);
        current = next;
        delay = Integer.MAX_VALUE;
    }

    /** Something else took over, as the option was turned off. */
    public static void stop() {
        if (current == null) return;
        Minecraft.getMinecraft()
            .getSoundHandler()
            .stopSound(current);
        current = null;
        delay = STARTING_DELAY;
    }

    private static int getDelay(Music music) {
        int longest = MusicConfig.frequency.ticks;
        if (longest == 0) return STARTING_DELAY;
        return MathHelper
            .getRandomIntegerInRange(RANDOM, Math.min(music.minDelay, longest), Math.min(music.maxDelay, longest));
    }
}
