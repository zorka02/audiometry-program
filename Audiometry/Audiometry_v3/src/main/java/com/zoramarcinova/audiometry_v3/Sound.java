package com.zoramarcinova.audiometry_v3;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;

public class Sound {
    private File file;
    private AudioInputStream audioInputStream;
    private Frequency frequency;
    private String name;
    private String path;
    private boolean heard = false;


    public Sound(String path, Frequency frequency, String name) throws UnsupportedAudioFileException, IOException {
        this.file = new File (path);
        this.path = path;
        this.name = name;
        this.audioInputStream = AudioSystem.getAudioInputStream(file);

        this.frequency = frequency;

    }


    public AudioInputStream getAudioInputStream() {
        return audioInputStream;
    }

    public File getFile() {
        return file;
    }

    public Frequency getFrequency() {
        return frequency;
    }
    /*
    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }*/

    public String getPath() {
        return this.path;
    }

    public String getName() {
        return name;
    }


    public void markAsHeard() {
        this.heard = true;
    }

    public boolean isHeard() {
        return heard;
    }
}
