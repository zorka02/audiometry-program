import java.util.ArrayList;
import java.util.List;

public class ResultEntry {

        private Sound sound;
        private float duration = 0f;
        private String timeStarted = "";
        private List<String> clicks = new ArrayList<>();
        private float volume = 0.0f;

        public ResultEntry(Sound sound, float duration, String timeStarted, float volume) {
            this.sound = sound;
            this.duration = duration;
            this.timeStarted = timeStarted;
            this.volume = volume;
        }

        public Sound getSound() {
            return this.sound;
        }

        public List<String> getClicks() {
            return clicks;
        }

        public float getDuration() {
            return this.duration;
        }

        public void markClick(String time) {
            clicks.add(time);
        }

        public float getVolume() {
            return this.volume;
        }

        public String getTimeStarted() {
            return this.timeStarted;
        }

}
