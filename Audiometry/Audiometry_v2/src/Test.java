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

    public Test () throws UnsupportedAudioFileException, IOException, LineUnavailableException {

        this.playlist = new Playlist();
        this.clip = AudioSystem.getClip();

    }

    public void initiateSoundList() {
        soundList.clear();

        Collections.shuffle(playlist.getList());

        for (Sound sound : playlist.getList()) {
            if (!sound.isHeard()) {
                soundList.add(sound);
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

        initiateSoundList();
        currentlyPlayingSoundIndex = 0;
        if (!playSound()) return;
        while(currentlyPlayingSoundIndex < soundList.size()){

                currentlyPlayingSoundIndex += 1;
                if (!playSound()) {
                    break;
                }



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


        while (!testFinished) {
            response = scanner.nextLine();
            if (response.equals("")) {
                System.out.println("Enter key pressed");

            }

        }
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
}
