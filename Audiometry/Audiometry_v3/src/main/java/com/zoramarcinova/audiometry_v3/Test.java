package com.zoramarcinova.audiometry_v3;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import javax.sound.sampled.*;
import java.io.*;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;


public class Test {

    private List<Sound> soundList = new ArrayList<>();
    private Sound currentlyPlayingSound = null;
    private int currentlyPlayingSoundIndex = 0;
    private Clip clip = null;
    private Playlist playlist;
    // private boolean testFinished = false;
    private volatile BooleanProperty testFinished = new SimpleBooleanProperty(false);
    private int upperBound;
    private int lowerBound;
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    private DateTimeFormatter startTimeFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private User user;
    private int currentVolumeIndex = 0;
    private float[] volumeLevels;

    private Thread soundThread = new Thread(() -> {
        try {
            playAll();
        } catch (UnsupportedAudioFileException | LineUnavailableException | IOException | InterruptedException |
                 URISyntaxException e) {
            throw new RuntimeException(e);
        }
    });

    private volatile boolean stopPlaying = false;

    public Test (int lowerBound, int upperBound, float[] volumeLevels) throws UnsupportedAudioFileException, IOException, LineUnavailableException, URISyntaxException {

        this.playlist = new Playlist();
        this.clip = AudioSystem.getClip();

        this.upperBound = upperBound;
        this.lowerBound = lowerBound;
        this.volumeLevels = volumeLevels;

        this.user = new User();
    }

//    public boolean isTestFinished() {
//        return testFinished;
//    }
    public void initiateSoundList() throws UnsupportedAudioFileException, IOException, URISyntaxException {
        soundList.clear();

        Collections.shuffle(playlist.getList());

        for (Sound sound : playlist.getList()) {
            if (!sound.isHeard()) {
                soundList.add(sound);

                int randomNum = (int) (Math.random() * (upperBound - lowerBound + 1)) + lowerBound;

                //int randomNum = 1;
                soundList.add(new Sound("pauses/pause" + randomNum + ".wav", Frequency.LOW, "Pauza : " + randomNum));
            }



        }
    }

    public boolean playSound() throws UnsupportedAudioFileException, IOException, LineUnavailableException, InterruptedException {
        if (currentlyPlayingSoundIndex >= soundList.size()) {
            return false;
        }


        clip.close();

        if (isStopPlaying()) return false;
        currentlyPlayingSound = soundList.get(currentlyPlayingSoundIndex);
        //System.out.println(currentlyPlayingSound.getName());

        AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(currentlyPlayingSound.getFile());
        AudioFormat format = audioInputStream.getFormat();
        clip.open(audioInputStream);

        LocalTime currentTime = LocalTime.now();
        int frameLength = clip.getFrameLength();
        float durationInSeconds = (frameLength+ 0.0f) / format.getFrameRate();

        user.getResults().add(new ResultEntry(currentlyPlayingSound.getName(), currentlyPlayingSound.getPath(), durationInSeconds, currentTime.format(timeFormatter), volumeLevels[currentVolumeIndex] ));
        clip.start();


        clip.addLineListener(new LineListener() {
            @Override
            public void update(LineEvent event) {
                if (event.getType() == LineEvent.Type.STOP) {
                    // Close the clip when it finishes playing
                    event.getLine().close();
                    synchronized (clip) {
                        // Notify the waiting thread
                        clip.notify();
                    }
                }
            }
        });

        // Start playing the clip
        clip.start();

        // Wait until the clip finishes playing
        synchronized (clip) {
            clip.wait();
        }

        return true;
    }

    public void stopPlaying() {

        clip.close();
        stopPlaying = true;
    }



    public void playAll() throws UnsupportedAudioFileException, LineUnavailableException, IOException, InterruptedException, URISyntaxException {
        LocalDateTime currentTime = LocalDateTime.now();
        user.setDateStarted(currentTime.format(startTimeFormatter));

        int currentRound = 1;
        currentVolumeIndex = 0;

        while (currentRound <= volumeLevels.length){
            initiateSoundList();
            if(soundList.size() == 0) break;

            //System.out.println("ROUND " + currentRound);
            currentlyPlayingSoundIndex = 0;
            setSystemVolume(volumeLevels[currentVolumeIndex]);
            if (!playSound()) return;
            while(currentlyPlayingSoundIndex < soundList.size()){

                currentlyPlayingSoundIndex += 1;
                setSystemVolume(volumeLevels[currentVolumeIndex]);
                if (isStopPlaying()) return;
                if (!playSound()) {
                    break;
                }

            }

            currentRound += 1;
            currentVolumeIndex += 1;
        }
        testFinished.set(true);
        //System.out.println("Testovanie bolo ukonecene. Stlacte ENTER.");

    }

    public User getUser() {
        return this.user;
    }

    public BooleanProperty isTestFinished() {
        return testFinished;
    }

    public void test() {

//        user = new User();
//
//        Scanner scanner = new Scanner(System.in);
//        System.out.print("Zadajte svoje meno: ");
//        String name = scanner.nextLine();
//        user.setUsername(name);
//
//        System.out.print("Zadajte svoj vek: ");
//        int age = scanner.nextInt();
//        user.setAge(age);
//        scanner.nextLine();
//
//        System.out.print("Nasadte si sluchadla. Ked budete pocut akykolvek zvuk, stlacte ENTER.");
//        System.out.print("\nTest spustite stlacenim klavesy ENTER.");
//        scanner.nextLine();

        //scanner.close();



        soundThread.start();
        //System.out.println("TESTING");
        //getEnter();

//        String response = "";
//
//        //response = scanner.nextLine();
//        while (!testFinished) {
//            if (scanner.hasNextLine() && !testFinished) {
//                response = scanner.nextLine();
//                if (response.equals("")) {
//                    soundList.get(currentlyPlayingSoundIndex).markAsHeard();
//                    LocalTime currentTime = LocalTime.now();
//
//                    user.getResults().get(user.getResults().size() - 1).markClick(currentTime.format(timeFormatter));
//                    System.out.println("Enter key pressed");
//                }
//            }
//
//
//        }
//        scanner.close();

    }

    public Clip getClip() {
        return this.clip;
    }

//    public void getEnter() {
//
//        Scanner scanner = new Scanner(System.in);
//        String response = "";
//
//        //response = scanner.nextLine();
//        while (!testFinished) {
//            if (scanner.hasNextLine() && !testFinished) {
//                response = scanner.nextLine();
//                if (response.equals("")) {
//                    soundList.get(currentlyPlayingSoundIndex).markAsHeard();
//                    LocalTime currentTime = LocalTime.now();
//
//                    user.getResults().get(user.getResults().size() - 1).markClick(currentTime.format(timeFormatter));
//                    System.out.println("Enter key pressed");
//                }
//            }
//
//
//        }
//        scanner.close();
//    }

    public void markPressButton() {
        soundList.get(currentlyPlayingSoundIndex).markAsHeard();
        LocalTime currentTime = LocalTime.now();

        user.getResults().get(user.getResults().size() - 1).markClick(currentTime.format(timeFormatter));
        //System.out.println("Heard button pressed");
    }

    public void print() {
        for(Sound sound : soundList) {
            System.out.println(sound.getName());
        }
    }

    public void writeResults() throws IOException {
//        System.out.println("MENO: " + user.getUsername());
//        System.out.println("VEK: " + user.getAge());
//        System.out.println("\nVYSLEDKY:");
//        for (ResultEntry entry : user.getResults()) {
//            System.out.println("\nZvuk: " + entry.getSoundName() + "(" + entry.getSoundPath() + "), Dlzka: " + entry.getDuration() + ", Cas zaciatku prehratia: " + entry.getTimeStarted() + ", Hlasitost: " + entry.getVolume());
//            for (String click : entry.getClicks()) {
//                System.out.println("\n  Klik: " + click);
//            }
//        }


        FileWriter fileWriter = new FileWriter("./vysledky.txt", true);

        // Create a BufferedWriter object to write efficiently
        BufferedWriter bufferedWriter = new BufferedWriter(fileWriter);

        // Write text into the file
        bufferedWriter.write("_______________________________________");


        bufferedWriter.write("\nMENO: " + user.getUsername());
        bufferedWriter.write("\nVEK: " + user.getAge());
        bufferedWriter.write("\nZACIATOK TESTU: " + user.getDateStarted());
        bufferedWriter.write("\nVYSLEDKY:");
        for (ResultEntry entry : user.getResults()) {
            bufferedWriter.write("\nZvuk: " + entry.getSoundName() + "(" + entry.getSoundPath() + "), Dlzka: " + entry.getDuration() + ", Cas zaciatku prehratia: " + entry.getTimeStarted() + ", Hlasitost: " + entry.getVolume());
            for (String click : entry.getClicks()) {
                bufferedWriter.write("\n  Klik: " + click);
            }
        }

        bufferedWriter.write("\n_______________________________________");
        // Close the BufferedWriter to flush and release resources
        bufferedWriter.close();
    }


    public void setSystemVolume(float volume)
    {
        if(volume < 0 || volume > 100)
        {
            throw new RuntimeException("Error: " + volume + " is not a valid number. Choose a number between 0 and 100");
        }

        else
        {
            double endVolume = 655.35 * volume;

            Runtime rt = Runtime.getRuntime();

            URL resourceUrl = Test.class.getResource("nircmd.exe");
            if (resourceUrl == null) {
                throw new IllegalArgumentException("Resource file not found: nircmd.exe");
            }
            //String filePath = new File(resourceUrl.getFile()).getPath();


            File filePath = null;
            try {
                filePath = File.createTempFile("nircmd", ".exe");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            filePath.deleteOnExit(); // Delete the temporary file when the JVM exits

            // Copy the contents of nircmd.exe to the temporary file
            try (InputStream inputStream = resourceUrl.openStream()) {
                Files.copy(inputStream, filePath.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }


            //Process pr;
            String[] command = {filePath.getPath(), "setsysvolume", String.valueOf(endVolume)};
            try
            {
                rt.exec(command);
                //pr = rt.exec("src/main/resources/nircmd.exe" + " setsysvolume " + endVolume);
                //pr = rt.exec("src/nircmd.exe" + " mutesysvolume 0");

            }
            catch (IOException e)
            {
                e.printStackTrace();
            }


        }
    }

    public boolean isStopPlaying() {
        return stopPlaying;
    }
}
