import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.*;

/* future update:
 * - cast.wav 
 * - bite.wav 
 * - catch.wav 
 * - fail.wav
 * - click.wav 
 * - save.wav 
 */

public class SoundManager {
    private static Map<String, Clip> sounds = new HashMap<>();
    private static boolean soundEnabled = true;
    
    static {
        loadSound("cast", "sounds/cast.wav");
        loadSound("catch", "sounds/catch.wav");
        loadSound("fail", "sounds/fail.wav");
        loadSound("click", "sounds/click.wav");
        loadSound("save", "sounds/save.wav");
        loadSound("bite", "sounds/bite.wav");
    }

    private static void loadSound(String name, String filepath) {
        try {
            File soundFile = new File(filepath);
            if (!soundFile.exists()) {
                System.out.println("Arquivo de som não encontrado: " + filepath);
                return;
            }
            
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            sounds.put(name, clip);
            
        } catch (Exception e) {
            System.out.println("Erro ao carregar som " + name + ": " + e.getMessage());
        }
    }

    public static void playSound(String name) {
        if (!soundEnabled) return;
        
        Clip clip = sounds.get(name);
        if (clip != null) {
            // Parar e resetar o som se já estiver tocando
            if (clip.isRunning()) {
                clip.stop();
            }
            clip.setFramePosition(0);
            clip.start();
        }
    }

    public static void setSoundEnabled(boolean enabled) {
        soundEnabled = enabled;
    }

    public static boolean isSoundEnabled() {
        return soundEnabled;
    }
}