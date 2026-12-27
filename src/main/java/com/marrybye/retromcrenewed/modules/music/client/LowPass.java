package com.marrybye.retromcrenewed.modules.music.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.SoundManager;
import net.minecraftforge.client.event.sound.PlayStreamingSourceEvent;
import net.minecraftforge.client.event.sound.SoundEvent;

import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.EFX10;
import org.lwjgl.openal.EFXUtil;

import com.marrybye.retromcrenewed.common.compat.OtherMod;
import com.marrybye.retromcrenewed.common.util.ModuleLogger;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.ReflectionHelper;
import paulscode.sound.Library;
import paulscode.sound.SoundSystem;
import paulscode.sound.Source;
import paulscode.sound.libraries.ChannelLWJGLOpenAL;

/** Takes the high tones out of the current song, with a filter of OpenAL on the source that plays it. */
public final class LowPass {

    /** What is left of the high tones at the end. */
    private static final double LOWEST = 0.01D;

    /** That mod does the same with all sounds. */
    private static boolean isOff = OtherMod.SOUND_FILTERS.isLoaded();
    private static ISound song;
    private static String name;
    private static Library library;
    /** Of OpenAL; 0 if there is none yet. */
    private static int filter;
    /** The source that has the filter, or 0. */
    private static int filtered;

    /** Which name the sound system uses for a song. */
    @SubscribeEvent
    public void onPlay(PlayStreamingSourceEvent event) {
        if (isOff || !(event.sound instanceof MusicSound)) return;
        try {
            // The event has a second field of this name, which is empty.
            SoundSystem system = ReflectionHelper
                .getPrivateValue(SoundManager.class, ((SoundEvent) event).manager, "sndSystem", "field_148620_e");
            Library current = ReflectionHelper.getPrivateValue(SoundSystem.class, system, "soundLibrary");
            // The sound system has been started again, and what belonged to the old one is gone.
            if (current != library) filter = filtered = 0;
            library = current;
            song = event.sound;
            name = event.uuid;
        } catch (RuntimeException e) {
            turnOff(e);
        }
    }

    static void apply(ISound sound, float dullness) {
        if (isOff || sound != song) return;
        try {
            Source source = library.getSource(name);
            int id = source != null && source.channel instanceof ChannelLWJGLOpenAL channel && channel.ALSource != null
                ? channel.ALSource.get(0)
                : 0;
            // Other sounds use the source after the song.
            if (filtered != 0 && (filtered != id || dullness == 0)) clear();
            if (id == 0 || dullness == 0 || !AL.isCreated()) return;
            if (filter == 0) {
                if (!EFXUtil.isEfxSupported()) {
                    isOff = true;
                    return;
                }
                filter = EFX10.alGenFilters();
                EFX10.alFilteri(filter, EFX10.AL_FILTER_TYPE, EFX10.AL_FILTER_LOWPASS);
            }
            // Ears hear steps of the same factor as equal.
            EFX10.alFilterf(filter, EFX10.AL_LOWPASS_GAINHF, (float) Math.pow(LOWEST, dullness));
            AL10.alSourcei(id, EFX10.AL_DIRECT_FILTER, filter);
            filtered = id;
        } catch (RuntimeException | LinkageError e) {
            turnOff(e);
        }
    }

    /** After a song has ended. */
    public static void release() {
        if (filtered != 0 && !Minecraft.getMinecraft()
            .getSoundHandler()
            .isSoundPlaying(song)) clear();
    }

    private static void clear() {
        if (filtered != 0 && AL.isCreated() && AL10.alIsSource(filtered))
            AL10.alSourcei(filtered, EFX10.AL_DIRECT_FILTER, EFX10.AL_FILTER_NULL);
        filtered = 0;
    }

    private static void turnOff(Throwable reason) {
        isOff = true;
        new ModuleLogger("music", () -> false).warn("Music only gets quieter under water", reason);
    }
}
