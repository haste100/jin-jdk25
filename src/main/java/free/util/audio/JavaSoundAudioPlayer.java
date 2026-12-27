package free.util.audio;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;

public class JavaSoundAudioPlayer implements AudioPlayer {

  @Override
  public boolean isSupported() {
    try {
      Clip clip = AudioSystem.getClip();
      clip.close();
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  @Override
  public void play(AudioClip clip) throws IOException {
    try {
      byte[] data = clip.getData();
      AudioInputStream audioIn = AudioSystem.getAudioInputStream(new ByteArrayInputStream(data));
      Clip line = AudioSystem.getClip();
      line.addLineListener(event -> {
        if (event.getType() == LineEvent.Type.STOP) {
          line.close();
        }
      });
      line.open(audioIn);
      line.start();
    } catch (Exception e) {
      throw new IOException("Failed to play audio via JavaSound: " + e.getMessage(), e);
    }
  }
}
