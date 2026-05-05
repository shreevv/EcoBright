package com.example.ecobright.utils;

import android.content.Context;
import android.media.MediaPlayer;

/*
 * AudioHelper is responsible for:
 * 1. Playing ambient sounds
 * 2. Handling play / pause / stop
 * 3. Avoiding memory leaks
 *
 * Used in:
 * - FocusSessionActivity
 * - SoundLibraryActivity
 */

public class AudioHelper {

    private MediaPlayer mediaPlayerInstance;
    private Context contextReference;

    public AudioHelper(Context context) {
        this.contextReference = context;
    }

    /*
     * Play selected audio file
     */
    public void playAudioResource(int audioResourceId, boolean shouldLoopAudio) {

        releaseMediaPlayerIfExists();

        mediaPlayerInstance = MediaPlayer.create(contextReference, audioResourceId);

        if (mediaPlayerInstance != null) {
            mediaPlayerInstance.setLooping(shouldLoopAudio);
            mediaPlayerInstance.start();
        }
    }

    /*
     * Pause currently playing audio
     */
    public void pauseCurrentlyPlayingAudio() {

        if (mediaPlayerInstance != null && mediaPlayerInstance.isPlaying()) {
            mediaPlayerInstance.pause();
        }
    }

    /*
     * Resume audio
     */
    public void resumePausedAudio() {

        if (mediaPlayerInstance != null && !mediaPlayerInstance.isPlaying()) {
            mediaPlayerInstance.start();
        }
    }

    /*
     * Stop audio completely
     */
    public void stopAudioPlayback() {

        if (mediaPlayerInstance != null) {
            mediaPlayerInstance.stop();
            releaseMediaPlayerIfExists();
        }
    }

    /*
     * Release resources to prevent memory leaks
     */
    public void releaseMediaPlayerIfExists() {

        if (mediaPlayerInstance != null) {
            mediaPlayerInstance.release();
            mediaPlayerInstance = null;
        }
    }

    /*
     * Check if audio is currently playing
     */
    public boolean isAudioCurrentlyPlaying() {

        if (mediaPlayerInstance != null) {
            return mediaPlayerInstance.isPlaying();
        }

        return false;
    }
}