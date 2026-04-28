package com.taskknight.service;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class MoodifyService {

    private static MoodifyService instance;
    private MediaPlayer mediaPlayer;
    private final Random random = new Random();
    private final Map<String, String[]> playlists = new HashMap<>();

    private MoodifyService() {
        playlists.put("CHILL", new String[]{
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3"
        });
        playlists.put("HAPPY", new String[]{
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3"
        });
        playlists.put("RELAX", new String[]{
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-15.mp3"
        });
        playlists.put("MOTIVATIONAL", new String[]{
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
                "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-17.mp3"
        });
    }

    public static MoodifyService getInstance() {
        if (instance == null) {
            instance = new MoodifyService();
        }
        return instance;
    }

    public void playMood(String mood) {
        stopMusic();
        String[] songs = playlists.get(mood.toUpperCase());
        if (songs == null) return;

        String songUrl = songs[random.nextInt(songs.length)];
        try {
            Media hit = new Media(songUrl);
            mediaPlayer = new MediaPlayer(hit);
            mediaPlayer.play();
        } catch (Exception e) {
            System.err.println("Moodify Audio Error: " + e.getMessage());
        }
    }

    public void stopMusic() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }

    public void togglePause() {
        if (mediaPlayer != null) {
            if (mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
                mediaPlayer.pause();
            } else {
                mediaPlayer.play();
            }
        }
    }
}