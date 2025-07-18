package org.example.client.util;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MusicManager {

    private static Clip backgroundClip; // 用于播放背景音乐
    private static final ExecutorService soundPool = Executors.newCachedThreadPool(); // 播放音效的线程池

    // 播放一次音效（按钮、胜利等）
    public static void playSoundEffect(String path) {
        soundPool.execute(() -> {
            try {
                URL soundURL = MusicManager.class.getResource(path);
                if (soundURL == null) {
                    System.err.println("音效文件未找到: " + path);
                    return;
                }

                AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundURL);
                Clip clip = AudioSystem.getClip();
                clip.open(audioIn);
                clip.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // 播放背景音乐，自动循环
    public static void playBackgroundMusic(String path) {
        stopBackgroundMusic(); // 先停止当前背景音乐
        try {
            URL musicURL = MusicManager.class.getResource(path);
            if (musicURL == null) {
                System.err.println("背景音乐文件未找到: " + path);
                return;
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(musicURL);
            backgroundClip = AudioSystem.getClip();
            backgroundClip.open(audioIn);
            backgroundClip.loop(Clip.LOOP_CONTINUOUSLY);
            backgroundClip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 停止当前背景音乐
    public static void stopBackgroundMusic() {
        if (backgroundClip != null && backgroundClip.isRunning()) {
            backgroundClip.stop();
            backgroundClip.close();
        }
    }

    // 各类音效封装方法
    public static void playButtonSound() {
        playSoundEffect("/music/button.wav");
    }

    public static void playWelcomeSound() {
        playBackgroundMusic("/music/welcome1.wav");
    }

    public static void playWaitingSound() {
        playBackgroundMusic("/music/waiting.wav");
    }

    public static void playGameSound() {
        playBackgroundMusic("/music/game1.wav");
    }

    public static void playLoseGameSound() {
        playBackgroundMusic("/music/lose.wav");
    }
}
