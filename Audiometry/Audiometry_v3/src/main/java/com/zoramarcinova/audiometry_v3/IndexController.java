package com.zoramarcinova.audiometry_v3;

import com.zoramarcinova.audiometry_v3.AudiometryApp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.IOException;
import java.net.URISyntaxException;

public class IndexController {

    private Stage stage;
//    @FXML
//    private Button indexTestButton;
//
//    public void setStage(Stage stage) {
//        this.stage = stage;
//    }


    public void startTest(javafx.event.ActionEvent actionEvent) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(AudiometryApp.class.getResource("test-name.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 670, 500);
        TestNameController testNameController = fxmlLoader.getController();

        float[] levels = {  20, 30, 40, 50};
        try {
            testNameController.setTest(new Test(1,5, levels));
        } catch (UnsupportedAudioFileException | LineUnavailableException | URISyntaxException e) {
            throw new RuntimeException(e);
        }

        stage = (Stage)((Node)actionEvent.getSource()).getScene().getWindow();

        stage.setScene(scene);
        stage.show();


    }
}
