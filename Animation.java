import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;


 // managing animations (GIF)
public class Animation {
    private List<BufferedImage> frames;
    private int currentFrame;
    private int frameDelay; // 60 FPS
    private int frameCounter;
    private boolean loop;
    private boolean playing;
    
    public Animation(String gifPath) {
        this.frames = new ArrayList<>();
        this.currentFrame = 0;
        this.frameDelay = 3;
        this.frameCounter = 0;
        this.loop = true; 
        this.playing = false;
        
        loadGif(gifPath);
        
        // animations that dont move
        if (gifPath.contains("cast.gif") || gifPath.contains("reel.gif")) {
            this.loop = false;
        }
    }

    // load animation
    private void loadGif(String gifPath) {
        try {
            File gifFile = new File(gifPath);
            ImageInputStream stream = ImageIO.createImageInputStream(gifFile);
            
            ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
            reader.setInput(stream);
            
            int numFrames = reader.getNumImages(true);
            
            for (int i = 0; i < numFrames; i++) {
                BufferedImage frame = reader.read(i);
                frames.add(frame);
            }
            
            reader.dispose();
            stream.close();
            
            
        } catch (Exception e) {
            System.out.println("Erro ao carregar GIF: " + e.getMessage());
            frames.add(new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB));
        }
    }

    // updates animation
    public void update() {
        if (!playing || frames.isEmpty()) return;
        
        frameCounter++;
        
        if (frameCounter >= frameDelay) {
            frameCounter = 0;
            currentFrame++;
            
            if (currentFrame >= frames.size()) {
                if (loop) {
                    currentFrame = 0;
                } else {
                    currentFrame = frames.size() - 1;
                    playing = false;
                }
            }
        }
    }

    public BufferedImage getCurrentFrame() {
        if (frames.isEmpty()) return null;
        return frames.get(currentFrame);
    }

    public void play() {
        playing = true;
        currentFrame = 0;
        frameCounter = 0;
    }
    

    public void stop() {
        playing = false;
    }
    
    // resete animation
    public void reset() {
        currentFrame = 0;
        frameCounter = 0;
    }
    

    public void setLoop(boolean loop) {
        this.loop = loop;
    }
    

    public void setFrameDelay(int delay) {
        this.frameDelay = delay;
    }

    public boolean isFinished() {
        return !playing && currentFrame >= frames.size() - 1;
    }
    

    public boolean isPlaying() {
        return playing;
    }
    

    public int getFrameCount() {
        return frames.size();
    }
}