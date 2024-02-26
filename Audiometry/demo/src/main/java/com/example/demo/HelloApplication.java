package com.example.demo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javax.sound.sampled.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException, URISyntaxException, UnsupportedAudioFileException, LineUnavailableException {
        //FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
//        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
//        stage.setTitle("Hello!");
//        stage.setScene(scene);
//        stage.show();


    }

    public static void main(String[] args) throws IOException, URISyntaxException, UnsupportedAudioFileException, LineUnavailableException {
        //launch();

        URL resourceUrl = HelloApplication.class.getResource("sounds/nizke/phone vibration 250 Hz");
        if (resourceUrl == null) {
            throw new FileNotFoundException("Resource file not found.");
        }

        // Create a File object from the resource URL
        File file = new File(resourceUrl.toURI());
        AudioInputStream inputStream = AudioSystem.getAudioInputStream(file);
        Clip clip = AudioSystem.getClip();
        clip.open(inputStream);
        //clip.loop(Clip.LOOP_CONTINUOUSLY);
        clip.start();

        while(true) {}
    }
}