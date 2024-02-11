package classes;

import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;

public class Main {
    public static void main(String[] args) throws UnsupportedAudioFileException, LineUnavailableException, IOException, InterruptedException {

        float[] levels = {20, 30, 50};
        Test test = new Test(1,5, levels);
        //test.initiateSoundList();
        //test.print();
        test.test();
        test.writeResults();





    }
}