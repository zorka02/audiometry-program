package com.zoramarcinova.audiometry_v3;

import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Playlist {

    private List<Sound> list = null;

    public Playlist() throws UnsupportedAudioFileException, IOException {
        this.list = new ArrayList<>();
        this.list.add(new Sound("src/main/resources/sounds/nizke/phone vibration 250 Hz", Frequency.LOW, "Vybrácie telefónu"));
        this.list.add(new Sound("src/main/resources/sounds/nizke/Thunder_Rumble  80Hz", Frequency.LOW, "Hrom"));
        this.list.add(new Sound("src/main/resources/sounds/nizke/wind2. 35-45Hz.wav", Frequency.LOW, "Vietor"));

        this.list.add(new Sound("src/main/resources/sounds/stredne/Cash_Register 2.6kHz", Frequency.MEDIUM, "Pokladnica"));
        this.list.add(new Sound("src/main/resources/sounds/stredne/elephant 550Hz", Frequency.MEDIUM,"Slon"));
        this.list.add(new Sound("src/main/resources/sounds/stredne/Sloppy_Eating 1.8Hz", Frequency.MEDIUM, "Jedenie"));

        this.list.add(new Sound("src/main/resources/sounds/vysoke/bird-whistling-single-robin. 7,3 kHz.3kHz", Frequency.HIGH, "Spievanie vtáka"));
        this.list.add(new Sound("src/main/resources/sounds/vysoke/Chewing gum 5kHz-6,5 kHz.wav", Frequency.HIGH, "Žutie žuvačky"));
        this.list.add(new Sound("src/main/resources/sounds/vysoke/Crickets_chirping. 8-8.5kHz", Frequency.HIGH, "Zvuk cikád"));

    }


    public void addSound(String path, Frequency frequency, String name) throws UnsupportedAudioFileException, IOException {
        this.list.add(new Sound(path, frequency,name));
    }

    public void removeSound(String path) {
        Iterator<Sound> iterator = this.list.iterator();
        while (iterator.hasNext()) {
            Sound toDelete = iterator.next();
            if (toDelete.getPath().equals(path)) {
                iterator.remove();
            }
        }
    }

    public List<Sound> getList() {
        return this.list;
    }

    public int numberOfSoundEntries(){
        return this.list.size();
    }


}
