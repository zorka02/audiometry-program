import javax.sound.sampled.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.IOException;
import java.util.*;

public class Test implements KeyListener {

    private List<Sound> soundList = new ArrayList<>();
    private Sound currentlyPlayingSound = null;
    private int currentlyPlayingSoundIndex = 0;
    private Clip clip = null;
    private Playlist playlist;
    private boolean testFinished = false;
    private int upperBound;
    private int lowerBound;

    private int[] volumeLevels;

    public Test (int lowerBound, int upperBound, int[] volumeLevels) throws UnsupportedAudioFileException, IOException, LineUnavailableException {

        this.playlist = new Playlist();
        this.clip = AudioSystem.getClip();

        this.upperBound = upperBound;
        this.lowerBound = lowerBound;
        this.volumeLevels = volumeLevels;
    }

    public void initiateSoundList() throws UnsupportedAudioFileException, IOException {
        soundList.clear();

        Collections.shuffle(playlist.getList());

        for (Sound sound : playlist.getList()) {
            if (!sound.isHeard()) {
                soundList.add(sound);

                int randomNum = (int) (Math.random() * (upperBound - lowerBound + 1)) + lowerBound;

                //int randomNum = 1;
                soundList.add(new Sound("src/pauses/pause" + randomNum + ".wav", Frequency.LOW, "Pauza : " + randomNum));
            }



        }
    }

    public boolean playSound() throws UnsupportedAudioFileException, IOException, LineUnavailableException, InterruptedException {
        if (currentlyPlayingSoundIndex >= soundList.size()) {
            return false;
        }


        clip.close();
        currentlyPlayingSound = soundList.get(currentlyPlayingSoundIndex);
        System.out.println(currentlyPlayingSound.getName());
        clip.open(AudioSystem.getAudioInputStream(currentlyPlayingSound.getFile()));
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


    public void playAll() throws UnsupportedAudioFileException, LineUnavailableException, IOException, InterruptedException {



        int currentRound = 1;

        while (currentRound <= volumeLevels.length){
            initiateSoundList();
            if(soundList.size() == 0) break;

            System.out.println("ROUND " + currentRound);
            currentlyPlayingSoundIndex = 0;
            if (!playSound()) return;
            while(currentlyPlayingSoundIndex < soundList.size()){

                currentlyPlayingSoundIndex += 1;
                if (!playSound()) {
                    break;
                }

            }

            currentRound += 1;
        }


        testFinished = true;

    }

    public void test() {

        Thread soundThread = new Thread(() -> {
            try {
                playAll();
            } catch (UnsupportedAudioFileException e) {
                throw new RuntimeException(e);
            } catch (LineUnavailableException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
        soundThread.start();
        //System.out.println("TESTING");
        getEnter();

    }


    public void getEnter() {

        Scanner scanner = new Scanner(System.in);
        String response = "";

        //response = scanner.nextLine();
        while (!testFinished) {
            if (scanner.hasNextLine() && !testFinished) {
                response = scanner.nextLine();
                if (response.equals("")) {
                    soundList.get(currentlyPlayingSoundIndex).markAsHeard();
                    System.out.println("Enter key pressed");
                }
            }


        }
        scanner.close();
    }

    public void print() {
        for(Sound sound : soundList) {
            System.out.println(sound.getName());
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            System.out.println("Space pressed");
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {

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
            Process pr;
            try
            {
                pr = rt.exec("src/nircmd.exe" + " setsysvolume " + endVolume);
                //pr = rt.exec("src/nircmd.exe" + " mutesysvolume 0");

            }
            catch (IOException e)
            {
                e.printStackTrace();
            }
        }
    }
}
