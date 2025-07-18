package org.example.util;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

public class SoundPlayer {

    public static void play(String soundPath){
        try{//获取音频文件的输入流
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(new File(soundPath));
            Clip clip = AudioSystem.getClip();//获取音频的Clip对象
            clip.open(audioIn);
            clip.start();
        }catch(UnsupportedAudioFileException |  IOException | LineUnavailableException e){
            e.printStackTrace();
        }
    }

    //播放按钮音效
    public static void playButtonSound(){
        play("/music/button.wav");
    }

    public static void playWelcomeSound(){
        play("/music/welcome1.wav");
    }

    public static void playWaitingSound(){
        play("/music/waiting1.wav");
    }

    public static void playGameSound(){
        play("/music/game.wav");
    }
    public static void loseGameSound(){
        play("/music/lose.wav");
    }

}
