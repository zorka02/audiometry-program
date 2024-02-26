package com.zoramarcinova.audiometry_v3;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;

public class InstructionsController {

    private Test test;
    private Stage stage;

    public Test getTest() {
        return test;
    }

    public void setTest(Test test) {
        this.test = test;
    }


    public void startTest(javafx.event.ActionEvent actionEvent) throws IOException, UnsupportedAudioFileException, LineUnavailableException, InterruptedException {

        //System.out.println("Username: " + test.getUser().getUsername() + " Age: " + test.getUser().getAge());

        FXMLLoader fxmlLoader = new FXMLLoader(AudiometryApp.class.getResource("test-sequence.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 670, 500);
        stage = (Stage)((Node)actionEvent.getSource()).getScene().getWindow();
        TestSequenceController testSequenceController = fxmlLoader.getController();
        testSequenceController.setTest(test);
        testSequenceController.getTest().test();

        stage.setOnCloseRequest(event -> {
            event.consume();
            //test.getClip().close();

            test.stopPlaying();
            stage.close();
        });

        FXMLLoader fxmlLoader2 = new FXMLLoader(AudiometryApp.class.getResource("test-end.fxml"));
        Scene scene2 = new Scene(fxmlLoader2.load(), 670, 500);
        test.isTestFinished().addListener((v, oldValue, newValue) -> {


                try {
                    test.writeResults();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }


            Platform.runLater(() -> {
                stage.setOnCloseRequest(null);
                stage.setScene(scene2);
                stage.show();
            });

        });

        stage.setScene(scene);
        stage.show();


    }

}
