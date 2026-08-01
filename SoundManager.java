import javafx.scene.media.AudioClip;
import javax.sound.sampled.*;

public class SoundManager {
    private boolean enabled = true;

    public void playClick() {
        if (enabled) {
            new Thread(() -> {
                playBoingSound();
            }).start();
        }
    }

    public void playWin() {
        if (enabled) {
            new Thread(() -> {
                playTone(523, 80, 0.4);
                sleep(60);
                playTone(659, 80, 0.4);
                sleep(60);
                playTone(784, 80, 0.4);
                sleep(60);
                playTone(1047, 200, 0.5);
                sleep(100);
                playChord(new int[]{523, 659, 784}, 300, 0.3);
            }).start();
        }
    }

    public void playDraw() {
        if (enabled) {
            new Thread(() -> {
                playTone(600, 150, 0.35);
                sleep(100);
                playTone(500, 150, 0.35);
                sleep(100);
                playWobbleTone(300, 400, 0.3);
            }).start();
        }
    }

    private void playBoingSound() {
        try {
            int sampleRate = 16000;
            int samples = sampleRate / 10;
            byte[] buffer = new byte[samples];
            
            for (int i = 0; i < samples; i++) {
                double progress = (double) i / samples;
                double freq = 800 - (progress * 600);
                double angle = 2.0 * Math.PI * i / (sampleRate / freq);
                double envelope = Math.exp(-progress * 5);
                buffer[i] = (byte) (Math.sin(angle) * 127 * 0.4 * envelope);
            }
            
            playBuffer(buffer, sampleRate);
        } catch (Exception e) {
            System.out.println("Audio error: " + e.getMessage());
        }
    }

    private void playWobbleTone(double startFreq, int duration, double volume) {
        try {
            int sampleRate = 16000;
            int samples = (int) ((duration / 1000.0) * sampleRate);
            byte[] buffer = new byte[samples];
            
            for (int i = 0; i < samples; i++) {
                double progress = (double) i / samples;
                double wobble = Math.sin(progress * Math.PI * 8) * 30;
                double freq = startFreq + wobble - (progress * 50);
                double angle = 2.0 * Math.PI * i / (sampleRate / freq);
                double envelope = 1.0 - (progress * 0.3);
                buffer[i] = (byte) (Math.sin(angle) * 127 * volume * envelope);
            }
            
            playBuffer(buffer, sampleRate);
        } catch (Exception e) {
            System.out.println("Audio error: " + e.getMessage());
        }
    }

    private void playChord(int[] frequencies, int duration, double volume) {
        try {
            int sampleRate = 16000;
            int samples = (int) ((duration / 1000.0) * sampleRate);
            byte[] buffer = new byte[samples];
            
            for (int i = 0; i < samples; i++) {
                double sum = 0;
                for (int freq : frequencies) {
                    double angle = 2.0 * Math.PI * i / (sampleRate / (double) freq);
                    sum += Math.sin(angle);
                }
                sum /= frequencies.length;
                
                double progress = (double) i / samples;
                double envelope = Math.min(1.0, (samples - i) / (samples * 0.2));
                buffer[i] = (byte) (sum * 127 * volume * envelope);
            }
            
            playBuffer(buffer, sampleRate);
        } catch (Exception e) {
            System.out.println("Audio error: " + e.getMessage());
        }
    }

    private void playTone(double frequency, int duration, double volume) {
        try {
            int sampleRate = 16000;
            int samples = (int) ((duration / 1000.0) * sampleRate);
            byte[] buffer = new byte[samples];
            
            for (int i = 0; i < samples; i++) {
                double angle = 2.0 * Math.PI * i / (sampleRate / frequency);
                double envelope = Math.min(1.0, (samples - i) / (samples * 0.1));
                buffer[i] = (byte) (Math.sin(angle) * 127 * volume * envelope);
            }

            playBuffer(buffer, sampleRate);
        } catch (Exception e) {
            System.out.println("Audio error: " + e.getMessage());
        }
    }

    private void playBuffer(byte[] buffer, int sampleRate) throws Exception {
        AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, true);
        DataLine.Info info = new DataLine.Info(SourceDataLine.class, format);
        SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
        line.open(format);
        line.start();
        line.write(buffer, 0, buffer.length);
        line.drain();
        line.close();
    }

    private void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
